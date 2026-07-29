package cn.caijiajia.fundcore.service.fundcore.settlecert.aibankdcp;

import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.FundCertApplyBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.OrderStatusExEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.service.certdeal.CertDealBaseService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standcert.FundStandCertService;
import cn.caijiajia.fundcore.service.standcert.FundStandSettleCertOperationService;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Slf4j
@Service
public class AibankdcpbankSettleCertService  implements FundStandSettleCertOperationService {

    @Autowired
    private CertDealBaseService certDealBaseService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CertDataRepository certDataRepository;
    @Autowired
    private Configs configs;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private DockingProducer dockingProducer;
    /**
     * 结清证明申请
     *
     * @param req
     */
    @Override
    public OrderSettleCertApplyResp applySettleCert(OrderSettleCertApplyReq req) {
        log.info("{}结清证明申请，入参:{}", req.getBank(), JSON.toJSONString(req));
        if(StringUtils.isBlank(req.getSettleSerialNo())){
            log.info("{}结清证明申请，settleSerialNo不能为空", req.getBank());
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }

        if (StringUtils.isBlank(req.getUid())) {
            log.info("bank:{}结清证明申请，uid为空", req.getBank());
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, ErrorResponse.REQ_PARAM_ERROR_MSG);
        }

        //1.客服平台会重复调结清证明申请，如果相同的流水号再次调用，[cert_data_info]表状态为"SUCCESS"，给客服平台发消息
        CertDataInfo certDataInfoByUidAndSerialNo = certDealBaseService.queryCertDataInfoByUidAndSerialNo(req.getUid(),
                CertTypeEnum.SETTLE.name() , req.getSettleSerialNo());
        if (certDataInfoByUidAndSerialNo != null && StringUtils.isNotBlank(certDataInfoByUidAndSerialNo.getTargetOssIndex())) {
            sendSettleMsg(certDataInfoByUidAndSerialNo);
            return OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).build();
        }

        //1.1 同一个流水号去申请，数据有记录，状态为处理中，同步给客服平台返回"处理中"
        if(certDataInfoByUidAndSerialNo != null && StringUtils.isBlank(certDataInfoByUidAndSerialNo.getTargetOssIndex())){
            return OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).build();
        }


        //2.判断用户是否有未结清的订单
        List<StageOrder> stageOrders = stageOrderService.getOrderByUidAndFundStatus(req.getUid(), Lists.newArrayList(OrderStatusExEnum.LENDING.name(),OrderStatusExEnum.UNKNOWN.name()));
        if(!CollectionUtils.isEmpty(stageOrders)){
            log.info("bank:{}, uid : {} 存在未结清的订单，不能开具结清证明", req.getBank(),req.getUid());
            throw new CjjServerException(ErrorResponse.CERT_ISSUE_FAILED_CODE, ErrorResponse.CERT_ISSUE_FAILED_MSG);
        }

        //3.获取最新一条结清的订单记录
        StageOrder stageOrder = stageOrderService.queryOrderByUidAndFundStatus(req.getUid(),Lists.newArrayList(OrderStatusExEnum.PAY_OFF.name()));

        //4.过滤已经申请的
        CertDataInfo certDataInfo = certDealBaseService.queryCertDataByOrderNO(stageOrder.getStageOrderNo(),CertTypeEnum.SETTLE.name());
        if(Objects.nonNull(certDataInfo)){
            log.info("bank:{},uid:{}用户最新一笔订单orderNo:{}已开具结清证明，不能重复开具", req.getBank(),stageOrder.getUid(),
                    stageOrder.getStageOrderNo());
            throw new CjjServerException(ErrorResponse.CERT_ISSUED_FAILED_CODE, ErrorResponse.CERT_ISSUED_FAILED_MSG);
        }

        //4.初始化【cert_data_info】
        initCertDataInfo(stageOrder,req);

        // 5.构建申请资方证书请求对象并申请证书
        ApplyFundCertReq applyFundCertReq = new ApplyFundCertReq();
        applyFundCertReq.setCertType(CertTypeEnum.SETTLE.name());
        applyFundCertReq.setStageOrderNo(stageOrder.getStageOrderNo());
        applyFundCertReq.setBizDate(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD));
        applyFundCertReq.setBank(req.getBank());

        // 构建资金凭证申请的业务对象
        FundCertApplyBo transBo = FundCertApplyBo.builder()
                .applyFundCertReq(applyFundCertReq)
                .uid(stageOrder.getUid())
                .bank(stageOrder.getFund())
                .certTypeEnum(CertTypeEnum.getByName(applyFundCertReq.getCertType()))
                .orderNo(stageOrder.getStageOrderNo())
                .bizSerial(req.getSettleSerialNo())
                .stageOrder(stageOrder)
                .build();

        // 记录资金凭证申请的业务对象信息
        log.info("AibankdcpbankSettleCertService-transBo=,{}", JSONObject.toJSON(transBo));

        // 6.创建业务流程
        bizFlowFactory.createBizFlow(getBizKey(), req.getSettleSerialNo(), Maps.newHashMap(), transBo);

        return OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).build();
    }

    private void sendSettleMsg(CertDataInfo certDataInfo) {
        if (!CertTypeEnum.SETTLE.name().equals(certDataInfo.getCertType())) {
            return;
        }
        Map<String, String> msg = new HashMap<>();
        msg.put("bank", certDataInfo.getBankCode());
        msg.put("orderNo", certDataInfo.getOrderNo());
        msg.put("uid",certDataInfo.getUid());
        msg.put("settleSerialNo",certDataInfo.getRsv1());
        msg.put("s3Path", certDataInfo.getTargetOssIndex());
        msg.put("s3Bucket", bucketName);
        log.info("{},sendSettleCertSuccessMsg,{}",certDataInfo.getBankCode(), msg);
        dockingProducer.sendSettleCertSuccessMsg(msg);
    }

    private String getBizKey() {
        return configs.getBankProperties().get("stand_cert_apply").get("biz_key").toString();
    }

    /**
     * 初始化【cert_data_info】
     *
     * @param stageOrder
     */
    private void initCertDataInfo(StageOrder stageOrder,OrderSettleCertApplyReq req){
        // 构建凭证数据信息对象，包含源文件和目标文件的详细信息
        CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                .uid(stageOrder.getUid())
                .certType(CertTypeEnum.SETTLE.name())
                .bankCode(stageOrder.getFund())
                .bankName(BankEnum.valueOf(stageOrder.getFund()).getBankName())
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(CertPullStatus.PROCESS.name())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .bankFileDate(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD))
                .rsv1(req.getSettleSerialNo())
                .build();

        // 将证书数据信息保存到证书数据信息系统中
        certDataRepository.saveCertData(certDataInfoBo);
    }

    /**
     * 结清证明查询
     *
     * @param req 结清证明req
     * @return 结清证明信息
     */
    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        CertDataInfo certDataInfo = certDealBaseService.queryCertDataInfoByUidAndSerialNo(req.getUid(),
                CertTypeEnum.SETTLE.name() , req.getSettleSerialNo());
        if(certDataInfo == null){
            return OrderSettleCertApplyResp.builder().result(StatusEnum.FAIL.name()).retMsg("凭证未申请").build();
        }
        if (StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())) {
            return OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).s3Bucket(certDataInfo.getBucketName()).s3Path(certDataInfo.getTargetOssIndex()).build();
        }
        return OrderSettleCertApplyResp.builder().result(StatusEnum.PROCESS.name()).build();
    }

    @Override
    public boolean support(OrderSettleCertApplyReq req) {
        return req.getBank().equals(BankEnum.AIBANKDCP.name());
    }
}