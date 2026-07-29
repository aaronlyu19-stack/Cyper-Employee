package cn.caijiajia.fundcore.service.fundcore.repay.pay.impl;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.*;
import cn.caijiajia.fundcore.bo.fundgw.FundGwBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.payment.req.PaymentRequest;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.FundStandardObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.RepayTrialServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl.BenefitRepayTrailServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.fundcore.repay.payment.RepayByPaymentService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.service.gateway.payment.PaymentAdapter;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.benefit.FundStandardBenefitRepayRecordHandler;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.fundcore.support.BizFlowEnhanceClient;
import cn.caijiajia.fundcore.support.BizSystemService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.support.BizSystemService.BIZ_KEY_MAP_CONF;
import static java.util.stream.Collectors.toList;

/**
 * 通用还款接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 16:49
 * @Version 1.0
 **/
@Slf4j
@Service
public class CommonRepayService implements IRepayService {

    private static final String CHANNEL = "channel";

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private RepayLogService repayLogService;
    @Autowired
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private PaymentAdapter paymentAdapter;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayTrialServiceFactory repayTrialServiceFactory;
    @Autowired
    private RepayByPaymentService repayByPaymentService;
    @Autowired
    private YillionRepayNotifyService yillionRepayNotifyService;
    @Autowired
    private ValidationLogService validationLogService;

    @Resource
    private CreditInfoService creditInfoService;

    @Autowired
    private ObtainDataFlowService obtainDataService;

    @Autowired
    private AnyRepayService anyRepayService;

    @Autowired
    private FundStandardBenefitRepayRecordHandler fundStandardBenefitRepayRecordHandler;


    @Autowired
    private BenefitRepayTrailServiceImpl benefitRepayTrailService;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private JointLoanService jointLoanService;

    @Autowired
    private GrayReleaseService grayReleaseService;

    @Autowired
    private FundStandardObtainDataService fundStandardObtainDataService;

    @Autowired
    private StandGraySwitcher standGraySwitcher;

    @Autowired
    private ConfigsService configsService;

    @Autowired
    private BankBizDecisionService bankBizDecisionService;

    @Autowired
    private PlanBizSystemTriggerService planBizSystemTriggerService;


    /**
     * 分期已经结清，不调用资方
     */
    private String ALREADY_PAY_OFF_NOT_INVOKE_FUND = "already_pay_off_not_invoke_fund";
    /**
     * 动码后置流程获取bizflow流程key
     */
    private static final String VCODE_POSTPOSITION_FLOW_KEY = "fundcore_vcode_postposition_flow";

    /**
     * 还款业务逻辑
     *
     * @param repayReq
     * @return
     */
    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.REPAY_FUND_DEDUCT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public RepayResp repay(@FlowNodeBizData(type = ContextBizDataType.PROXY) RepayReq repayReq) {
        String bank = repayReq.getBank();
        // 还款扩展字段
        JSONObject ext = repayReq.getExt();
        // 扣款渠道
        String repayChannel = repayReq.getExt().getString(CHANNEL);
        if (RepayChannelEnum.PAYMENT.toString().equals(repayChannel)) {
            return this.paymentRepay(repayReq);
        } else if (RepayChannelEnum.PAYMENT_SPLIT_ACCOUNT.toString().equals(repayChannel) || checkDeductChannel(ext)) {
            createRepayTransLog(repayReq);
            return this.paymentRepay(repayReq);
        } else if (standGraySwitcher.vcodePostpositionAsset(repayReq.getBank(), repayReq.getUid())) {
            // 针对动码后置，这里是还款申请同步返回流程
            return syncRepayApply(repayReq);
        } else {
            log.info("流水号{}还款参数:{}", repayReq.getBizSerial(), JSONObject.toJSONString(repayReq));
            String bskey = null;
            try {
                if (checkIsAnyRepay(repayReq)) {
                    return anyRepayService.repay(repayReq);
                }
                //生成还款log记录
                bskey = repayLogService.preRepayInfo(repayReq, false);
            } catch (Exception ex) {
                log.warn(String.format("流水号%s还款异常", repayReq.getBizSerial()), ex);
                throw new CjjServerException(ErrorResponse.REPAY_INFO_ERR_CODE, ErrorResponse.REPAY_INFO_ERR_MSG);
            }
            // 执行还款对应的bizFlowTask
            bfTaskThreadFactory.runTask(repayReq.getBizSerial(), bskey, bank);
            return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).build();
        }
    }

    /**
     * 动码后置场景的同步还款申请流程
     * <p>
     * 与异步还款流程不同，该方法同步执行业务流并阻塞等待结果，用于即时获知是否需要动码验证。
     *
     * @param req 还款请求参数
     * @return 还款响应，包含交易状态和是否需要动码验证标识
     */
    private RepayResp syncRepayApply(RepayReq req) {
        String bank = req.getBank();
        log.info("流水号{}同步还款申请参数:{}", req.getBizSerial(), JSONObject.toJSONString(req));

        // 1. 设置数据源路由
        DbKeyThreadlocalStore.setBankThreadLocal(bank);

        // 2. 创建还款交易流水
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        req.setOrderNo(orderNo);
        StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(order.getId(), order.getExtend());
        repayLogService.createRepayTransLog(req, order, orderExtendBo);

        // 3. 组装业务流执行参数
        String bizKey = configs.getBizFlowGrayConf().get(BIZ_KEY_MAP_CONF).get(VCODE_POSTPOSITION_FLOW_KEY);
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecisionByRepayTypeAndAssetId(bank, order.getAssetId(), BizSupportEnum.REPAY.name());
        RepayTransBo bo = buildRepayTransBo(req, order, orderNo);

        // 4. 同步执行业务流程
        BizSystemBo bizSystemBo = planBizSystemTriggerService.dealSystemPlanV2(SystemPlanExecBo.builder()
                .bizKey(bizKey)
                .bizSerial(req.getBizSerial())
                .facts(facts)
                .build(), () -> bo);

        // 5. 解析结果并返回
        RepayResult repayResult = parseBizFlowResponse(bizSystemBo.getBizflowResp());
        return RepayResp.builder()
                .transResult(TransResultStatus.UNKNOWN.toString())
                .needVerifyVcode(BooleanUtils.isTrue(repayResult.getNeedVerifyVcode()))
                .vcodeMobile(repayResult.getVcodeMobile())
                .build();
    }

    /**
     * 构建动码后置还款上下文
     */
    private RepayTransBo buildRepayTransBo(RepayReq req, StageOrder order, String orderNo) {
        RepayWay repayWay = req.getExt() != null && req.getExt().containsKey("repayWay")
                ? RepayWay.valueOf(req.getExt().getString("repayWay")) : null;
        req.getStagePlans().sort(Comparator.comparing(RepayReq.StagePlanBo::getStage));
        List<Integer> stageNos = req.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        boolean cutLineUnion = Objects.equals(CutLineModelEnum.CUT_LINE_MODE_UNION.getModel(), order.getGuaranteeModel())
                || Objects.equals(CutLineModelEnum.CUT_LINE_MODE.name(), order.getLoanOrg());

        return RepayTransBo.builder()
                .bizSupport(BizSupportEnum.REPAY)
                .bizSerial(req.getBizSerial())
                .loanNo(order.getLoanReceiptNo())
                .settle(req.getExt().getBoolean("settle"))
                .assetId(order.getAssetId())
                .uid(req.getUid())
                .bank(req.getBank())
                .stageNoList(stageNos)
                .repayReq(req)
                .orderNo(orderNo)
                .dataJson(new JSONObject())
                .repayWay(repayWay)
                .transType(TransType.REPAY.name())
                .guaranteeModel(order.getGuaranteeModel())
                .cutLineUnionFlag(cutLineUnion)
                .repayCheckGrayFlag(standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), order.getFund(), order.getUid(), order.getAssetId()))
                .collaborativeEntity(order.getCollaborativeEntity())
                .vcodePostpositionAsset(true)
                .build();
    }

    /**
     * 解析业务流执行响应，校验流程是否正常完成
     * <p>
     * 业务流执行成功（SUCCESS）或暂停（PAUSED，等待动码验证）均视为正常结果。
     * 执行失败时优先使用业务流中设置的错误码和错误信息，否则返回通用的还款申请失败提示。
     * </p>
     *
     * @param resp 业务流执行响应，包含执行状态和还款上下文
     * @return 还款结果，包含动码验证等信息
     * @throws CjjServerException 业务流执行失败时抛出，携带具体或通用错误码
     */
    private RepayResult parseBizFlowResponse(BizflowResp<RepayTransBo> resp) {
        // 业务流执行成功或暂停（暂停即等待动码验证）均为正常结果
        if (BizFlowStatus.SUCCESS.equals(resp.getResult()) || BizFlowStatus.PAUSED.equals(resp.getResult())) {
            return resp.getRequestParam().getRepayResult();
        }
        // 优先使用业务流内部设置的错误码和错误信息
        String errCode = resp.getRequestParam().getRepayApplyFailCode();
        String errMsg = resp.getRequestParam().getRepayApplyFailMsg();
        if (StringUtils.isNotBlank(errCode) && StringUtils.isNotBlank(errMsg)) {
            throw new CjjServerException(Integer.parseInt(errCode), errMsg);
        }
        // 兜底：返回通用的还款申请失败提示
        throw new CjjServerException(ErrorResponse.REPAY_APPLY_ERROR_CODE, ErrorResponse.REPAY_APPLY_ERROR_MSG);
    }


    /**
     * 多订单还款逻辑处理
     *
     * @param repayListsReq
     * @return
     */
    @Override
    public RepayResp repayLists(RepayListsReq repayListsReq) {
        String bank = repayListsReq.getBank();
        log.info("流水号{}还款参数:{}", repayListsReq.getBizSerial(), JSONObject.toJSONString(repayListsReq));
        try {
            //生成还款log记录并创建还款业务流
            repayLogService.preRepayInfoList(repayListsReq);
        } catch (Exception ex) {
            log.warn(String.format("流水号%s还款异常", repayListsReq.getBizSerial()), ex);
            throw new CjjServerException(ErrorResponse.REPAY_INFO_ERR_CODE, ErrorResponse.REPAY_INFO_ERR_MSG);
        }
        // 执行还款对应的bizFlowTask
        bfTaskThreadFactory.runTask(repayListsReq.getBizSerial(), getRepayListBsKey(bank), bank);
        return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).build();
    }

    /**
     * deductChannel目前只判断走除资方外，例如担保方的扣款渠道
     *
     * @param ext
     * @return
     */
    private boolean checkDeductChannel(JSONObject ext) {
        return ext.containsKey("deductChannel") && Objects.equals("GUARANTEE", ext.getString("deductChannel"));
    }

    private boolean checkIsAnyRepay(RepayReq repayReq) {
        try {
            String orderNo = repayReq.getStagePlans().get(0).getStageOrderNo();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId())) {
                if (BankEnum.FMBANK.name().equals(repayReq.getBank())) {
                    if (RepayTypeEnum.ONLINE.name().equals(repayReq.getRepayTypeEnum().name())) {
                        Boolean settle = Optional.of(repayReq.getExt()).map(map -> map.getBoolean("settle")).orElse(false);
                        if (settle) {
                            List<RepayReq.StagePlanBo> stagePlanBos = new ArrayList<>();
                            // 由于提前结清，上游也只会传1个分期，所以还要主动把剩下分期也封装进去
                            Integer minStage = repayReq.getStagePlans().stream().min(Comparator.comparingInt(RepayReq.StagePlanBo::getStage)).get().getStage();
                            for (int i = minStage; i <= stageOrder.getTotalStage(); i++) {
                                stagePlanBos.add(RepayReq.StagePlanBo.builder()
                                        .stageOrderNo(stageOrder.getStageOrderNo())
                                        .stage(i)
                                        .totalStage(stageOrder.getTotalStage())
                                        .build());
                            }
                            repayReq.setStagePlans(stagePlanBos);
                        }
                        return false;
                    } else {
                        return true;
                    }
                } else {
                    return true;
                }
            }
        } catch (Exception e) {
            log.warn("检查是否灵活还款异常", e);
        }
        return false;
    }

    private String getRepayBsKey(String bank, String assetId) {
        if (Strings.isNullOrEmpty(assetId)) {
            return repayConfigs.getRepayBizkey().get(bank);
        }

        String bsKey = getRepayBsKey(bank + "." + assetId, null);
        if (Strings.isNullOrEmpty(bsKey)) {
            return getRepayBsKey(bank, null);
        }
        return bsKey;
    }

    private String getRepayListBsKey(String bank) {
        return repayConfigs.getRepayBizkey().get(bank + "_LIST");
    }

    /**
     * 核心扣款
     *
     * @param repayReq
     * @return
     */
    private RepayResp paymentRepay(RepayReq repayReq) {
        UserApplyInfoResp user = this.obtainUserInfoService.getUserInfo(repayReq.getUid());
        String bank = repayReq.getBank();
        try {
            PaymentRequest req = PaymentRequest.builder()
                    .uid(user.getUid())
                    .amount(repayReq.getRepayTotal())
                    .cardNo(repayReq.getCardNo())
                    .certificateNo(user.getIdentificationNo())
                    .name(user.getName())
                    .certificateType("ID_CARD")
                    .cardType("DEBIT")
                    .bizCode(bank)
                    .bizSerial(repayReq.getBizSerial())
                    .build();

            // payment需要assetId时
            BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig() != null ?
                    bankInfoConfigs.getBankInfoConfig().get(bank) : null;
            //临时先写死
            if ((bankInfoConfig != null && bankInfoConfig.getPaymentUseAssetId()) ||
                    BankEnum.CEBTRUST.toString().equals(repayReq.getBank())) {
                String orderNo = StringUtils.isNotBlank(repayReq.getOrderNo()) ?
                        repayReq.getOrderNo() : repayReq.getStagePlans().get(0).getStageOrderNo();
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                req.setBizCode(order.getAssetId());
            } else {
                // 走担保方扣款时，需要上游告诉你bizCode
                String deductBizCode = repayReq.getExt().getString("bizCode");
                Optional.ofNullable(deductBizCode).ifPresent(req::setBizCode);
            }
            // 资方信息为分账
            List<Integer> integerList = repayByPaymentService.getSplitAccountAmount(repayReq);
            req.setShareAmounts(integerList);
            log.info("调用payment请求：{}", JSONObject.toJSONString(req));
            PaymentResultResp paymentResultBo = paymentAdapter.payment(req, req.getBizCode(), repayReq.getWaitResult());

            if (paymentResultBo == null) {
                return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).code(1001).message("超时").build();
            }
            // 分账
            if (TransResultStatus.FAILED.equals(paymentResultBo.getResult()) || TransResultStatus.SUCCESS.equals(paymentResultBo.getResult())) {
                TransLog updateLog = new TransLog();
                updateLog.setResult(paymentResultBo.getResult().name());
                updateLog.setDeductChannel(CollectionUtils.isEmpty(paymentResultBo.getChannels()) ? "" : paymentResultBo.getChannels().get(0));
                updateLog.setMessage(StringUtils.isNotBlank(paymentResultBo.getMessage()) && paymentResultBo.getMessage().length() > 45 ?
                        paymentResultBo.getMessage().substring(0, 44) : paymentResultBo.getMessage());
                if (!paymentResultBo.getExtend().isEmpty()) {
                    updateLog.setMerchDate(Optional.ofNullable(paymentResultBo.getExtend().getDate("transChannelFinalTime")).orElse(new Date()));
                    updateLog.setRespInfo(JSONObject.toJSONString(RepayResult.builder()
                            .repayTime(Optional.ofNullable(paymentResultBo.getExtend().getDate("transChannelFinalTime")).orElse(new Date())).build()));
                }
                transLogService.updateTransLogByBizSerial(updateLog, repayReq.getBizSerial());
            }

            return RepayResp.builder().transResult(paymentResultBo.getResult().name())
                    .code(paymentResultBo.getCode())
                    .message(paymentResultBo.getMessage())
                    .channel(CollectionUtils.isNotEmpty(paymentResultBo.getChannels()) ? paymentResultBo.getChannels().get(0) : "")
                    .merchSerial(paymentResultBo.getMerchSerial())
                    .build();
        } catch (Exception ex) {
            log.warn("repay接口出现异常，请求参数：{}, 异常信息", JSONObject.toJSONString(repayReq), ex);
            return RepayResp.builder().transResult(TransResultStatus.UNKNOWN.toString()).code(1001).message("超时").build();
        }
    }

    /**
     * 还款申请
     *
     * @param repayTransBo
     * @return
     */
    @Override
    public RepayResult repayApply(RepayTransBo repayTransBo) {
        putStagePlansIfAbsent(repayTransBo);
        RepayReq repayReq = repayTransBo.getRepayReq();
        Date now = new Date();
        if (repayTransBo.getDataJson() == null) {
            repayTransBo.setDataJson(new JSONObject());
        }
        repayTransBo.getDataJson().put("zjrcRepayDate", DateUtils.dateToString(now, DateStyle.YYYY_MM_DD));
        if (Objects.equals(repayTransBo.getBank(), BankEnum.JDGOLDBAR.name())) {
            // 绑卡信息
            repayTransBo.getDataJson().put(GwParamKeyConstant.VALIDATION_LOG, getSuccessValidationLog(repayTransBo));
        }
        String reqStr = JSONObject.toJSONString(repayTransBo);

        TransCodeEnum transCodeEnum = TransCodeEnum.REPAY_APPLY;
        // 线下还款
        if (repayTransBo.getOnLineRepay() != null && !repayTransBo.getOnLineRepay()) {
            transCodeEnum = TransCodeEnum.OFFLINE_REPAY;
            // 提前结清
        } else if (Boolean.TRUE.equals(repayTransBo.getSettle())) {
            List<String> supportEarlySettle = configs.getSupportEarlySettle();
            if (CollectionUtils.isNotEmpty(supportEarlySettle) && supportEarlySettle.contains(repayTransBo.getBank())) {
                transCodeEnum = TransCodeEnum.REPAY_ALL;
            }
            // 批扣还款
        } else if (RepayWay.AUTO_DEDUCT.equals(repayTransBo.getRepayWay())) {
            // 优先判断是否存在
            transCodeEnum = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.DEDUCT_REPAY) != null ? TransCodeEnum.DEDUCT_REPAY : TransCodeEnum.REPAY_APPLY;

        }
        transCodeEnum = check2FundRepay(repayTransBo, transCodeEnum);

        if (TransType.INCOME.name().equals(repayTransBo.getTransType()) && transCodeEnum.name().equals(TransCodeEnum.REPAY_APPLY.name())) {
            transCodeEnum = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.INCOME_NOTIFY) != null ? TransCodeEnum.INCOME_NOTIFY : transCodeEnum;
        }

        //南京银行NJBANK非灵活还款
        if (BankEnum.NJBANK.name().equals(repayTransBo.getBank())
                && !"NJBANK_ZHX_LHHK".equals(repayTransBo.getAssetId()) && !"NJBANK_SXJJXZ_LHHK".equals(repayTransBo.getAssetId())) {
            if (!TransType.INCOME.name().equals(repayTransBo.getTransType())) {
                //非灵活还款走标准REPAY业务流,到这里走代扣指令接口调用
                transCodeEnum = TransCodeEnum.DEDUCTION_APPLY;
            }
        }

        //新海尔消金代偿/回购后还款,直接跳过还款申请,走还款查询
        if (BankEnum.HECFC.name().equals(repayTransBo.getBank()) && Boolean.TRUE.equals(repayTransBo.getIsMargin())) {
            RepayResult repayResult = new RepayResult();
            repayResult.setStatus(StatusEnum.SUCCESS);
            return repayResult;
        }

        //代偿还款走代偿推送交易码
        if (Boolean.TRUE.equals(repayTransBo.getIsMargin()) && configsService.isCompensatoryApplyBank(repayTransBo.getBank())) {
            transCodeEnum = TransCodeEnum.COMPENSATORY_APPLY;
        }

        //平安消金incomeNotify
        JSONObject dataJson = repayTransBo.getDataJson();
        if (Objects.nonNull(dataJson.getBoolean("isIncomeNotify")) && dataJson.getBoolean("isIncomeNotify").equals(Boolean.TRUE)) {
            transCodeEnum = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.INCOME_NOTIFY) != null ? TransCodeEnum.INCOME_NOTIFY : transCodeEnum;
        }
        if (BankEnum.PACFC.name().equals(repayTransBo.getBank()) && Objects.nonNull(dataJson.getBoolean("isIncomeNotify")) && dataJson.getBoolean("isIncomeNotify").equals(Boolean.TRUE)) {
            //当为平安消金资方走incomeNotify时,走另一个接口
            transCodeEnum = TransCodeEnum.REPAY_CHARGE;
            //走过repay再走income通知的时候 repay的还款申请号需要带进来传给资方
            JSONObject extJson = repayReq.getExt();
            TransLog transLog = transLogService.getSuccessLogByOrderNoAndStageNoAndTransType(repayTransBo.getOrderNo(), Collections.min(repayTransBo.getStageNoList()), "REPAY");
            if (transLog != null) {
                String pacfcWithholdSerialNo = transLog.getSerialNo();
                extJson.put("pacfcWithholdSerialNo", pacfcWithholdSerialNo);
                repayReq.setExt(extJson);
                repayTransBo.setRepayReq(repayReq);
                reqStr = JSONObject.toJSONString(repayTransBo);
            }
        }
        transCodeEnum = getTransCodeByRepayApply(repayTransBo, transCodeEnum);

        // 联合贷调用网关
        if (standardGrayChecker.sendMessageGray(StandardBusinessTypeEnum.SEND_MESSAGE_GRAY.name(), TransCodeEnum.REPAY_APPLY.name(),
                repayReq.getBank(), repayReq.getUid(), repayTransBo.getAssetId())) {
            return sendFundGwMessage(repayTransBo, repayReq, TransCodeEnum.REPAY_APPLY, reqStr);
        }

        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), transCodeEnum, reqStr, RepayResult.class);
    }

    private TransCodeEnum getTransCodeByRepayApply(RepayTransBo repayTransBo, TransCodeEnum transCodeEnum) {
        Map<String, Integer> resultMap = repayTransBo.getResultMap();
        if (resultMap != null && 1 != Optional.ofNullable(resultMap.get(RepayCheckEnum.SETTLE_ADVANCE.name())).orElse(0)) {
            TransCodeEnum singleRepayTrial = TransCodeEnum.SINGLE_REPAY_APPLY;
            return fundGatewayAdaptor.containsFundGwConfigByKey(repayTransBo.getBank(), singleRepayTrial) ? singleRepayTrial : transCodeEnum;
        }
        return transCodeEnum;
    }

    public void putStagePlansIfAbsent(RepayTransBo repayTransBo) {
        if (CollectionUtils.isNotEmpty(repayTransBo.getStagePlans())) {
            return;
        }
        RepayReq repayReq = repayTransBo.getRepayReq();
        List<Integer> stageNos = repayReq.getStagePlans().stream()
                .map(RepayReq.StagePlanBo::getStage)
                .collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayReq.getOrderNo(), stageNos);
        repayTransBo.setStagePlans(stagePlans);
    }

    private TransCodeEnum check2FundRepay(RepayTransBo repayTransBo, TransCodeEnum transCodeEnum) {
        try {
            if (!TransType.REPAY.name().equals(repayTransBo.getTransType())) {
                return transCodeEnum;
            }
            JSONObject fundGwConfigByKey = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.REPAY_FUND_APPLY);
            if (fundGwConfigByKey == null) {
                return transCodeEnum;
            }

            if (TransCodeEnum.REPAY_APPLY.equals(transCodeEnum)) {
                return TransCodeEnum.REPAY_FUND_APPLY;
            }
            if (TransCodeEnum.REPAY_QUERY.equals(transCodeEnum)) {
                return TransCodeEnum.REPAY_FUND_QUERY;
            }
            return transCodeEnum;
        } catch (Exception e) {
            log.warn("CommonRepayService.repay异常,{}", repayTransBo, e);
            return transCodeEnum;
        }
    }

    /**
     * 还款数据推送资方
     *
     * @param repayTransBo
     * @return
     */
    @Override
    public RepaySyncResult repaySync(RepayTransBo repayTransBo) {
        String reqStr = JSONObject.toJSONString(repayTransBo);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_SYNC, reqStr, RepaySyncResult.class);
    }

    private ValidationLog getSuccessValidationLog(RepayTransBo repayTransBo) {
        LendForm lendForm = new LendForm();
        lendForm.setUid(repayTransBo.getUid());
        lendForm.setDebitCardNo(repayTransBo.getRepayReq().getCardNo());
        ValidationLog validationLog = validationLogService.querySuccessValidationLog(lendForm);
        return Optional.ofNullable(validationLog).orElse(new ValidationLog());
    }

    @Override
    public RepayResult repayNotify(RepayTransBo repayTransBo) {
        if (BankEnum.YILLION.toString().equals(repayTransBo.getBank())) {
            return yillionRepayNotifyService.doAfterRepayOver(repayTransBo);
        }
        TransCodeEnum codeEnum = TransCodeEnum.REPAY;
        String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
        repayTransBo.setRepayApplyNo(repayNo);
        TransLog transLog = new TransLog();
        transLog.setSerialNo(repayNo);
        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
        boolean isSettleAdvance = repayTransBo.getSettle() != null && repayTransBo.getSettle();
        if (isSettleAdvance) {
            codeEnum = TransCodeEnum.REPAY_ALL;
        }
        repayTransBo.getDataJson().put("channel", configs.getChannel().get(repayTransBo.getBank()));
        String reqStr = JSONObject.toJSONString(repayTransBo);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), codeEnum, reqStr, RepayResult.class);
    }

    /**
     * 资方扣款结果查询
     *
     * @param repayTransBo
     * @return
     */
    @Override
    public RepayResult repayQuery(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        //众邦查询需要流水号
        if (BankEnum.ZBANK.name().equals(repayTransBo.getBank())) {
            repayTransBo.setRequestNo(sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY));
        }

        String reqStr = JSONObject.toJSONString(repayTransBo);

        TransCodeEnum transCodeEnum = TransCodeEnum.REPAY_QUERY;
        if (RepayWay.AUTO_DEDUCT.equals(repayTransBo.getRepayWay())) {
            transCodeEnum = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.DEDUCT_REPAY_QUERY) != null ? TransCodeEnum.DEDUCT_REPAY_QUERY : TransCodeEnum.REPAY_QUERY;
        }

        if (TransType.INCOME.name().equals(repayTransBo.getTransType()) && transCodeEnum.name().equals(TransCodeEnum.REPAY_QUERY.name())) {
            transCodeEnum = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.INCOME_NOTIFY_QUERY) != null ? TransCodeEnum.INCOME_NOTIFY_QUERY : transCodeEnum;
        }

        transCodeEnum = check2FundRepay(repayTransBo, transCodeEnum);

        //平安消金incomeNotify
        JSONObject dataJson = repayTransBo.getDataJson();
        if (Objects.nonNull(dataJson.getBoolean("isIncomeNotify")) && dataJson.getBoolean("isIncomeNotify").equals(Boolean.TRUE)) {
            transCodeEnum = fundGatewayAdaptor.getFundGwConfigByKey(repayTransBo.getBank(), TransCodeEnum.INCOME_NOTIFY_QUERY) != null ? TransCodeEnum.INCOME_NOTIFY_QUERY : transCodeEnum;
        }
        if (BankEnum.PACFC.name().equals(repayTransBo.getBank()) && Objects.nonNull(dataJson.getBoolean("isIncomeNotify")) && dataJson.getBoolean("isIncomeNotify").equals(Boolean.TRUE)) {
            //平安消金线下还款查询走还款通知接口(pacfc.repay.query)
            transCodeEnum = TransCodeEnum.REPAY_CHARGE_QUERY;
        }

        //南京银行NJBANK非灵活还款
        if (BankEnum.NJBANK.name().equals(repayTransBo.getBank())
                && !"NJBANK_ZHX_LHHK".equals(repayTransBo.getAssetId()) && !"NJBANK_SXJJXZ_LHHK".equals(repayTransBo.getAssetId())) {
            if (!TransType.INCOME.name().equals(repayTransBo.getTransType())) {
                //非灵活还款走标准REPAY业务流,到这里走代扣指令接口调用
                transCodeEnum = TransCodeEnum.DEDUCTION_APPLY;
            }
        }

        // 联合贷调用网关
        if (repayReq != null && standardGrayChecker.sendMessageGray(StandardBusinessTypeEnum.SEND_MESSAGE_GRAY.name(), TransCodeEnum.REPAY_QUERY.name(),
                repayReq.getBank(), repayReq.getUid(), repayTransBo.getAssetId())) {
            return sendFundGwMessage(repayTransBo, repayReq, TransCodeEnum.REPAY_QUERY, reqStr);
        }

        //新海尔消金代偿/回购后还款,直接跳过还款申请,走还款查询
        if (BankEnum.HECFC.name().equals(repayTransBo.getBank()) && Boolean.TRUE.equals(repayTransBo.getIsMargin())) {
            transCodeEnum = TransCodeEnum.COMPENSATORY_NOTIFY;
        }

        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), transCodeEnum, reqStr, RepayResult.class);
    }

    /**
     * 新的调用网关的函数
     *
     * @param repayTransBo  还款上下文
     * @param repayReq      还款请求参数
     * @param transCodeEnum 交易场景
     * @param reqStr        请求对象
     * @return 返回结果
     */
    private RepayResult sendFundGwMessage(RepayTransBo repayTransBo, RepayReq repayReq,
                                          TransCodeEnum transCodeEnum, String reqStr) {
        return fundGatewayAdaptor.sendMsgByFundGwBo(FundGwBo.builder()
                .bankCode(repayReq.getBank())
                .assetId(repayTransBo.getAssetId())
                .businessType(transCodeEnum)
                .isJointLoan(jointLoanService.repaySceneIsJointLoan(repayTransBo))
                .jointLoanCurBank(repayTransBo.getLeadBank())
                .build(), reqStr, RepayResult.class);
    }

    /***
     * 还款分账明细
     * @param commonRepayTrialReq
     * @return
     */
    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.REPAY_FUND_REPAY_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public CommonRepayTrialResp getPaymentQuery(@FlowNodeBizData(type = ContextBizDataType.PROXY) CommonRepayTrialReq commonRepayTrialReq) {
        CommonRepayTrialResp paymentQuery = fundStandardBenefitRepayRecordHandler.getPaymentQuery(commonRepayTrialReq);
        if (paymentQuery != null) {
            return paymentQuery;
        }
        if (benefitRepayTrailService.preCheck(commonRepayTrialReq)) {
            return benefitRepayTrailService.getPaymentQuery(commonRepayTrialReq);
        }
        return repayTrialServiceFactory.getService(commonRepayTrialReq.getBank()).getPaymentQuery(commonRepayTrialReq);

    }

    /**
     * 创建线下还款流水号
     *
     * @param repayReq
     */
    protected void createRepayTransLog(RepayReq repayReq) {
        String repayNo = sequenceUtil.getSeqNo(repayReq.getBank(), BizSupportEnum.REPAY);
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBeginStage(repayReq.getStagePlans().get(0).getStage());
        transLog.setEndStage(repayReq.getStagePlans().get(repayReq.getStagePlans().size() - 1).getStage());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setAmount(repayReq.getRepayTotal());
        transLog.setTransType(TranType.REPAY.toString());
        transLog.setSerialNo(repayNo);
        if (RepayTypeEnum.OFFLINE.equals(repayReq.getRepayTypeEnum())) {
            transLog.setSubTransType(repayReq.getBank() + "_" + TranType.OFFLINE_REPAY.toString());
        } else {
            transLog.setSubTransType(repayReq.getBank() + "_" + TranType.REPAY.toString());
        }
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        transLog.setDeductChannel(repayReq.getExt().getString(CHANNEL));
        this.transLogService.insertSelective(transLog);
    }

    public void prepareRepayParam(RepayTransBo repayTransBo) {
        if (BankEnum.QINNOBANK.name().equals(repayTransBo.getBank())) {
            return;
        }
        List<Integer> stageNoList = Optional.ofNullable(repayTransBo.getRepayReq()).map(RepayReq::getStagePlans)
                .orElse(Lists.newArrayList())
                .stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        repayTransBo.setLoanNo(order.getLoanReceiptNo());
        if (CollectionUtils.isNotEmpty(stageNoList)) {
            repayTransBo.setStageNoList(stageNoList);
        }
        boolean settle = stagePlanService.settleAdvance(
                stagePlanService.getStagePlans(order.getStageOrderNo(), repayTransBo.getStageNoList()),
                repayTransBo.getBank());
        repayTransBo.setSettle(settle);
        repayTransBo.setUid(order.getUid());
        String openId = creditInfoService.obtainFundOpenId(CreditInfoCondition.builder()
                .uid(order.getUid())
                .bank(order.getFund()).assetId(order.getAssetId()).build());
        repayTransBo.setBankAccountNo(openId);
    }

    /**
     * 确认还款划扣  部分资金方，发起还款申请之后，还需要再次发起划扣才能完成还款
     *
     * @param repayTransBo
     * @return
     */
    @Override
    public RepayResult confirmRepayDeduction(RepayTransBo repayTransBo) {
        RepayResult repayResult = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.CONFIRM_REPAY_DEDUCTION, JSONObject.toJSONString(repayTransBo), RepayResult.class);
        return repayResult;
    }

    /**
     * 还款体系化取数-策略版
     * 通过灰度发布服务控制新老版本切换
     *
     * @param repayTransBo 还款交易BO
     * @return 取数结果
     */
    @Override
    public JSONObject obtainDataByStrategy(RepayTransBo repayTransBo) {
        String uid = repayTransBo.getRepayReq().getUid();
        String bank = repayTransBo.getBank();
        String assetId = repayTransBo.getAssetId();

        return grayReleaseService.execute(uid, bank, assetId,
                () -> obtainDataByStrategyOld(repayTransBo),
                () -> obtainDataByStrategyNew(repayTransBo),
                "标准流程还款取数-repayObtainDataByStrategy");
    }

    /**
     * 新版还款取数策略
     * 基于标准化配置进行动态取数，支持四种取数类型：RPC、FEATURE、MYSQL、SPEL
     *
     * @param repayTransBo 还款交易BO，包含业务场景、数据上下文等信息
     * @return 取数结果JSONObject，包含还款所需的各项数据；如果配置不存在则返回null
     */
    private JSONObject obtainDataByStrategyNew(RepayTransBo repayTransBo) {
        return fundStandardObtainDataService.standardObtainDataByScene(repayTransBo.getBizSupport().name(), ObtainParamBo.builder()
                .uid(repayTransBo.getRepayReq().getUid())
                .cardNo(repayTransBo.getRepayReq().getCardNo())
                .bank(repayTransBo.getBank())
                .assetId(repayTransBo.getAssetId())
                .orderNo(repayTransBo.getRepayReq().getOrderNo())
                .stageNoList(repayTransBo.getStageNoList())
                .bizSerial(repayTransBo.getRepayReq().getBizSerial())
                .build());
    }

    /**
     * 老版还款取数策略
     * 基于策略配置进行取数，兼容旧版逻辑
     *
     * @param repayTransBo 还款交易BO
     * @return 取数结果
     */
    private JSONObject obtainDataByStrategyOld(RepayTransBo repayTransBo) {
        if (repayTransBo.getSparklingStrategyOutBo() == null ||
                repayTransBo.getSparklingStrategyOutBo().getRepayDataFetch() == null) {
            return null;
        }

        String bank = repayTransBo.getBank();
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        Map<String, Object> params = new HashMap<>(8);
        params.put("uid", repayTransBo.getRepayReq().getUid());
        params.put("cardNo", repayTransBo.getRepayReq().getCardNo());
        params.put("orderNo", repayTransBo.getOrderNo());
        params.put("bank", repayTransBo.getBank());
        params.put("stageNos", stageNoList);

        SparklingStrategyOutBo.DataFetchConfig repayDataFetch = repayTransBo.getSparklingStrategyOutBo().getRepayDataFetch();
        JSONObject jsonObject = new JSONObject();
        if (CollectionUtils.isNotEmpty(repayDataFetch.getTemplateAndParamKeys())) {
            jsonObject = obtainDataService.obtainData(bank, repayDataFetch.getTemplateAndParamKeys(), ObtainTypeEnum.REPAY, params);
        }

        // 自定义取数
        JSONObject selfJsonObject = new JSONObject();
        if (CollectionUtils.isNotEmpty(repayDataFetch.getObtainDateExpressionBos())) {
            selfJsonObject = obtainDataService.obtainData(null, repayDataFetch.getObtainDateExpressionBos(), null, repayTransBo);
        }
        jsonObject.putAll(selfJsonObject);
        return jsonObject;
    }

    @Override
    public RepayConfirmResult repayConfirm(RepayTransBo repayTransBo) {
        String reqStr = JSONObject.toJSONString(repayTransBo);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_CONFIRM, reqStr, RepayConfirmResult.class);
    }

    @Override
    public CompensatoryNotifyResult compensatoryNotify(RepayTransBo repayTransBo) {
        if (repayTransBo.getDataJson() != null && !repayTransBo.getDataJson().containsKey("userApplyInfoResp")) {
            JSONObject selfDataJson = obtainDataService.obtainDate(repayTransBo.getBank(), ObtainTypeEnum.COMPENSATORY_NOTIFY, repayTransBo);
            Optional.ofNullable(selfDataJson).ifPresent(json -> repayTransBo.getDataJson().putAll(json));
        }
        String reqStr = JSONObject.toJSONString(repayTransBo);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.COMPENSATORY_NOTIFY, reqStr, CompensatoryNotifyResult.class);
    }

    /**
     * 轻资产资方针对已经结清的订单，不调用资方，直接返回成功
     *
     * @param repayTransBo
     * @return
     */
    public boolean alreadyPayOffNotInvokeFund(RepayTransBo repayTransBo) {
        // 判断分期是否已结清
        boolean lightAssetFlag = fundConfigService.ifLightAsset(repayTransBo.getBank(), repayTransBo.getAssetId());
        try {
            if (lightAssetFlag && configs.getBankAssetidList().containsKey(ALREADY_PAY_OFF_NOT_INVOKE_FUND) && configs.getBankAssetidList().get(ALREADY_PAY_OFF_NOT_INVOKE_FUND).contains(repayTransBo.getBank())) {
                // 查询是否已经结清
                List<StagePlan> stagePlanByOrderNoAndStageNo = stagePlanService.getStagePlanByOrderNoAndStageNo(repayTransBo.getOrderNo(), repayTransBo.getStageNoList(), repayTransBo.getBank());
                long payOffCnt = stagePlanByOrderNoAndStageNo.stream().filter(plan -> plan.getFundStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                        && plan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.name())).count();
                if (payOffCnt == repayTransBo.getStageNoList().size()) {
                    RepayResult buildResult = RepayResult.builder()
                            .status(StatusEnum.FAIL)
                            .retMsg("分期已结清")
                            .build();
                    repayTransBo.setRepayResult(buildResult);
                    repayTransBo.setRejectPhase(RejectPhaseEnum.REPAY_FAILED_IN.name());

                    return true;
                }
            }
        } catch (Exception e) {
            log.warn("判断是否调用资方查询还款状态异常", e);
        }
        return false;
    }

    @Override
    public RepayResult jointLoanFundIncomeApply(RepayTransBo repayTransBo) {
        putStagePlansIfAbsent(repayTransBo);
        if (repayTransBo.getDataJson() == null) {
            repayTransBo.setDataJson(new JSONObject());
        }
        String reqStr = JSONObject.toJSONString(repayTransBo);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.INCOME_NOTIFY, reqStr, RepayResult.class);
    }

    @Override
    public RepayResult jointLoanFundIncomeQuery(RepayTransBo repayTransBo) {
        String reqStr = JSONObject.toJSONString(repayTransBo);
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.INCOME_NOTIFY_QUERY, reqStr, RepayResult.class);
    }

}
