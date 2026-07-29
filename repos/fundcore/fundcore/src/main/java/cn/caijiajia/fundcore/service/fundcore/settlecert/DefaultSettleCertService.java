package cn.caijiajia.fundcore.service.fundcore.settlecert;

import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.settlecert.SettleCertGwTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ApplyTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 结清证明服务类
 *
 * @author 胡彪
 * @date 2020-10-13
 */
@Slf4j
@Service
public class DefaultSettleCertService extends SettleCerServiceAbstract  implements SettleCertOperationService {

    private static final String SETTLE_CERT_FLOW_KEY = "fundcore_settle_cert";
    //秦农结清证明业务流
    private static final String SETTLE_CERT_FLOW_QINNO_KEY = "fundcore_settle_cert_qinno";

    private final String QINNO_LOGO_SETTLE = "SETTLE";

    @Autowired
    private CertDealBaseService certDealBaseService;

    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    protected SettleCertService settleCertService;

    @Autowired
    private SettleCertServiceFactory settleCertServiceFactory;

    public static final List<String> bankCollection = Lists.newArrayList(BankEnum.QINNOBANK.name(),BankEnum.AIBANK.name(), BankEnum.CZBANK.name(),BankEnum.AIBANKDCP.name(),
            BankEnum.BQDBANK.name(), BankEnum.SDICTKTRUST.name(),BankEnum.HRBANK.name(),BankEnum.AJTRUST.name());
    private static final List<String> newBankCollection = Lists.newArrayList(BankEnum.AIBANK.name(), BankEnum.CZBANK.name(),BankEnum.AIBANKDCP.name());
    private static final List<String> notBankCollection = Lists.newArrayList(BankEnum.YILLION.name());

    /**
     * 结清证明申请
     *
     * @param req 请求
     * @return obj
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applySettleCert(OrderSettleCertApplyReq req) {
        filterOrderNo(req);
        if (CollectionUtils.isNotEmpty(req.getOrderNoList())) {
            req.getOrderNoList().forEach(orderNo -> {
                String bizSerial = UuidUtils.getUuid();
                SettleCertGwTransBo transBo = SettleCertGwTransBo.builder()
                        .bank(req.getBank())
                        .bizSerial(bizSerial)
                        .data(new JSONObject())
                        .orderNo(orderNo)
                        .build();

                String bizKey = SETTLE_CERT_FLOW_KEY;
                if (bankCollection.contains(req.getBank())) {
                    if(newBankCollection.contains(req.getBank())){
                        StageOrder order = stageOrderService.getLoanReceiptNoByOrderNo(orderNo);
                        transBo.setUid(order.getUid());
                        transBo.setOrderNo(order.getStageOrderNo());
                        transBo.setStatusType(ApplyTypeEnum.SETTLEMENTPROOF.getApplyType());
                        transBo.setData((JSONObject)JSONObject.toJSON(order));
                    }
                    bizKey = SETTLE_CERT_FLOW_QINNO_KEY;
                }
                if(!notBankCollection.contains(req.getBank())){
                    bizFlowFactory.runBizFlow(req.getBank(), bizKey, bizSerial, new HashMap<>(), transBo);
                }
            });
        }
    }

    /**
     * 初始化结清证明表
     *
     * @param bo bo
     * @param order 订单
     * @return {@link SettleCert }
     */
    public SettleCert initSettleCert(SettleCertGwTransBo bo, StageOrder order) {
        SettleCert settleCert = buildSettleCert(bo, order);
        settleCertService.insertSelective(settleCert);
        return settleCert;
    }


    /**
     * 结清证明查询
     *
     * @param req 请求
     * @return obj
     */
    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        if(newBankCollection.contains(req.getBank())){
            CertDataInfo certDataInfo = certDealBaseService.queryCertDataByOrderNO(req.getOrderNo(),QINNO_LOGO_SETTLE);
            if (certDataInfo != null && StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())) {
                return OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).s3Bucket(certDataInfo.getBucketName()).s3Path(certDataInfo.getTargetOssIndex()).build();
            }
        }
        SettleCert settleCert = settleCertService.querySettleCertByOrderNo(req.getOrderNo());
        if (settleCert != null) {
            return OrderSettleCertApplyResp.builder().result(settleCert.getResult()).s3Bucket(settleCert.getS3Bucket()).s3Path(settleCert.getS3Path()).build();
        }
        return OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).build();
    }


    private void filterOrderNo(OrderSettleCertApplyReq req) {
        //过滤已经申请的
        List<SettleCert> settleCerts = settleCertService.querySettleCertByOrderNOsAndResults(req.getOrderNoList(), Lists.newArrayList("SUCCESS", "PROCESS"));
        List<String> exist = settleCerts.stream().map(SettleCert::getStageOrderNo).collect(Collectors.toList());
        if(newBankCollection.contains(req.getBank())){
            List<CertDataInfo> certDataInfoList = certDealBaseService.queryCertDataByOrderNOs(req.getOrderNoList(),QINNO_LOGO_SETTLE);
            exist.addAll(certDataInfoList.stream().map(CertDataInfo::getOrderNo).collect(Collectors.toList()));
        }
        // 获取最后一期代偿的订单列表
        List<String> repayPlansByLastPeriod = getRepayPlansByLastPeriod(req.getOrderNoList(), req.getBank());
        exist.addAll(repayPlansByLastPeriod);
        req.getOrderNoList().removeAll(exist.stream().distinct().collect(Collectors.toList()));
        // 最后一期代偿拦截的资方 发消息通知客服系统
        if (!repayPlansByLastPeriod.isEmpty()){
            repayPlansByLastPeriod.stream().distinct().forEach(s ->
                    settleCertServiceFactory.sendFailMessage(req, s, "该订单最后一期为代偿结清，不符合申请条件！"));
        }
        //过滤出资方结清的订单
        if (CollectionUtils.isEmpty(req.getOrderNoList())) {
            return;
        }
        List<String> stageOrders = stageOrderService.queryOrders(req.getOrderNoList()).stream().filter(order -> StageOrderStatus.PAY_OFF.name().equals(order.getFundStatus())).map(StageOrder::getStageOrderNo).collect(Collectors.toList());
        if (stageOrders.size() != req.getOrderNoList().size()) {
            throw new CjjServerException(1001, "存在资方未结清的订单");
        }
        req.setOrderNoList(stageOrders);

    }


    private SettleCert buildSettleCert(SettleCertGwTransBo bo, StageOrder order) {
        Date now = new Date();
        SettleCert settleCert = new SettleCert();
        settleCert.setStageOrderNo(bo.getOrderNo());
        settleCert.setS3Bucket(bucketName);
        settleCert.setFund(bo.getBank());
        settleCert.setApplyTime(now);
        settleCert.setCreatedAt(now);
        settleCert.setResult("PROCESS");
        if (Objects.equals(BankEnum.HRBANK.name(), order.getFund())){
            settleCert.setBizSerial(bo.getData().getString(GwParamKeyConstant.APPLY_NO));
        }else {
            settleCert.setBizSerial(bo.getBizSerial());
        }
        return settleCert;

    }
}
