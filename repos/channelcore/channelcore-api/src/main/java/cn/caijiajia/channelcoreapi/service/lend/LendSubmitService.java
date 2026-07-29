package cn.caijiajia.channelcoreapi.service.lend;

import static cn.caijiajia.channelcoreapi.constants.Method.LEND_SUBMIT;
import java.util.*;

import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.config.ChannelPartnerConfig;
import cn.caijiajia.channelcoreapi.constants.*;
import cn.caijiajia.channelcoreapi.domain.equity.EquityOrderInfoBO;
import cn.caijiajia.channelcoreapi.integration.feature.IFeatureQueryDelegator;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.equity.EquityService;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendResultQueryResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.constants.lend.TeLendApplyStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.channelcoreapi.integration.customercenter.ICustomerCenterDelegator;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.card.CardService;
import cn.caijiajia.channelcoreapi.service.card.QueryCardService;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.service.loan.RepayPlanQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 借款提交
 *
 * @author liuchenglong
 * @date 2025-02-20 14:07
 */
@Slf4j
@Service("apiLendSubmitService")
public class LendSubmitService {
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private LendEngineService lendEngineService;
    @Autowired
    private LendTradeengineService lendTradeengineService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private RepayPlanQueryService repayPlanQueryService;
    @Autowired
    private CustomerService customerService;
    @Autowired
    private QueryCardService queryCardService;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    protected CardService cardService;
    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private CreditQueryService creditQueryService;

    @Autowired
    private EquityService equityService;

    private static final String CLC_USR_HK_LV3_CHL_NAM = "clc_usr_hk_lv3_chl_nam";

    /**
     * 借款提交
     *
     * @param lendSubmitBO 借款提交对象
     * @return LeLendConfirmResultBO
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_SUBMIT)
    public LeLendConfirmResultBO lendSubmit(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO) {
        LendSubmitBusinessType busType = lendSubmitBO.getLendSubmitBusinessType();
        // 账务回灌模式
        if (LendSubmitBusinessType.LOAN_PLAN_PULLED == busType) {
            LeLendSubmitBO leLendSubmitBO = LendMapping.INSTANCE.convertToLeLendSubmitBO(lendSubmitBO);
            // 借款提交
            LeLendSubmitResultBO leLendSubmitResultBO = lendEngineService.submitLend(leLendSubmitBO);
            if (leLendSubmitResultBO == null || !leLendSubmitResultBO.isSuccess()) {
                throw new ApiBizException(ResponseEnum.LEND_SUBMIT_FAIL);
            }
            return new LeLendConfirmResultBO().setOrderNo(leLendSubmitResultBO.getOrderNo());
        }

        try {
            // 幂等检查: 根据流水号查询LE是否已经成功
            LeLendResultBO leLendResultBO = lendEngineService.lendResult(lendSubmitBO.getLendSerial());
            if (Objects.nonNull(leLendResultBO) && StringUtils.isNotBlank(leLendResultBO.getOrderNo())) {
                return new LeLendConfirmResultBO()
                        .setAssetBank(leLendResultBO.getAssetBank())
                        .setAssetProductId(leLendResultBO.getAssetProductId())
                        .setOrderNo(leLendResultBO.getOrderNo())
                        ;
            }
            // 获取卡id
            lendSubmitBO.setCardId((queryCardService.getCardIdByBankCardNo(lendSubmitBO.getBankCardNo())));
            LeLendSubmitBO leLendSubmitBO = LendMapping.INSTANCE.convertToLeLendSubmitBO(lendSubmitBO);
            // 借款提交
            LeLendSubmitResultBO leLendSubmitResultBO = lendEngineService.submitLend(leLendSubmitBO);
            if (leLendSubmitResultBO == null || !leLendSubmitResultBO.isSuccess()) {
                throw new ApiBizException(ResponseEnum.LEND_SUBMIT_FAIL);
            }
            // 借款确认
            LeLendConfirmBO leLendConfirmBO = LendMapping.INSTANCE.convertToLeLendConfirmBO(lendSubmitBO);
            final LeLendConfirmResultBO leLendConfirmResultBO = lendEngineService.confirmLend(leLendConfirmBO);
            if (leLendConfirmResultBO == null || !leLendConfirmResultBO.isSuccess()) {
                throw new ApiBizException(ResponseEnum.LEND_SUBMIT_FAIL);
            }
            return leLendConfirmResultBO;
        } catch (Exception e) {
            log.warn(String.format("LE提交借款申请失败,lendSerial:%s", lendSubmitBO.getLendSerial()), e);
            throw e;
        }
    }

    /**
     * 借款卡参数校验
     *
     * @param lendSubmitBO 借款申请对象
     */
    public void lendSubmitCardCheck(LendSubmitBO lendSubmitBO) {
        // 从客户中心补充绑卡四要素
        if (Indicator.isTrue(lendSubmitBO.getQueryCustomer()) && StringUtils.isNotBlank(lendSubmitBO.getUid())) {
            final CustomerMainBO customerMainBO = customerService.queryMainInfo(lendSubmitBO.getUid());
            if (customerMainBO != null) {
                if (StringUtils.isBlank(lendSubmitBO.getMobile()) && StringUtils.isNotBlank(customerMainBO.getLatestMobile())) {
                    lendSubmitBO.setMobile(customerMainBO.getLatestMobile());
                }
                if (StringUtils.isBlank(lendSubmitBO.getUserName()) && StringUtils.isNotBlank(customerMainBO.getName())) {
                    lendSubmitBO.setUserName(customerMainBO.getName());
                }
                if (StringUtils.isBlank(lendSubmitBO.getIdentificationNo()) && StringUtils.isNotBlank(customerMainBO.getCertificateNo())) {
                    lendSubmitBO.setIdentificationNo(customerMainBO.getCertificateNo());
                }
            }
        }
        // 从卡信息补充绑卡四要素
        if (Indicator.isTrue(lendSubmitBO.getQueryCard()) && StringUtils.isNotBlank(lendSubmitBO.getBankCardNo())) {
            final CardBO cardBO = queryCardService.getCardByBankCardNo(lendSubmitBO.getBankCardNo());
            if (cardBO != null) {
                if (StringUtils.isBlank(lendSubmitBO.getMobile()) && StringUtils.isNotBlank(cardBO.getMobile())) {
                    lendSubmitBO.setMobile(cardBO.getMobile());
                }
                if (StringUtils.isBlank(lendSubmitBO.getUserName()) && StringUtils.isNotBlank(cardBO.getName())) {
                    lendSubmitBO.setUserName(cardBO.getName());
                }
                if (StringUtils.isBlank(lendSubmitBO.getIdentificationNo()) && StringUtils.isNotBlank(cardBO.getCertificateNo())) {
                    lendSubmitBO.setIdentificationNo(cardBO.getCertificateNo());
                }
            }
        }
        ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitBO.getIdentificationNo()), ResponseEnum.PARAM_ERROR, "借款卡参数不能为空-身份证号");
        if (Indicator.isTrue(lendSubmitBO.getCardDataSync())) {
            ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitBO.getContractNo()), ResponseEnum.PARAM_ERROR, "借款卡参数不能为空-协议号");
            ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitBO.getPayChannel()), ResponseEnum.PARAM_ERROR, "借款卡参数不能为空-签约支付通道");
        } else {
            ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitBO.getMobile()), ResponseEnum.PARAM_ERROR, "借款卡参数不能为空-手机号");
            ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitBO.getUserName()), ResponseEnum.PARAM_ERROR, "借款卡参数不能为空-用户姓名");
        }
    }

    /**
     * 查询借款结果
     *
     * @param lendResultQueryReq 查询参数
     * @return 借款结果
     */
    public LendResultQueryResp queryLendResult(LendResultQueryReq lendResultQueryReq) {
        String channel = lendResultQueryReq.getChannel();
        String channelLendSerial = lendResultQueryReq.getChannelLendSerial();
        String channelLoanId = lendResultQueryReq.getChannelLoanId();
        if (StringUtils.isAllBlank(channelLoanId, channelLendSerial)) {
            return LendResultQueryResp.createResp(ResponseEnum.PARAM_ERROR.getCode(),
                    "渠道订单号和渠道借款流水号不能同时为空",
                    LendStatus.SUBMIT_FAIL);
        }
        LendRecord lendRecordBO = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);
        if (lendRecordBO == null) {
            return LendResultQueryResp.createResp(ResponseEnum.LEND_RECORD_NOT_EXIST);
        }
        // 融担场景下只查询本地审核结果
        if (lendResultQueryReq.isQuerLocalLendRecord()) {
            return LendResultQueryResp.createResp(ResponseEnum.SUCCESS.getCode(), lendRecordBO.getMessage(), lendRecordBO.getLoanStatus())
                    .setAuditStatus(Optional.ofNullable(lendRecordBO.getAuditStatus()).map(AuditStatus::name).orElse(null))
                    .setLendSerial(lendRecordBO.getLendSerial())
                    .setStage(lendRecordBO.getStage())
                    .setAmount(lendRecordBO.getAmount())
                    .setOrderNo(lendRecordBO.getOrderNo())
                    .setLendInfo(lendRecordBO.getLendInfo())
                    .setChannelLendSerial(lendRecordBO.getLendSerial())
                    .setChannelLoanId(lendRecordBO.getChannelLoanId());
        }
        // 借款处理中或借款提交失败
        if (LendStatus.isProcessingStatus(lendRecordBO.getLoanStatus()) || LendStatus.isSubmitFailed(lendRecordBO.getLoanStatus())) {
            return LendResultQueryResp.createResp(ResponseEnum.SUCCESS.getCode(), lendRecordBO.getMessage(), lendRecordBO.getLoanStatus())
                    .setAuditStatus(Optional.ofNullable(lendRecordBO.getAuditStatus()).map(AuditStatus::name).orElse(null))
                    .setLendInfo(lendRecordBO.getLendInfo())
                    .setLendSerial(lendRecordBO.getLendSerial())
                    .setChannelLendSerial(channelLendSerial)
                    .setChannelLoanId(lendRecordBO.getChannelLoanId());
        }
        // 查询le借款结果
        LeLendResultBO leLendResultBO = lendEngineService.lendResult(lendRecordBO.getLendSerial());
        if (leLendResultBO == null || !leLendResultBO.isSuccess() || leLendResultBO.getLendStatus() == null) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR, "借款结果返回异常");
        }
        LendStatus lendStatus = LendMapping.INSTANCE.transferLendStatus(leLendResultBO.getLendStatus());
        if (lendStatus == null) {
            throw new ApiBizException(ResponseEnum.SYS_ERROR, "未知的借款状态");
        }
        String message = getMessage(leLendResultBO, lendStatus);
        LendResultQueryResp queryResp = LendResultQueryResp.createResp(ResponseEnum.SUCCESS.getCode(), message, lendStatus)
                .setLendSerial(lendRecordBO.getLendSerial())
                .setChannelLendSerial(channelLendSerial)
                .setChannelLoanId(lendRecordBO.getChannelLoanId());
        // 借款成功时，填充订单信息
        if (Objects.equals(LendStatus.SUCCESS, lendStatus)) {
            final LendRecord firstLendRecord = lendRecordService.queryFirstByChannelAndUid(channel, lendRecordBO.getUid());
            // 获取年化利率
            StageOrderBO stageOrderBO = queryStageOrder(lendRecordBO.getUid(), lendRecordBO.getOrderNo());

            ValidateUtil.checkArgument(stageOrderBO != null, "获取订单信息失败");
            // 查询额度账户
            RiskAccountLimitBO riskAccountLimitBO = riskAccountService.queryRiskAccountLimit(channel, lendRecordBO.getUid());
            ValidateUtil.checkArgument(riskAccountLimitBO != null, "获取额度信息失败");
            String bankName = queryCardService.getBankName(lendRecordBO.getBank(), lendRecordBO.getAssetId());
            queryResp.setStage(stageOrderBO.getTotalStage())
                    .setLentTime(DateUtil.toEpochMilli(lendRecordBO.getLentTime()))
                    //.setLentTime(DateUtil.toEpochMilli(stageOrderBO.getFirstInterestDate()))
                    .setAmount(Optional.ofNullable(stageOrderBO.getLendAmount()).orElse(lendRecordBO.getAmount()))
                    .setInterestRate(stageOrderBO.getAnnualFeeRate())
                    .setOrderNo(lendRecordBO.getOrderNo())
                    .setBankCardNo(lendRecordBO.getBankCardNo())
                    .setBankName(bankName)
                    .setAvailableLimit(riskAccountLimitBO.getAvailableLimit())
                    .setFirstLoan(firstLendRecord != null && leLendResultBO.getOrderNo().equals(firstLendRecord.getOrderNo()) ? Indicator.Y : Indicator.N);
//            // 获取优惠信息
            if (StringUtils.isNotBlank(stageOrderBO.getEquityOrderNo())) {
                EquityOrderInfoBO equityOrderInfo = equityService.getEquityOrderInfo(stageOrderBO.getEquityOrderNo());
                if (equityOrderInfo != null) {
                    equityOrderInfo.setEquityOrderNo(stageOrderBO.getEquityOrderNo());
                    equityOrderInfo.setChannelEquityOrderNo(equityOrderInfo.getChannelEquityOrderNo());
                }
                queryResp.setEquityOrderInfo(equityOrderInfo);
            }
        }
        queryResp.setUpdatedAt(lendRecordBO.getUpdatedAt());
        queryResp.setCuid(lendRecordBO.getCuid());
        return queryResp;
    }

    private String getMessage(LeLendResultBO leLendResultBO, LendStatus lendStatus) {
        // 如果状态为 FAILED，优先返回 RespMsg 或 StatusDesc
        if (LendStatus.FAILED.equals(lendStatus)) {
            return Optional.ofNullable(leLendResultBO.getRespMsg())
                    .orElseGet(() -> Optional.ofNullable(leLendResultBO.getStatusDesc())
                            .orElse(""));
        }
        return lendStatus.getMessage();
    }

    /**
     * 查询订单信息
     *
     * @param uid     用户uid
     * @param orderNo 订单号
     * @return 订单信息
     */
    public StageOrderBO queryStageOrder(String uid, String orderNo) {
        return repayPlanQueryService.stageOrderQuery(uid, orderNo, null);
    }

    /**
     * 获取借款结果
     *
     * @param lendSubmitBO 借款提交对象
     * @return LendResultBO
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_RESULT)
    public LendResultBO getLendResultBO(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO) {
        String lendSerial = lendSubmitBO.getLendSerial();
        // 借据回灌模式
        if (LendSubmitBusinessType.LOAN_PLAN_PULLED == lendSubmitBO.getLendSubmitBusinessType()) {
        	LeLendResultBO leLendResultBO = lendTradeengineService.lendAuditReult(lendSubmitBO.getUid(), lendSerial);
        	return LendMapping.INSTANCE.convertToLendResultBO(leLendResultBO);
        }
        // 由于提交异常，导致查询不到结果的情况，le 返回结果会为空
        LeLendResultBO leLendResultBO = lendEngineService.lendResult(lendSerial);
        return LendMapping.INSTANCE.convertToLendResultBO(leLendResultBO);
    }


    /**
     * lendengine 借款结果通知处理
     *
     * @param leLendResultMessage lendengine 借款结果通知消息
     */
    public void handleLeLendResultNotify(LeLendResultMessage leLendResultMessage) {
        String lendSerial = leLendResultMessage.getSubmitBizSerial();
        String orderNo = leLendResultMessage.getOrderNo();
        LendStatusCode lendStatusCode = leLendResultMessage.getLendStatus();
        if (StringUtils.isBlank(lendSerial) || StringUtils.isBlank(orderNo) || lendStatusCode == null) {
            // 参数缺失不做处理
            return;
        }
        LendStatus lendStatus = LendMapping.INSTANCE.transferLendStatus(lendStatusCode.name());
        if (lendStatus == null || !LendStatus.isTerminalStatus(lendStatus)) {
            // 不是终态状态不做处理
            return;
        }
        //半流程订单处理
        if(processApiHalfLendNotify(leLendResultMessage, lendStatus)){
            // 处理半流程订单，后续不再处理
            return;
        }

        ApiBusinessTypeEnum businessType = ApiBusinessTypeEnum.getByName(leLendResultMessage.getBizType());
        if (businessType == null) {
            // 不是API渠道订单不做处理
            return;
        }

        LendRecord lendRecordBO = lendRecordService.getLendRecord(lendSerial);
        if (lendRecordBO == null) {
            return;
        }
        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(LEND_SUBMIT.getMethod());
        Map<String, Object> facts = new HashMap<>(2);
        ParameterThreadLocal.setRequestChannel(lendRecordBO.getChannel());
        bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, facts);
    }

    private boolean processApiHalfLendNotify(LeLendResultMessage leLendResultMessage,LendStatus lendStatus) {
        String channel = getValueByFeatureKey(leLendResultMessage.getUid());
        if (StringUtils.isEmpty( channel)){
            // 渠道不存在，不处理
            return false;
        }
        String channelAttribute = getChannelPartnerConfig(channel);
        if(!ApiChannelAttributeEnum.API_HALF.name().equals(channelAttribute)){
            // 渠道不是半流程渠道，不处理
            return false;
        }
        // 订单不存在，查询授信记录判断是否为半流程渠道订单
        CreditApplyRecord  creditApplyRecord = creditQueryService.findAcceptApplyRecord(channel,leLendResultMessage.getUid());
        ///通过资产车间-资产属性字段判断接入模式，半流程接入lendrecord需要新增记录
        if (creditApplyRecord != null) {
            // 构建上下文对象
            LendSubmitContext lendSubmitContext = new LendSubmitContext();
            lendSubmitContext.setChannel(channel);
            lendSubmitContext.setLendSerial(leLendResultMessage.getSubmitBizSerial());
            LendSubmitBO lendSubmitBO =  new LendSubmitBO();
            lendSubmitBO.setLendStatus(lendStatus)
                    .setChannelLendSerial(leLendResultMessage.getLendTransId())
                    .setLendSerial(leLendResultMessage.getSubmitBizSerial())
                    .setOrderNo(leLendResultMessage.getOrderNo())
                    .setUid(creditApplyRecord.getUid())
                    .setCuid(creditApplyRecord.getCuid())
                    .setAmount(leLendResultMessage.getLendAmount())
                    .setAuditStatus(AuditStatus.audited)
                    .setStage(leLendResultMessage.getStage())
                    .setBankCardNo(leLendResultMessage.getLendCardId())
                    .setChannel(channel)
                    .setAssetBank(leLendResultMessage.getAssetBank())
                    .setBank(leLendResultMessage.getAssetBank())
                    .setAssetId(leLendResultMessage.getAssetProductId())
                    .setBusinessType(leLendResultMessage.getBizType())
                    .setLendSubmitBusinessType(LendSubmitBusinessType.LOAN_PLAN_RETURNED)
                    .setChannelCreditSerial(creditApplyRecord.getRequestSerial())
                    .setLawId(creditApplyRecord.getLawId())
                    .setLentTime(DateUtil.parseLocalDateTime(leLendResultMessage.getLendTime()));
            lendSubmitContext.setLendSubmitBO(lendSubmitBO);
            String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.LEND_API_HALF.getMethod());
            bizFlowService.runBizFlowV5(bizFlowKey, leLendResultMessage.getSubmitBizSerial(), lendSubmitContext, Maps.newHashMap());
            return true;
        }
        return false;

    }


    /**
     * <strong>融担贷中风险审核消息通知</strong>
     *
     * @param teLendResultMessage
     */
    public void handleTlLendResultNotify(TeLendResultMessage teLendResultMessage) {
    	 String lendSerial = teLendResultMessage.getBizSerial();
         String orderNo = teLendResultMessage.getOrderNo();
         String applyStatus = teLendResultMessage.getApplyStatus();
         if (StringUtils.isBlank(lendSerial) || StringUtils.isBlank(orderNo) || StringUtils.isBlank(applyStatus)) {
             // 参数缺失不做处理
             return;
         }
         // 不是融担订单不做处理 , 消息中没有API_ASSET字段
         if (!StringUtils.startsWithIgnoreCase(teLendResultMessage.getSource(), "RD")) {
        	 return;
         }
         TeLendApplyStatus teApplyStatus = TeLendApplyStatus.instance(applyStatus);
         if (!TeLendApplyStatus.isTerminalStatus(teApplyStatus) && TeLendApplyStatus.AUDITED != teApplyStatus) {
        	 return;
         }
         LendRecord lendRecordBO = lendRecordService.getLendRecord(lendSerial);
         if (lendRecordBO == null) {
             // 订单不存在不做处理
             return;
         }
         String bizFlowKey = channelConfigService.getBizFlowKeyMapping().get(Method.LEND_GUARANTEE_REVIEW.getMethod());
         Map<String, Object> facts = new HashMap<>(2);
         ParameterThreadLocal.setRequestChannel(lendRecordBO.getChannel());
         bizFlowService.callBackBizFlowV2(lendSerial, bizFlowKey, facts);
    }


    /**
     * <strong>借款资信数据保存</strong>
     *
     * @param lendSubmitBO
     */
    public void pushData (LendSubmitBO lendSubmitBO) {
    	final ICreditCoreDelegator creditCoreDelegator = delegatorFactory.getDelegator(ICreditCoreDelegator.class);
    	Map<String,Object> creditCoreData = Optional.ofNullable(lendSubmitBO.getExtendInfo())
    	    	.map(LendExtendInfo::getCreditCoreData).orElse(null);
    	if (MapUtil.isNotEmpty(creditCoreData)) {
        	creditCoreDelegator.pushData(lendSubmitBO.getChannel()
        			, lendSubmitBO.getUid(),
        			MapUtil.of(CreditName.RONGDAN_RH_MODEL.getOut(), lendSubmitBO.getExtendInfo().getCreditCoreData()),
        			lendSubmitBO.getChannelLendSerial(), CreditName.RONGDAN_RH_MODEL);
    	}
    }

    /**
     * <strong>融担放款卡信息保存</strong>
     *
     * @param lendSubmitBO
     */
    public void pushCard(LendSubmitBO lendSubmitBO) {
    	if (StringUtils.isNotBlank(lendSubmitBO.getCardId())) {
    		return;
    	}
    	final ICustomerCenterDelegator customerCenterDelegator = delegatorFactory.getDelegator(ICustomerCenterDelegator.class);
    	CardBO cardBo = customerCenterDelegator.pushCard(new CardBO()
    			.setChannel(lendSubmitBO.getChannel())
    			.setCardNo(lendSubmitBO.getBankCardNo())
    			.setMobile(lendSubmitBO.getMobile())
    			.setUid(lendSubmitBO.getUid())
    			.setName(lendSubmitBO.getUserName())
    			.setLendSerial(lendSubmitBO.getLendSerial())
    			.setCertificateNo(lendSubmitBO.getIdentificationNo()));
    	ValidateUtil.checkArgument(StringUtils.isNotBlank(cardBo.getCardId()),ResponseEnum.SYNC_BIND_CARD_ERROR);
    	lendSubmitBO.setCardId(cardBo.getCardId());
    	lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
    }

    /**
     * 获取魔方输入项 三级渠道归因
     */
    private String getValueByFeatureKey(String uid) {
        final IFeatureQueryDelegator featureQueryDelegator = delegatorFactory.getDelegator(IFeatureQueryDelegator.class);
        return featureQueryDelegator.featureQuery(uid,CLC_USR_HK_LV3_CHL_NAM);
    }

    /**
     * 获取渠道配置
     */
    private String getChannelPartnerConfig(String channel) {
        ChannelPartnerConfig channelPartnerConfig = channelConfigService.getChannelPartnerConfig(channel);
        if(channelPartnerConfig != null){
            return channelPartnerConfig.getChannelAttribute();
        }
        return null;
    }
}
