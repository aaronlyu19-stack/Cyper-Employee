package cn.caijiajia.lendengine.lendapply.service.cutline;

import cn.caijiajia.applycenter.common.constant.cutline.CutLineModeEnum;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.bo.LendAuditMsg;
import cn.caijiajia.lendengine.common.config.CutlineLendAuditConfig;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.CommonRequestParametersEnum;
import cn.caijiajia.lendengine.constant.LoanAuditEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowBizPojoGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.ILendBizCacheOperation;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountIntegrationGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendAuditResultMsgResp;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.FacadeMonitorProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.lendengine.util.CryptoUtils;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loan.common.constants.OrderTypeEnum;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditTypeEnum;
import cn.caijiajia.repayengine.common.constant.BizTypeTag;
import cn.caijiajia.riskbizcore.common.constant.ExecuteModeEnum;
import cn.caijiajia.riskbizcore.common.req.LoanAuditReq;
import cn.sunline.cls.param.enums.RepayMethod;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.function.Supplier;


/**
 * 断直连风控审核通用功能服务
 *
 * @author 付晓飞
 * @date 2022/12/2 5:33 下午
 */
@Slf4j
@Service
public class LendApplyCutLineAuditCommonService {

    /**
     * 放款结果key
     */
    private static final String LEND_RESULT_KEY = "orderStatus";
    private static final String LEND_AUDIT_STATUS_KEY = "auditStatus";
    private static final String LEND_AUDIT_REASON_KEY = "message";
    private static final String LEND_AUDIT_OUTS_KEY = "auditParam";
    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;
    @Autowired
    protected BizFlowBizPojoGetter bizFlowBizPojoGetter;
    @Autowired
    protected FacadeMonitorProducer facadeMonitorProducer;
    @Autowired
    private ILendBizCacheOperation lendBizCacheOperation;
    @Autowired
    private CryptoUtils cryptoUtils;
    @Autowired
    private LendengineFunctions functions;
    @Autowired
    private ICardQueryHBCardService cardQueryHbCardService;
    @Autowired
    private FundConfigUtilService fundConfigUtilService;
    @Autowired
    private LoanCoreTrialBfService loanCoreTrialBfService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private Configs configs;
    @Autowired
    protected FundConfigService fundConfigService;

    /**
     * 构建断直连数禾风控审核请求
     *
     * @param input       订单确认请求
     * @param lendApplyBo 订单信息
     * @param lendCardBo  借款卡信息
     * @param userInfo    用户信息
     * @param executeMode 执行模式
     * @return 断直连数禾风控审核请求
     */
    public LoanAuditReq buildInnerLoanAuditReq(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo, ExecuteModeEnum executeMode) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        boolean isFirstLend = BizFlowFieldGetter.firstLend(lendApplyBo);

        PayBo payBo = buildExtInfo(input, lendApplyBo);
        return LoanAuditReq.builder()
                .amount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .bankName(Optional.ofNullable(lendCardBo).map(CardBo::getBankName).orElse(null))
                .businessType(account.getAccountType())
                .cardNo(Optional.ofNullable(lendCardBo).map(CardBo::getCardNo).orElse(null))
                .firstLend(isFirstLend)
                .lendBank(lendRecordDataBo.getBank())
                .customerLimit(account.getPreLimit())
                .availableLimit(account.getPreAvailableLimit())
                .mobile(userInfo.getMobile())
                .name(userInfo.getName())
                .cjjId(CommonRequestParametersEnum.getParametersByParamLocalKey(CommonRequestParametersEnum.CJJ_ID, lendApplyBo.getRequestParam()).orElse("").toString())
                .assetId(lendRecordDataBo.getAssetId())
                .orderNo(lendApplyBo.getStageOrderNo())
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .uid(input.getUid())
                .channel(CommonRequestParametersEnum.getParametersByParamLocalKey(CommonRequestParametersEnum.REQUEST_CHANNEL, lendApplyBo.getRequestParam()).orElse("hb").toString())
                .extInfo(ConvertUtils.toMap(JSON.toJSONString(payBo)))
                .product(account.getProduct() == null ? null : account.getProduct().name())
                .accountNo(payBo.getAccount().getAccountNo())
                // 空跑默认小贷融合模式
                .businessMode(ExecuteModeEnum.isDryrun(executeMode) ? CutLineModeEnum.CUT_LINE_FOCUS_LOAN_MIX_MODE.name() : lendApplyBo.getCutLineMode())
                .executeMode(executeMode)
                .build();
    }

    /**
     * 构建断直连资方风控审核请求
     *
     * @param input       订单确认请求
     * @param lendApplyBo 订单信息
     * @return 断直连资方风控审核请求
     */
    public CipherRequest buildFundLoanAuditReq(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        // bank 和 assetId 根据配置获取
        Map<String, Object> lendParam = getLendParam(input, lendApplyBo,
                lendApplyBo.fetchCutLineInfo().getCutLineBank(), lendApplyBo.fetchCutLineInfo().getCutLineAssetId());
        LELog.info(log, () -> LogPayLoad.of("断直连资方风控审核请求入参", lendParam));
        Map<String, Object> encryptedContext = cryptoUtils.encryptBody(lendParam, lendApplyBo.fetchCutLineInfo().getCutLineBank());
        CipherRequest cipherRequest = new CipherRequest();
        cipherRequest.setBizCode(lendApplyBo.fetchCutLineInfo().getCutLineBank());
        cipherRequest.setVersion(String.valueOf(encryptedContext.get("version")));
        cipherRequest.setContext(String.valueOf(encryptedContext.get("context")));
        return cipherRequest;
    }

    /**
     * 更新风控结果缓存
     *
     * @param input            订单确认请求数据
     * @param loanAuditResp    风控结果
     * @param lendBizCacheEnum 缓存枚举
     */
    public void updateCacheForResult(LendApplyCommitInput input, LeLoanAuditResp loanAuditResp, LendBizCacheEnum lendBizCacheEnum) {
        LendAuditResultMsgResp lendAuditResultMsgResp = LendAuditResultMsgResp.builder()
                .loanAuditStatus(Optional.ofNullable(loanAuditResp.getLoanAuditResp().getLoanAuditStatus()).map(LoanAuditStatusEnum::name).orElse(null))
                .auditSubmitFailed(loanAuditResp.getAuditSubmitFailed())
                .bizSerial(input.getBizSerial())
                .resolved(Boolean.FALSE)
                .build();

        lendBizCacheOperation.save(input.getBizSerial(), lendBizCacheEnum, lendAuditResultMsgResp.getBizSerial(), lendAuditResultMsgResp);
    }

    /**
     * 构建借款监控消息
     *
     * @param input             订单确认请求数据
     * @param lendApplyBo       借款信息
     * @param lendCardBo        借款卡数据
     * @param userInfo          用户信息
     * @param loanAuditTypeEnum 审核类型
     * @return 借款监控消息
     */
    public Map<String, Object> buildLendStepMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, CardBo lendCardBo, UserInfo userInfo, LoanAuditTypeEnum loanAuditTypeEnum) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        Map<String, Object> loanAuditMonitor = Maps.newHashMap();
        loanAuditMonitor.put("uid", input.getUid());
        loanAuditMonitor.put("amount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        loanAuditMonitor.put("availableLimit", account.getPreAvailableLimit());
        loanAuditMonitor.put("bizType", account.getBizType());
        loanAuditMonitor.put("accountType", BusinessTypeEnum.valueOf(account.getAccountType()));
        loanAuditMonitor.put("cardNo", Optional.ofNullable(lendCardBo).map(CardBo::getCardNo).orElse(null));
        loanAuditMonitor.put("mobile", userInfo.getMobile());
        loanAuditMonitor.put("name", userInfo.getName());
        loanAuditMonitor.put("orderNo", lendApplyBo.getStageOrderNo());
        loanAuditMonitor.put("stage", BizFlowFieldGetter.stage(input, lendApplyBo));
        loanAuditMonitor.put("product", account.getProduct());
        loanAuditMonitor.put("assetBank", lendRecordDataBo.getBank());
        loanAuditMonitor.put("assetProductId", lendRecordDataBo.getAssetId());
        loanAuditMonitor.put("loanAuditTypeEnum", loanAuditTypeEnum);
        loanAuditMonitor.put("lendSource", LendSourceService.transferToAlias(lendApplyBo.getLendSource()));
        loanAuditMonitor.put("bizSerial", input.getBizSerial());

        loanAuditMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
        return loanAuditMonitor;
    }

    /**
     * 资方审核结果解析
     *
     * @param auditResult 审核结果
     * @return 审核结果
     */
    public LeLoanAuditResp resolveFundAuditResult(Map<String, Object> auditResult) {
        LeLoanAuditResp auditingResp = LeLoanAuditResp.of(LoanAuditStatusEnum.AUDIT.name(), LoanAuditEnum.CUT_LINE_FUND_AUDIT.getAuditingDes(), null);
        try {
            // 1. 未获取到结果
            if (auditResult == null || !auditResult.containsKey(LEND_RESULT_KEY) || !auditResult.containsKey(LEND_AUDIT_STATUS_KEY)) {
                return auditingResp;
            }
            // 2. 非放款失败
            String lendResultStr = String.valueOf(auditResult.get(LEND_RESULT_KEY));
            TransResultStatus lendResult = EnumUtils.safetyConvert(TransResultStatus.class, lendResultStr);
            if (TransResultStatus.SUCCESS.equals(lendResult)) {
                LELog.warn(log, null, () -> LogPayLoad.of("「风控外审」放款结果异常", auditResult));
                return auditingResp;
            }
            if (!TransResultStatus.FAILED.equals(lendResult)) {
                return auditingResp;
            }
            // 3. 放款失败
            String auditStatus = String.valueOf(auditResult.get(LEND_AUDIT_STATUS_KEY));
            String auditReason = String.valueOf(auditResult.get(LEND_AUDIT_REASON_KEY));
            Map<String, Object> auditOuts = (Map<String, Object>) auditResult.get(LEND_AUDIT_OUTS_KEY);
            LoanAuditStatusEnum loanAudit;
            switch (auditStatus) {
                case "PASS":
                    loanAudit = LoanAuditStatusEnum.PASS;
                    break;
                case "REJECT":
                    loanAudit = LoanAuditStatusEnum.REJECT;
                    break;
                case "NOT_FOUND":
                case "FAILED":
                    loanAudit = LoanAuditStatusEnum.FAIL;
                    break;
                default:
                    loanAudit = LoanAuditStatusEnum.AUDIT;
                    break;
            }
            return LeLoanAuditResp.of(loanAudit.name(), auditReason, auditOuts);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("「风控外审」资方审核结果解析错误", auditResult));
            return auditingResp;
        }
    }

    /**
     * 解析审核结果
     *
     * @param loanAudit       风控审核相关信息
     * @param loanAuditResult 审核结果
     * @param loanAuditEnum   审核类型
     * @return 审核结果枚举
     */
    public LoanAuditStatusEnum resolveLoanAuditStatus(LendApplyBo.LoanAudit loanAudit, Supplier<LeLoanAuditResp> loanAuditResult, LoanAuditEnum loanAuditEnum) {
        LoanAuditStatusEnum loanAuditStatus = loanAudit.fetchAuditStatus(loanAuditEnum);

        if (loanAuditStatus == LoanAuditStatusEnum.PASS || loanAuditStatus == LoanAuditStatusEnum.REJECT || loanAuditStatus == LoanAuditStatusEnum.FAIL) {
            return loanAuditStatus;
        }
        loanAudit.setMsgValid(false);
        if (BooleanUtils.isTrue(loanAudit.getMsgValid())) {
            loanAudit.setMsgValid(Boolean.FALSE);
            return loanAuditStatus;
        }
        loanAuditStatus = loanAuditResult.get().getLoanAuditResp().getLoanAuditStatus();
        return loanAuditStatus;
    }

    /**
     * 构建风控审核消息
     *
     * @param lendApplyBo 订单信息
     * @param input       订单确认请求数据
     * @param lendCard    借款卡
     * @return 风控审核消息
     */
    public LendAuditMsg buildLoanAuditMsg(LendApplyBo lendApplyBo, LendApplyCommitInput input, CardBo lendCard) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendAuditMsg lendAuditMsg = LendAuditMsg.builder()
                .uid(input.getUid())
                .availableLimit(account.getPreAvailableLimit())
                .orderNo(lendApplyBo.getStageOrderNo())
                .totalAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .totalStages(BizFlowFieldGetter.stage(input, lendApplyBo))
                .orderType(OrderTypeEnum.NORMAL.name())
                .businessType(account.getBizType().name())
                .build();

        if (lendCard != null) {
            lendAuditMsg.setBankName(lendCard.getBankName());
            lendAuditMsg.setCardShortNo(StringUtils.right(lendCard.getCardNo(), 4));
            lendAuditMsg.setLendCardBankName(lendCard.getBankName());
        }
        return lendAuditMsg;
    }

    /**
     * 构建订单状态查询请求
     *
     * @param input       订单确认请求参数
     * @param lendApplyBo 订单数据
     * @param userInfo    用户信息
     * @return 订单状态查询请求
     */
    public QueryTradeReq buildQueryTradeReq(LendApplyCommitInput input, LendApplyBo lendApplyBo, UserInfo userInfo) {
        QueryTradeReq queryTradeReq = new QueryTradeReq();
        queryTradeReq.setBizSerial(lendApplyBo.fetchCutLineInfo().getCutLineLendBizSerial());
        queryTradeReq.setStageOrderNo(lendApplyBo.getStageOrderNo());
        queryTradeReq.setAccountNo(userInfo.getCustomerNo());
        queryTradeReq.setUid(input.getUid());
        queryTradeReq.setBank(lendApplyBo.fetchCutLineInfo().getCutLineBank());
        queryTradeReq.setAssetId(lendApplyBo.fetchCutLineInfo().getCutLineAssetId());
        return queryTradeReq;
    }


    /**
     * 判断风控审核是否超时
     * 当在超时灰度内，且风控审核提交到现在，时间差超过配置时间，则为超时；否则无超时
     *
     * @param input
     * @param lendApplyBo
     * @param loanAuditEnum
     * @return
     */
    public boolean cutlineAuditOverTime(LendApplyCommitInput input, LendApplyBo lendApplyBo, LoanAuditEnum loanAuditEnum) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.CUTLINE_LEND_AUDIT_OVERTIME, input.getUid(), configs.getFunGraySwitchNew())) {
            final Map<String, CutlineLendAuditConfig> cutlineLendAuditConfigs = configs.getCutlineLendAuditConfigs();
            return cutlineLendAuditConfigs.containsKey(loanAuditEnum.name()) &&
                    cutlineLendAuditConfigs.get(loanAuditEnum.name()).isTimeout(lendApplyBo.fetchTime().getDoLendAuditTime());
        }
        return false;
    }


    /**
     * 资方放款参数构建
     *
     * @param input       借款提交接口参数
     * @param lendApplyBo 借款订单数据
     * @param bank        资方bank
     * @param assetId     资金包ID
     * @return 放款参数
     */
    private Map<String, Object> getLendParam(LendApplyCommitInput input, LendApplyBo lendApplyBo, String bank, String assetId) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.Account account = lendApplyBo.fetchAccount();

        Optional<CardBo> lendCard = bizFlowBizPojoGetter.lendCard(input, lendApplyBo);
        Optional<CardBo> repayCard = bizFlowBizPojoGetter.repayCard(input, lendApplyBo);
        CustomerInfoRes customerInfoRes = lendBizCacheProxyService.safetyCustomerInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        UserLimitAccount userLimitAccount = lendBizCacheProxyService.safetyUserLimitAccount(input.getBizSerial(), UserAccountGatherReq.builder()
                .uid(input.getUid())
                .accountType(account.getAccountType())
                .userAccType(lendRecordDataBo.getUserAccType())
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build(), null);

        Map<String, Object> requestParam = Maps.newHashMap();
        requestParam.put("amount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
        requestParam.put("stageOrderNo", lendApplyBo.getStageOrderNo());
        if (BizTypeCode.isFLASH_PAY(account.getBizType())) {
            requestParam.put("remark", lendApplyBo.getStageOrderNo());
        }
        requestParam.put("purpose", "merchPay");
        requestParam.put("totalStage", BizFlowFieldGetter.stage(input, lendApplyBo));
        requestParam.put("uid", input.getUid());
        requestParam.put("creditCardNo", lendCard.map(CardBo::getCardNo).orElse(null));
        requestParam.put("supernetBankNo", lendCard.map(CardBo::getSuperNetBankNo).orElse(null));
        requestParam.put("bizSerial", lendApplyBo.getCutLineInfo().getCutLineLendBizSerial());
        requestParam.put("debitCardNo", repayCard.map(CardBo::getCardNo).orElse(null));
        requestParam.put("debitCardReservedPhone", repayCard.map(CardBo::getMobile).orElse(null));
        requestParam.put("limit", functions.getLimitForBosc(account.getPreLimit()));
        requestParam.put("creditTime", userLimitAccount.getCreatedAt());

        requestParam.put("accountNo", customerInfoRes.getCustomerNo());

        requestParam.put("custName", customerInfoRes.getName());
        requestParam.put("idNo", customerInfoRes.getIdentificationNo());
        requestParam.put("lnRate", FeeRateAdaptorUtils.calcFeeRate(lendRecordDataBo.getAnnualFeeRate()));
        requestParam.put("phoneNo", customerInfoRes.getMobile());
        requestParam.put("workAddr", userInfo.getAddress());
        requestParam.put("workName", userInfo.getCompanyName());
        if (StringUtils.isNotBlank(input.getMerchantNo())) {
            requestParam.put("product", input.getMerchantNo());
        }


        if (account.getBizType() == BizTypeCode.FLASH_PAY && BankEnum.AIBANKDCP.name().equals(lendRecordDataBo.getBank())) {
            Optional.ofNullable(lendApplyBo.getExtField().get("bindCardNo")).ifPresent(value -> requestParam.put("creditCardNo", value));
            Optional.ofNullable(lendApplyBo.getExtField().get("job")).ifPresent(value -> requestParam.put("job", value));

            CardQueryOutput hbCards = cardQueryHbCardService.getHBCards(input.getUid());
            // 还享花传入储蓄卡
            if (hbCards != null && CollectionUtils.isNotEmpty(hbCards.getDebitCards())) {
                requestParam.put("debitCardNo", hbCards.getDebitCards().get(0).getCardNo());
            }

            requestParam.put("payMethod", "商城支付");
            requestParam.put("bizType", BizTypeCode.ENJOY_PAY);

        } else {
            requestParam.put("bizType", account.getBizType());
        }

        List<StagePlanBo> stagePlan = trialAndAssembleContextAndGetStagePlan(input, lendApplyBo);
        requestParam.put("planList", stagePlan);

        requestParam.put("assetId", assetId);
        requestParam.put("annualFeeRate", lendRecordDataBo.getActualAnnualFeeRate());

        requestParam.put("comUseType", input.getLendPurpose());
        requestParam.put("bank", bank);
        // 断直连模式
        requestParam.put("cutLineMode", lendApplyBo.getCutLineMode());
        requestParam.put("executeMode", ExecuteModeEnum.NORMAL);
        // 风控三审都是断直连朴道模式
        requestParam.put("fundLendMode", FundLendModeEnum.CUT_LINE_MODE.name());

        requestParam.put("agrSignTime", MapUtils.getString(lendApplyBo.getExtField(), "agrSignTime"));
        Map<String, Object> extFieldNew = new HashMap<>(lendApplyBo.getExtField());
        extFieldNew.put("productCd", input.getProductCd());
        extFieldNew.put("businessType", account.getAccountType());
        if (lendApplyBo.fetchCutLineInfo().getCutLineCreditParam() == null) {
            lendApplyBo.fetchCutLineInfo().setCutLineCreditParam(new HashMap<>(0));
        }
        if (input.getExtField().containsKey("enableStages")) {
            lendApplyBo.fetchCutLineInfo().getCutLineCreditParam().put("enableStages", org.apache.commons.collections4.MapUtils.getObject(input.getExtField(), "enableStages"));
        }
        extFieldNew.put("cutLineCreditParam", lendApplyBo.fetchCutLineInfo().getCutLineCreditParam());
        extFieldNew.put("isFirstLend", BizFlowFieldGetter.firstLend(lendApplyBo));
        extFieldNew.put("availableLimit", account.getPreAvailableLimit());

        requestParam.put("lendSource", LendSourceService.transferToAlias(input.getLendSource()));
        requestParam.put("loanLifeToken", lendApplyBo.getParentBizSerial());
        requestParam.put("extField", extFieldNew);

        return requestParam;
    }

    /**
     * 重资产构建分期信息
     *
     * @param input       借款提交数据
     * @param lendApplyBo 借款订单数据
     * @return 分期信息
     */
    List<StagePlanBo> trialAndAssembleContextAndGetStagePlan(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        if (fundConfigUtilService.isLightAssetBank(lendRecordDataBo.getBank()) || configFunctions.isSpecialLightAsset(lendRecordDataBo.getBank())) {
            LELog.info(log, () -> "轻资产走bankgateway试算: " + lendApplyBo.getStageOrderNo());
            return Lists.newArrayList();
        }

        return trialAndAssembleContextAndGetHeavyAssetStagePlanBos(input, lendApplyBo);
    }

    /**
     * getRepayDay  --  getRepaymentDate  --  getRepaymentDate
     * getInterest  -- getFee  -- (NumberArithmeticUtils.safeAdd(trialPlan.getAdjustInterest(), trialPlan.getInterest()));
     * getFee -- getFee  --  (NumberArithmeticUtils.safeAdd(trialPlan.getAdjustInterest(), trialPlan.getInterest()));
     * getWarrantyFee  -- getWarrantyFee  --  (NumberArithmeticUtils.safeAdd(trialPlan.getWarrantyFee(), trialPlan.getAdjustWarrantyFee()));
     * getTotalAmt  -- getTotalAmount  --  (NumberArithmeticUtils.safeAdd(lendPlanTrial.getPrincipal(), lendPlanTrial.getFee(), lendPlanTrial.getWarrantyFee()));
     * getPrincipal  -- getPrincipal  --  (NumberArithmeticUtils.safeAdd(trialPlan.getAdjustPrincipal(), trialPlan.getPrincipal()));
     * getStage  --  getStageNo  --  getStageNo
     * getMonthFeeRate -- getMonthFeeRate -- (NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED))
     */
    private List<StagePlanBo> trialAndAssembleContextAndGetHeavyAssetStagePlanBos(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LeLoanTrialResp loanTrialResp = loanCoreTrialBfService.trialBeforeLend(lendApplyBo, input, bizFlowBizPojoGetter.notSpecialCoupon(input, lendApplyBo).orElse(null), null);
        BigDecimal monthFeeRate = NumberArithmeticUtils.safeMultiply(loanTrialResp.getActualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED);

        lendApplyBo.getExtField().put("applyTime", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(lendApplyBo.fetchTime().getApplyTime()));
        lendApplyBo.getExtField().put("discountedFeeRate", monthFeeRate);

        List<TrialStagePlanForTrialResp> trialPlans = loanTrialResp.getTrialStagePlanForTrialRespList();
        return buildStagePlanFromTrialResult(lendApplyBo, trialPlans);
    }

    private List<StagePlanBo> buildStagePlanFromTrialResult(LendApplyBo lendApplyBo, List<TrialStagePlanForTrialResp> trialPlans) {
        List<StagePlanBo> stagePlanBos = Lists.newArrayList();

        for (TrialStagePlanForTrialResp entry : trialPlans) {
            StagePlanBo stagePlanBo = new StagePlanBo();

            stagePlanBo.setOrderNo(lendApplyBo.getStageOrderNo());
            stagePlanBo.setStage(entry.getStageNo());
            stagePlanBo.setTotalStage(trialPlans.size());

            stagePlanBo.setPrincipal(NumberArithmeticUtils.safeAdd(entry.getAdjustPrincipal(), entry.getPrincipal()));
            stagePlanBo.setFee(NumberArithmeticUtils.safeAdd(entry.getAdjustInterest(), entry.getInterest()));
            stagePlanBo.setInterest(stagePlanBo.getFee());
            stagePlanBo.setWarrentyFee(entry.getOriginalWarrantyFee());
            // 本期还款的金额
            stagePlanBo.setTotalAmount((NumberArithmeticUtils.safeAdd(stagePlanBo.getPrincipal(), stagePlanBo.getFee(), stagePlanBo.getWarrentyFee())));

            stagePlanBo.setRepayDate(entry.getRepaymentDate());
            stagePlanBo.setRepaymentDate(entry.getRepaymentDate());
            stagePlanBo.setCreatedAt(new Date());

            stagePlanBos.add(stagePlanBo);
        }
        return stagePlanBos;
    }

    private PayBo buildExtInfo(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        PayBo payBo = buildPayBo(input, lendApplyBo);

        payBo.setLeFlowIdentifier(lendApplyBo.getLeFlowIdentifier());
        payBo.setLeFlowBizSerial(input.getBizSerial());

        return payBo;
    }

    private PayBo buildPayBo(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.getLendRecordDataBo();
        LendApplyBo.Time time = lendApplyBo.fetchTime();
        LendApplyBo.Amount amount = lendApplyBo.fetchAmount();
        UserAccountIntegrationGatherReq req = UserAccountIntegrationGatherReq.builder()
                .uid(input.getUid())
                .userAccType(lendRecordDataBo.getUserAccType())
                .accountType(account.getAccountType())
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build();

        PayBo payBo = PayBo.builder()
                .uid(input.getUid())
                .user(lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null))
                .account(lendBizCacheProxyService.safetyAccountIntegration(input.getBizSerial(), req, null))
                .lendAmount(BizFlowFieldGetter.lendAmount(input, lendApplyBo))
                .bizSerial(input.getBizSerial())
                .businessType(account.getBizType().toString())
                .coupon(bizFlowBizPojoGetter.coupon(input, lendApplyBo).orElse(null))
                .lendCard(bizFlowBizPojoGetter.lendCard(input, lendApplyBo).orElse(null))
                .repayCard(bizFlowBizPojoGetter.repayCard(input, lendApplyBo).orElse(null))
                .limit(account.getPreLimit())
                .isFirstLend(BizFlowFieldGetter.firstLend(lendApplyBo))
                .cjjId(CommonRequestParametersEnum.getParametersByParamLocalKey(CommonRequestParametersEnum.CJJ_ID, lendApplyBo.getRequestParam()).orElse("").toString())
                .assetBank(lendApplyBo.fetchCutLineInfo().getCutLineBank())
                .needNewPipe(true)
                .lendAt(time.getApplyTime())
                .applyTime(time.getApplyTime())
                .lendSource(LendSourceService.transferToAlias(lendApplyBo.getLendSource()))
                .stage(BizFlowFieldGetter.stage(input, lendApplyBo))
                .assetProductId(lendApplyBo.fetchCutLineInfo().getCutLineAssetId())
                .productId(null)
                .groupId(null)
                .lendPurpose(input.getLendPurpose())
                .lendType(BizFlowFieldGetter.lendType(input).name())
                .extField(lendApplyBo.getExtField())
                .accountType(account.getAccountType())
                .feeRate(FeeRateAdaptorUtils.calcFeeRateBigDecimal(lendRecordDataBo.getAnnualFeeRate()))
                .customerIRR(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getAnnualFeeRate()))
                .annualFeeRate(FeeRateAdaptorUtils.convertBigDecimal(lendRecordDataBo.getActualAnnualFeeRate()))
                .ignoreLimit(true)
                .firstBizSerial(input.getBizSerial())
                .product(calcProductForPayBo(account.getProduct()))
                .merchantNo(input.getMerchantNo())
                .availableLimit(account.getPreAvailableLimit())
                .bizTypeTag(input.getBizTypeTag())
                .orderType(OrderTypeEnum.NORMAL.name())
                .parentBizSerial(input.getBizSerial())
                .newRouteFlag(true)
                .requestSource(input.getRequestSource())
                .routeVersion(null)
                .applyPrincipal(amount.getApplyPrincipal())
                .reducePrincipal(amount.getReducePrincipal())
                .build();

        payBo.setFirstLendCard(payBo.getLendCard());
        payBo.setLeGenCusOrderNo(lendApplyBo.getCusOrderNo());
        payBo.setLeGenOrderNo(lendApplyBo.getStageOrderNo());
        payBo.setOrderNo(lendApplyBo.getStageOrderNo());
        payBo.setFirstOrderNo(lendApplyBo.getStageOrderNo());
        payBo.setNewLoanCoreFlag(true);
        payBo.setLv1PreAvailableLimit(account.getLv1PreAvailableLimit());
        payBo.setLv2PreAvailableLimit(account.getLv2PreAvailableLimit());
        payBo.setLendTransId(lendApplyBo.getLendApplyNo());
        payBo.setOsType(input.fetchParam().getOsType());
        if (StringUtils.isNotBlank(lendRecordDataBo.getAssetId()) && StringUtils.isNotBlank(lendRecordDataBo.getBank())) {
            FundConfigBasicConfig basicConfig = fundConfigService.getBasicConfig(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
            payBo.setGuaranteeCompany(basicConfig.getPartnerBasicConfigModule().getGuaranteeCompany());
        }
        Optional.ofNullable(account.getProductCd()).map(productCd -> lendBizCacheProxyService.safetyProductSubCdInfo(input.getBizSerial(), productCd, payBo.getStage(), null, null, null))
                .ifPresent(info -> {
                    payBo.setProductGroupCd(info.getProductGroupCd());
                    payBo.setProductCd(info.getProductCd());
                    payBo.setProductSubCd(info.getProductSubCd());
                    payBo.setRepayMethod(RepayMethod.valueOf(info.getRepayMethod()));
                });

        return payBo;
    }

    private String calcProductForPayBo(ProductEnum product) {
        if (product == ProductEnum.ANY_REPAY) {
            return BizTypeTag.REPAY_ANY;
        }
        if (product == null) {
            return null;
        }
        return product.name();
    }

}