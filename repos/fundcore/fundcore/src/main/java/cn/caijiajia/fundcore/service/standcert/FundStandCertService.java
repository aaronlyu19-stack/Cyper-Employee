package cn.caijiajia.fundcore.service.standcert;

import cn.caijiajia.bankgateway.common.CertErrorResponseEnum;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.ApplyFundCertReq;
import cn.caijiajia.bankgateway.common.req.OrderSettleCertApplyReq;
import cn.caijiajia.bankgateway.common.req.PullCertFileReq;
import cn.caijiajia.bankgateway.common.resp.OrderSettleCertApplyResp;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.cert.CertDataInfoBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.domain.CertDataInfo;
import cn.caijiajia.fundcore.domain.SettleCert;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.CertTypeEnum;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.cert.CertApplyModeEnum;
import cn.caijiajia.fundcore.enums.cert.CertPullStatus;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.DockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.SettleCertService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standcert.repository.CertDataRepository;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 凭证申请操作类
 *
 * @auth ：majc
 * @date ：2025/2/27
 **/
@Slf4j
@Service
public class FundStandCertService implements FundStandSettleCertOperationService {


    @Autowired
    private FundStandCertFilePullHandler fundStandCertFilePullHandler;
    @Autowired
    private FundStandApplyCertHandler fundStandApplyCertHandler;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CertDataRepository certDataRepository;
    @Autowired
    private CertDataQueryService certDataQueryService;
    @Autowired
    protected SettleCertService settleCertService;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;
    @Autowired
    private DockingProducer dockingProducer;
    @Autowired
    private RepayPlanService repayPlanService;


    /**
     * 拉取凭证文件
     *
     * @param pullCertFileReq 拉取文件请求
     */
    public void pullCertFile(PullCertFileReq pullCertFileReq) {

        try {
            DbKeyThreadlocalStore.setBankThreadLocal(pullCertFileReq.getBank());
            fundStandCertFilePullHandler.pullCertFile(pullCertFileReq);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    /**
     * 申请凭证
     *
     * @param applyFundCertReq 申请凭证请求
     */
    public void applyCert(ApplyFundCertReq applyFundCertReq) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(applyFundCertReq.getBank());
            fundStandApplyCertHandler.applyCert(applyFundCertReq);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }


    /**
     * 根据资方和证书类型获取证书配置对象
     *
     * @param bank     资方
     * @param certType 证书类型
     * @return 证书配置对象，如果找不到则返回null
     */
    public CertConfigBo getCertConfigBo(String bank, String certType) {
        return getCertConfigBo(bank, null, certType);
    }

    /**
     * 根据资方、资产ID和证书类型获取证书配置对象
     * 支持 asset 维度配置
     *
     * @param bank     资方
     * @param assetId  资产ID（可为空）
     * @param certType 证书类型
     * @return 证书配置对象，如果找不到则返回null
     */
    public CertConfigBo getCertConfigBo(String bank, String assetId, String certType) {
        // 使用 CommonConfigs 的统一配置获取方法，支持 asset 维度降级
        CertConfigBo certConfigBo = getCertConfig(bank, assetId, certType);
        if (certConfigBo == null) {
            log.warn("FundStandCertService,bank:{},assetId:{},certType:{} not support", bank, assetId, certType);
        }
        return certConfigBo;
    }

    /**
     * 申请结清凭证
     *
     * @param req 订单结清凭证申请请求对象
     */
    @Override
    public OrderSettleCertApplyResp applySettleCert(OrderSettleCertApplyReq req) {

        // 获取订单号列表，如果请求中的订单号不为空，则添加到列表中
        List<String> stageOrderNoList = Optional.ofNullable(req.getOrderNoList()).orElse(new ArrayList<>());
        if (StringUtils.isNotBlank(req.getOrderNo())) {
            stageOrderNoList.add(req.getOrderNo());
        }
        // 如果没有有效的订单号，则记录日志并返回
        if (stageOrderNoList.isEmpty()) {
            log.warn("FundStandCertService,参数缺失,{}", JSONObject.toJSONString(req));
            return buildResp(CertErrorResponseEnum.CHECK_PARAM_ERROR);
        }
        // 根据资方和证书类型获取证书配置对象
        CertConfigBo certConfigBo = getCertConfigBo(req.getBank(), CertTypeEnum.SETTLE.name());
        if (certConfigBo == null) {
            log.warn("FundStandCertService,缺少配置,{}", JSONObject.toJSONString(req));
            return buildResp(CertErrorResponseEnum.BANK_NOT_SUPPORTED);
        }

        List<StageOrder> stageOrders = stageOrderService.queryOrders(stageOrderNoList);

        // 检查订单 是否符合开具规则
        OrderSettleCertApplyResp orderSettleCertApplyResp = checkOrderRule(stageOrders, req, certConfigBo);
        if (orderSettleCertApplyResp != null) {
            return orderSettleCertApplyResp;
        }

        // 遍历订单号列表，申请结清凭证
        for (StageOrder stageOrder : stageOrders) {
            settleCertApply(stageOrder, certConfigBo);
        }
        return OrderSettleCertApplyResp.builder().result(StatusEnum.SUCCESS.name()).build();

    }

    /**
     * 检查订单规则
     *
     * @param stageOrders  订单集合
     * @param req          凭证申请集合
     * @param certConfigBo
     * @return
     */
    private OrderSettleCertApplyResp checkOrderRule(List<StageOrder> stageOrders, OrderSettleCertApplyReq req, CertConfigBo certConfigBo) {
        // 如果没有有效的订单号，则记录日志并返回
        if (CollectionUtils.isEmpty(stageOrders)) {
            log.warn("FundStandCertService,参数异常,{}", JSONObject.toJSONString(req));
            return buildResp(CertErrorResponseEnum.CHECK_PARAM_ERROR);
        }

        // 检查是否全部订单 都是未结清订单
        if (stageOrders.stream().allMatch(a -> !a.getFundStatus().equals(StageOrderStatus.PAY_OFF.name()))) {
            log.warn("FundStandCertService,订单未结清,{}", JSONObject.toJSONString(req));
            // 客账已结清但资账未结清(结清存在时间差)：全部订单都属此情形时给出"稍后再试"引导
            if (stageOrders.stream().allMatch(a -> StageOrderStatus.PAY_OFF.name().equals(a.getHbStatus()))) {
                stageOrders.forEach(a -> sendFailMessage(a.getFund(), a.getStageOrderNo(), CertErrorResponseEnum.FUND_SETTLE_PROCESSING.getMessage()));
                return buildResp(CertErrorResponseEnum.FUND_SETTLE_PROCESSING);
            }
            stageOrders.forEach(a -> sendFailMessage(a.getFund(), a.getStageOrderNo(), CertErrorResponseEnum.ORDER_NOT_SETTLED.getMessage()));
            return buildResp(CertErrorResponseEnum.ORDER_NOT_SETTLED);
        }

        // 检查全部订单是否 属于代偿结清订单（资方不支持开具的才会检查）
        if (stageOrders.stream().allMatch(a -> checkMarginSettle(a, certConfigBo))) {
            log.warn("FundStandCertService,订单代偿结清,{}", JSONObject.toJSONString(req));
            stageOrders.forEach(a -> sendFailMessage(a.getFund(), a.getStageOrderNo(), CertErrorResponseEnum.COMPENSATED_NOT_SUPPORTED.getMessage()));
            return buildResp(CertErrorResponseEnum.COMPENSATED_NOT_SUPPORTED);
        }

        // 检查是否全部订单 都是债转订单
        if (stageOrders.stream().allMatch(this::isDebtTransferOrder)) {
            log.warn("FundStandCertService,订单为债转订单,{}", JSONObject.toJSONString(req));
            stageOrders.forEach(a -> sendFailMessage(a.getFund(), a.getStageOrderNo(), CertErrorResponseEnum.DEBT_TRANSFER_ORDER_NOT_SUPPORTED.getMessage()));
            return buildResp(CertErrorResponseEnum.DEBT_TRANSFER_ORDER_NOT_SUPPORTED);
        }
        return null;
    }

    private boolean isDebtTransferOrder(StageOrder stageOrder) {
        String label = stageOrder.getDebtTransferLabel();
        return StringUtils.isNotBlank(label) && !DebtTransferLabelEnum.NONE.name().equals(label);
    }

    /**
     * 构建一个响应结果
     *
     * @param checkParamError 异常枚举
     * @return
     */
    private static OrderSettleCertApplyResp buildResp(CertErrorResponseEnum checkParamError) {
        return OrderSettleCertApplyResp.builder().retMsg(checkParamError.getMessage()).retCode(checkParamError.getCode()).result(StatusEnum.SUCCESS.name()).build();
    }

    /**
     * 结清凭证申请逻辑
     *
     * @param stageOrder   订单信息
     * @param certConfigBo 证书配置对象
     */
    private void settleCertApply(StageOrder stageOrder, CertConfigBo certConfigBo) {
        String orderNo = stageOrder.getStageOrderNo();
        if (stageOrder == null) {
            log.warn("settleCertApply,订单不存在,orderNo:{}", orderNo);
            return;
        }
        try {
            // 检查订单的资方状态是否为已结清
            if (!StageOrderStatus.PAY_OFF.name().equals(stageOrder.getFundStatus())) {
                // 客账已结清但资账未结清(结清存在时间差) → 引导稍后再试
                String unsettledMsg = StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus())
                        ? CertErrorResponseEnum.FUND_SETTLE_PROCESSING.getMessage() : "存在资方未结清的订单";
                sendFailMessage(stageOrder.getFund(), orderNo, unsettledMsg);
                return;
            }
            // 检查订单的是否已经代偿结清
            if (checkMarginSettle(stageOrder, certConfigBo)) {
                sendFailMessage(stageOrder.getFund(), orderNo, "订单已代偿,不符合申请条件");
                return;
            }
            // 检查订单是否为债转订单
            if (isDebtTransferOrder(stageOrder)) {
                sendFailMessage(stageOrder.getFund(), orderNo, "债转订单不支持线上开具凭证");
                return;
            }
            // 获取证书数据信息
            CertDataInfo certDataInfo = getCertDataInfo(orderNo, stageOrder.getFund());
            if (checkCertIfSuccess(certDataInfo)) {
                log.info("结清凭证已处理,{}", JSONObject.toJSONString(certDataInfo));
                return;
            }

            // 先判断老表是否存在
            SettleCert settleCert = getSettleCert(orderNo);
            if (settleCert != null && StringUtils.isNotBlank(settleCert.getS3Path())) {
                log.info("settleCertApply,订单已处理,{}", JSONObject.toJSONString(settleCert));
                convertCertData(settleCert, stageOrder);
                return;
            }

            // 根据证书申请模式的不同执行不同的逻辑
            if (CertApplyModeEnum.HB_APPLY.name().equals(certConfigBo.getApplyMode())) {
                // 构建申请资方证书请求对象并申请证书
                ApplyFundCertReq applyFundCertReq = new ApplyFundCertReq();
                applyFundCertReq.setCertType(CertTypeEnum.SETTLE.name());
                applyFundCertReq.setStageOrderNo(orderNo);
                applyFundCertReq.setBizDate(DateUtils.dateToString(new Date(), DateStyle.YYYYMMDD));
                applyFundCertReq.setBank(stageOrder.getFund());
                fundStandApplyCertHandler.applyCert(applyFundCertReq);
            } else {

                if (certDataInfo != null) {
                    certDataRepository.updateCertUpdateDateByExample(certDataInfo);
                } else {
                    // 构建凭证数据信息对象，包含源文件和目标文件的详细信息
                    CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                            .uid(stageOrder.getUid())
                            .certType(CertTypeEnum.SETTLE.name())
                            .bankCode(stageOrder.getFund())
                            .bankName(BankEnum.valueOf(stageOrder.getFund()).getBankName())
                            .orderNo(stageOrder.getStageOrderNo())
                            .pullStatus(CertPullStatus.PROCESS.name())
                            .loanReceiptNo(stageOrder.getLoanReceiptNo())
                            .bankFileDate(DateUtils.dateToString(Optional.ofNullable(stageOrder.getFundRepayTime()).orElse(new Date()), DateStyle.YYYYMMDD))
                            .build();

                    // 将证书数据信息保存到证书数据信息系统中
                    certDataRepository.saveCertData(certDataInfoBo);
                }
            }
        } catch (Exception e) {
            log.warn("settleCertApply,执行异常,{}", JSONObject.toJSONString(stageOrder), e);
        }
    }

    /**
     * 检查订单是否已经代偿结清
     *
     * @param order
     * @param certConfigBo
     * @return
     */
    private boolean checkMarginSettle(StageOrder order, CertConfigBo certConfigBo) {
        try {
            // 获取凭证配置对象
            if (!Optional.ofNullable(certConfigBo.isSettleMargin()).orElse(false)) {
                return false;
            }
            //过滤代偿
            RepayPlanItemBo repayPlanItemBo = getRepayPlansByLastPeriod(order);
            if (repayPlanItemBo.getActualLabel() == null || ClearingRepayLabelEnum.BENEFIT.getCode().equals(repayPlanItemBo.getActualLabel())) {
                return false;
            }
            return true;
        } catch (Exception e) {
            log.warn("checkMarginSettle,异常,{}", JSONObject.toJSONString(order), e);
        }
        return false;
    }

    private RepayPlanItemBo getRepayPlansByLastPeriod(StageOrder order) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(order.getStageOrderNo(), order.getFund());
        RepayPlanItemBo repayPlanItemBo = repayPlanItemBos.stream().filter(a -> a.getStageNo() == a.getTotalStage()).findFirst().orElse(null);
        return repayPlanItemBo;
    }

    /**
     * 资方不支持的订单，发送失败消息
     *
     * @param bank
     * @param orderNo
     * @param errorMsg
     */
    private void sendFailMessage(String bank, String orderNo, String errorMsg) {
        Map<String, String> msg = new HashMap<>();
        msg.put("bank", bank);
        msg.put("orderNo", orderNo);
        msg.put("status", StatusEnum.FAILED.name());
        msg.put("message", errorMsg);
        dockingProducer.sendSettleCertSuccessMsg(msg);
    }

    private boolean checkCertIfSuccess(CertDataInfo certDataInfo) {
        if (certDataInfo != null && StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())) {
            sendSettleMsg(certDataInfo);
            return true;
        }
        return false;
    }

    private void sendSettleMsg(CertDataInfo certDataInfo) {
        if (!CertTypeEnum.SETTLE.name().equals(certDataInfo.getCertType())) {
            return;
        }
        Map<String, String> msg = new HashMap<>();
        msg.put("bank", certDataInfo.getBankCode());
        msg.put("orderNo", certDataInfo.getOrderNo());
        msg.put("s3Path", certDataInfo.getTargetOssIndex());
        msg.put("s3Bucket", bucketName);
        log.info("sendSettleCertSuccessMsg,{}", msg);
        dockingProducer.sendSettleCertSuccessMsg(msg);
    }

    /**
     * 将老表的数据转到新表 cert_data 中
     *
     * @param settleCert 老结清证明
     * @param stageOrder 新凭证汇总表
     */
    private void convertCertData(SettleCert settleCert, StageOrder stageOrder) {
        CertDataInfoBo certDataInfoBo = CertDataInfoBo.builder()
                .uid(stageOrder.getUid())
                .certType(CertTypeEnum.SETTLE.name())
                .bankCode(stageOrder.getFund())
                .bankName(BankEnum.valueOf(stageOrder.getFund()).getBankName())
                .orderNo(stageOrder.getStageOrderNo())
                .pullStatus(CertPullStatus.SUCCESS.name())
                .loanReceiptNo(stageOrder.getLoanReceiptNo())
                .bankFileDate(DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD))
                .targetOssIndex(settleCert.getS3Path())
                .bucketName(settleCert.getS3Bucket())
                .build();
        // 根据主键选择性更新数据
        certDataRepository.saveCertData(certDataInfoBo);
        CertDataInfo certDataInfo = new CertDataInfo();
        BeanUtils.copyProperties(certDataInfoBo, certDataInfo);
        sendSettleMsg(certDataInfo);
    }

    /**
     * 获取证书数据信息
     *
     * @param orderNo 订单号
     * @param bank    资方
     * @return 证书数据信息对象，如果找不到则返回null
     */
    private CertDataInfo getCertDataInfo(String orderNo, String bank) {
        // 创建证书数据信息查询对象并设置查询条件
        CertDataInfoBo certDataInfoBo = new CertDataInfoBo();
        certDataInfoBo.setCertType(CertTypeEnum.SETTLE.name());
        certDataInfoBo.setBankCode(bank);
        certDataInfoBo.setOrderNo(orderNo);

        // 查询符合条件的证书数据信息列表
        List<CertDataInfo> certDataInfos = certDataQueryService.listCertDataInfo(certDataInfoBo);
        if (CollectionUtils.isNotEmpty(certDataInfos) && certDataInfos.size() > 1) {
            CertDataInfo certDataInfo = certDataInfos.stream().filter(a -> StringUtils.isNotBlank(a.getTargetOssIndex())).findFirst().orElse(null);
            if (certDataInfo != null) {
                return certDataInfo;
            }
        }
        // 如果查询结果为空，则直接返回null
        return CollectionUtils.isEmpty(certDataInfos) ? null : certDataInfos.get(0);
    }

    /**
     * 查询结清凭证
     *
     * @param req 订单结清凭证申请请求对象
     * @return 结清凭证申请响应对象
     */
    @Override
    public OrderSettleCertApplyResp querySettleCert(OrderSettleCertApplyReq req) {
        // 根据订单号和资方获取证书数据信息
        CertDataInfo certDataInfo = getCertDataInfo(req.getOrderNo(), req.getBank());
        if (certDataInfo != null) {
            OrderSettleCertApplyResp orderSettleCertApplyResp = new OrderSettleCertApplyResp();
            orderSettleCertApplyResp.setResult(StatusEnum.PROCESS.name());
            // 如果证书数据信息的拉取状态为成功，则设置响应对象的相应属性
            if (StringUtils.isNotBlank(certDataInfo.getTargetOssIndex())) {
                orderSettleCertApplyResp.setS3Path(certDataInfo.getTargetOssIndex());
                orderSettleCertApplyResp.setS3Bucket(certDataInfo.getBucketName());
                orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());
            }
            return orderSettleCertApplyResp;
        } else {
            // 如果没有找到证书数据信息，则调用旧的结清凭证查询逻辑
            return queryOldSettleCert(req);
        }
    }

    /**
     * 查询旧的结清凭证
     *
     * @param req 订单结清凭证申请请求对象
     * @return 结清凭证申请响应对象
     */
    private OrderSettleCertApplyResp queryOldSettleCert(OrderSettleCertApplyReq req) {

        try {
            OrderSettleCertApplyResp orderSettleCertApplyResp = new OrderSettleCertApplyResp();
            orderSettleCertApplyResp.setResult(StatusEnum.PROCESS.name());
            // 调用结清凭证服务查询结清凭证
            SettleCert settleCert = getSettleCert(req.getOrderNo());

            // 如果查询到的结清凭证状态为成功，则设置响应对象的相应属性
            if (settleCert != null && StringUtils.isNotBlank(settleCert.getS3Path())) {
                orderSettleCertApplyResp.setS3Bucket(bucketName);
                orderSettleCertApplyResp.setS3Path(settleCert.getS3Path());
                orderSettleCertApplyResp.setResult(StatusEnum.SUCCESS.name());
            }
            return orderSettleCertApplyResp;
        } catch (Exception e) {
            log.warn("queryOldSettleCert,{}", JSONObject.toJSONString(req), e);
            return null;
        }
    }

    /**
     * 查询老表是否有数据
     *
     * @param orderNo
     * @return
     */
    private SettleCert getSettleCert(String orderNo) {
        try {
            return settleCertService.querySettleCertByOrderNo(orderNo);
        } catch (Exception e) {
            log.warn("getSettleCert,{}", orderNo, e);
            return null;
        }
    }

    /**
     * 根据资方、资产ID和凭证类型获取凭证配置
     * 优先使用 asset 维度配置，如果没有则降级到 fund 维度配置
     *
     * @param fund     资方代码
     * @param assetId  资产ID（可为空）
     * @param certType 凭证类型
     * @return 凭证配置对象，如果找不到则返回null
     */
    public CertConfigBo getCertConfig(String fund, String assetId, String certType) {
        Map<String, Map<String, CertConfigBo>> fund2CertType2ConfigMap = commonConfigs.getFund2CertType2ConfigMap();
        // 1. 如果 assetId 不为空，优先查找 assetId + certType 配置
        if (assetId != null && !assetId.trim().isEmpty()) {
            Map<String, CertConfigBo> assetMap = fund2CertType2ConfigMap.get(assetId);
            if (assetMap != null) {
                return assetMap.get(certType);
            }
        }
        // 2. 降级到 fund + certType 配置（原有逻辑）
        Map<String, CertConfigBo> certTypeMap = fund2CertType2ConfigMap.get(fund);
        if (certTypeMap != null) {
            return certTypeMap.get(certType);
        }
        return null;
    }


    @Override
    public boolean support(OrderSettleCertApplyReq req) {
        return false;
    }


}
