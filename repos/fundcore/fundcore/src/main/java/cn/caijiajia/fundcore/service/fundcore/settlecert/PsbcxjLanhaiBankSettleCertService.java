package cn.caijiajia.fundcore.service.fundcore.settlecert;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertResult;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuchenglong
 * @date 2021/10/09 上午10:56
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.PSBCXJ,supportBanks = {BankEnum.LANHAIBANK})
@RequiredArgsConstructor
public class PsbcxjLanhaiBankSettleCertService implements SettleCertOperationService {

    private final StageOrderMapper stageOrderMapper;
    private final CreditInfoService creditInfoService;

    private final FundGatewayAdaptor fundGatewayAdaptor;
    private final TransLogService transLogService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private SettleCertService settleCertService;
    private final StageOrderService stageOrderService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private S3Service s3Service;

    @Override
    public void applySettleCert(OrderSettleCertApplyReq req) {
        log.info("FundcoreStandOutSettleCertService结清证明申请，入参:{}", JSON.toJSONString(req));
        if (req.getEmail() ==null) {
            log.warn("FundcoreStandOutSettleCertService结清证明申请，邮箱为空");
            return;
        }
        List<String> orderNoList = req.getOrderNoList();
        if(orderNoList == null){
            orderNoList = new ArrayList<String>();
        }
        orderNoList.add(req.getOrderNo());
        orderNoList = orderNoList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderNoList)) {
            log.info("FundcoreStandOutSettleCertService结清证明申请，订单号为空");
            return;
        }
        List<StageOrder> stageOrders = getStageOrderByOrderNo(orderNoList);
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.info("FundcoreStandOutSettleCertService结清证明申请，没有查到订单信息");
            return;
        }
        stageOrders=stageOrders.stream().filter(stageOrder -> StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus())).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(stageOrders)) {
            log.info("FundcoreStandOutSettleCertService结清证明申请,无满足条件订单");
            return;
        }

        stageOrders.forEach(stageOrder -> {
            String uid = stageOrder.getUid();
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                    .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                    .assetId(stageOrder.getAssetId()).build());
            boolean flag =true;
            if (Objects.isNull(creditInfo) || StringUtils.isBlank(creditInfo.getCertNo())) {
                log.warn("FundcoreStandOutSettleCertService结清证明申请，没有查到客户对应所需授信信息");
                flag=false;
                return;
            }
            UserApplyInfoResp userInfo = obtainUserInfoService.getUserInfo(uid);
            if(userInfo == null || StringUtils.isAnyBlank(userInfo.getIdentificationNo(),userInfo.getName())){
                flag=false;
                log.warn("FundcoreStandOutSettleCertService结清证明申请，没有查到客户身份信息");
                return;
            }
            if(flag){
                String certNo = creditInfo.getCertNo();
                Map<String, Object> requestMap = new HashMap<>(3);
                String transSerial=stageOrder.getTransSerial();
//                        UUID.randomUUID().toString();
                requestMap.put("loanReceiptNo", stageOrder.getLoanReceiptNo());
                requestMap.put("creditNo", creditInfo.getCreditNo());
                requestMap.put("transSerial", transSerial);
                requestMap.put("certNo", certNo);
                requestMap.put("userInfo", userInfo);
                requestMap.put("settleEmail", req.getEmail());
                SettleCertResult result = fundGatewayAdaptor.sendMsg(req.getBank(), TransCodeEnum.SETTLE_CERT_NOTIFY_FUND,
                        JSON.toJSONString(requestMap), SettleCertResult.class);
                if(result == null){
                    result = SettleCertResult.builder().status(StatusEnum.FAIL).retMsg("请求资方失败，请重试").build();
                }
                insertTransLog(result, stageOrder,transSerial);
                if(result != null && result.getStatus().equals(StatusEnum.SUCCESS)
                        && stageOrder.getFund().equals(BankEnum.LANHAIBANK.toString())){
                    settleCertService.batchInsertSettleCert(Lists.newArrayList(stageOrder.getStageOrderNo()), req.getBank());
                }
            }
        });
    }

    private List<StageOrder> getStageOrderByOrderNo(List<String> orderNoList) {
        if (CollectionUtils.isEmpty(orderNoList)) {
            return Collections.emptyList();
        }
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andStageOrderNoIn(orderNoList)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

    private void insertTransLog(SettleCertResult result, StageOrder stageOrder,String transSerial) {
        Date now = new Date();
            TransLog transLog = new TransLog();
            transLog.setTransSerial(UUID.randomUUID().toString());
            transLog.setBizSerial(transSerial);
            transLog.setBank(stageOrder.getFund());
            transLog.setUid(stageOrder.getUid());
            transLog.setStageOrderNo(stageOrder.getStageOrderNo());
            transLog.setResult(result.getStatus().name());
            transLog.setMessage(result.getRetMsg());
            transLog.setRespInfo(JSONObject.toJSONString(result));
            transLog.setTransType(TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.name());
            transLog.setSubTransType(stageOrder.getFund() + "_" + TransCodeEnum.SETTLE_CERT_NOTIFY_FUND.name());
            transLog.setMerchDate(now);
            transLog.setCreatedAt(now);
            transLog.setUpdatedAt(now);
            transLogService.insertTransLog(transLog);
    }

    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        log.info("FundcoreStandOutSettleCertService结清证查询，入参:{}", JSON.toJSONString(req));

        List<String> orderNoList = req.getOrderNoList();
        if(orderNoList == null){
            orderNoList = new ArrayList<String>();
        }
        orderNoList.add(req.getOrderNo());
        orderNoList = orderNoList.stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderNoList)) {
            log.info("FundcoreStandOutSettleCertService结清证明申请，订单号为空");
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("订单号入参为空").build();
        }
        List<StageOrder> stageOrders = getStageOrderByOrderNo(orderNoList);
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.info("FundcoreStandOutSettleCertService结清证明申请，没有查到订单信息");
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("订单号不存在").build();
        }
        TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(stageOrders.get(0).getTransSerial());
        if(transLog == null){
            log.info("FundcoreStandOutSettleCertService结清证明申请，没有查到订单申请记录,{}",stageOrders.get(0).getTransSerial());
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("没有查到订单"+stageOrders.get(0).getTransSerial()+"申请记录").build();
        }
        if(req.getBank().equals(BankEnum.LANHAIBANK.toString())){
          return querySettleCertOss(req);
        }
        return OrderSettleCertApplyResp.builder().result(transLog.getResult()).retMsg(transLog.getMessage()).build();
    }

    private OrderSettleCertApplyResp querySettleCertOss(OrderSettleCertApplyReq req) {
        log.info("{}结清证明查询，入参:{}", req.getBank(),JSON.toJSONString(req));

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(req.getOrderNo());
        if (Objects.isNull(stageOrder)) {
            log.info("{}结清证明查询，没有查到订单信息",req.getBank());
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("订单信息不存在").build();
        }
        SettleCert settleCertExist = settleCertService.querySettleCertByOrderNo(stageOrder.getStageOrderNo());
        if(Objects.isNull(settleCertExist)){
            log.info("{}-querySettleCert结清证明尚未申请",req.getBank(),stageOrder.getStageOrderNo());
            return OrderSettleCertApplyResp.builder().result(StatusEnum.NOT_EXIST.name()).retMsg("结清证明尚未申请").build();
        }

        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append("SettleRecharge_").append(req.getBank()).append("/").append(stageOrder.getLoanReceiptNo()).append(".pdf");
        if (s3Service.doesObjectExist(bucketName, fileNameBuilder.toString())){
            SettleCert settleCert = new SettleCert();
            settleCert.setResult(StatusEnum.SUCCESS.name());
            settleCert.setS3Path(fileNameBuilder.toString());
            settleCertService.updateSettleCertByOrderNo(settleCert, stageOrder.getStageOrderNo());
            return  OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).s3Bucket(bucketName).s3Path(fileNameBuilder.toString()).build();
        }else{
            log.info("{}-querySettleCert结清证明尚未获取成功,{}",req.getBank(),stageOrder.getStageOrderNo());
        }
        return  OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).retMsg("结清证明尚未获取成功").build();
    }
}
