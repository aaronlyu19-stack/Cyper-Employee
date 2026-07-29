package cn.caijiajia.fundcore.service.standard.credit.check;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.ApplyCreditInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.cutline.CutLineConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.cutline.CutLineModelEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.fundcore.service.standard.bo.CreditBeforeCheckResult;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.*;
import static cn.caijiajia.loanutil.enums.CreditStatusEnum.DENIED;


/**
 * @author zengxiaojie
 */
@Slf4j
@Service
public class CreditStatusCheckServiceImpl extends AbstractCreditBeforeCheckService {

    private static final String CHECK_ITEM = "credit";

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private StageService stageService;

    @Autowired
    private Configs configs;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;

    private static final String CREDIT_BEFORE_CHECK_LEND = "creditBeforeCheckLend";

    private static final String LIGHT_SINGLE_CREDIT_CHECK_IN_LEND = "lightSingleCreditCheckInLend";

    private static final String AUTO_RENEWAL_CREDIT_EFFECTIVE_DATE_BANK = "autoRenewalCreditEffectiveDateBank";

    private static final String CREDIT_CHECK_UNKNOWN_ORDER = "creditCheckUnknownOrder";

    private static final String ONCE_CREDIT_CHECK = "fundcore:once:credit:check:%s";



    /**
     * 首先通过配置，获取是单笔还是循环额度
     * 如果是循环额度，先判断是否有过授信记录，如果已经失败过，就失败（creditApplyStatus = FAIL）；
     * 如果没有失败，判断有效期，如果在有效期内，不需要授信(needCreditApply=NO)，过了有效期，则需要开始授信（needCreditApply = YES）
     * 如果是笔笔授信(needCreditApply = YES)，判断授信检查项是否通过，如果通过(creditApplyStatus=SUCCESS)，则开始授信；否则creditCheckStatus=FAIL，并根据策略判断流程走向
     * <p>
     * 业务流判断的时候，如果creditApplyStatus = FAIL，流程结束；如果needCreditApply = YES，再去判断creditCheckStatus；如果needCreditApply = NO，直接放款
     *
     * @param lendTransBo
     * @return
     */
    @Override
    public CreditBeforeCheckResult check(LendTransBo lendTransBo) {
        // 如果授信检查项不通过，当前process流程不处理
        boolean creditCheckStatus = Optional.ofNullable(lendTransBo.getFlowData()).map(map -> map.get(FACT_CREDIT_CHECK_STATUS))
                .map(status -> StatusEnum.SUCCESS.name().equals(status.toString())).orElse(true);
        if (!creditCheckStatus) {
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);
        }

        LendRule lendRuleConfig;
        if(StringUtils.isNotEmpty(lendTransBo.getLendForm().getAssetId())) {
    	    lendRuleConfig = fundConfigService.getLendRuleConfig(lendTransBo.getBank(), lendTransBo.getLendForm().getAssetId());
       }
        else {
    	    lendRuleConfig = fundConfigService.getLendRuleConfig(lendTransBo.getBank(), lendTransBo.getBank());
       }

        Map<String, Object> resultFacts = new HashMap<>(8);
        if (lendRuleConfig == null || Strings.isNullOrEmpty(lendRuleConfig.getCreditRules())) {
            log.warn("资金配置中心放款环节配置或授信规则为空,bank={},assetId={},bizSerial={}", lendTransBo.getLendForm().getBank(),
                    lendTransBo.getLendForm().getAssetId(), lendTransBo.getLendForm().getBizSerial());
            return CreditBeforeCheckResult.builder()
                    .bizFlowHandlerStatus(BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS)
                    .resultFacts(resultFacts)
                    .build();
        }

        String creditRule = lendRuleConfig.getCreditRules();

        boolean singleSpecialCreidtCheck = false;
        if(configs.getBankAssetidList().containsKey(LIGHT_SINGLE_CREDIT_CHECK_IN_LEND)
                && configs.getBankAssetidList().get(LIGHT_SINGLE_CREDIT_CHECK_IN_LEND).contains(lendTransBo.getBank())){
            singleSpecialCreidtCheck = Optional.ofNullable(lendTransBo.getLendProcess()).map(LendProcessParam::getStageOrder).isPresent();
        }
        if (CREDIT_CIRCLE.equals(creditRule) || singleSpecialCreidtCheck) {
            return circleCreditCheck(lendTransBo, lendRuleConfig);
        }
        return singleCreditCheck(lendTransBo);

    }
    /**
     * 笔笔授信
     */
    private CreditBeforeCheckResult singleCreditCheck(LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();

        // 查询是否已经存在放款处理中的， 且 资方在配置中，则将当前流程挂起
        List<String> checkUnknownOrderBanks = Optional.ofNullable(configs.getBankAssetidList()).map(map -> map.get(CREDIT_CHECK_UNKNOWN_ORDER)).orElse(null);

        if (!CollectionUtils.isEmpty(checkUnknownOrderBanks) && checkUnknownOrderBanks.contains(lendForm.getBank())) {
            List<StageOrder> stageOrders = stageService.queryStageOrderByUid(lendTransBo.getUid(), Lists.newArrayList(StageOrderStatus.UNKNOWN.name()));
            // 如果存在处理中的记录，暂时不处理挂起
            if (!CollectionUtils.isEmpty(stageOrders) && stageOrders.size() > 1 && !stageOrders.get(0).getStageOrderNo().equals(lendForm.getStageOrderNo())) {
                return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, null, String.format("用户%s已存在处理中的放款记录", lendForm.getUid()));
            }
        }

        try {
            creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendTransBo.getLendForm()));
            Pair<String, String> needCredit = Pair.of(NEED_CREDIT_APPLY, YesNoEnum.YES.name());

            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, needCredit, null);
        } catch (Exception e) {
            log.warn("授信记录入库失败,uid={},bizSerial={}", lendForm.getUid(), lendForm.getBizSerial());
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, null, String.format("用户%s的授信记录入库失败", lendForm.getUid()));
        }
    }

    /**
     * 循环额度状态判断
     */
    private CreditBeforeCheckResult circleCreditCheck(LendTransBo lendTransBo, LendRule lendRule) {
        LendForm lendForm = lendTransBo.getLendForm();
        String bank = lendForm.getBank();
        String uid = lendForm.getUid();
        boolean singleSpecialCreidtCheck = true;
        if(configs.getBankAssetidList().containsKey(LIGHT_SINGLE_CREDIT_CHECK_IN_LEND)
                && configs.getBankAssetidList().get(LIGHT_SINGLE_CREDIT_CHECK_IN_LEND).contains(bank)){
            singleSpecialCreidtCheck = false;
        }
        //轻资产直接退出，不走该授信校验，由撞库校验
        if (singleSpecialCreidtCheck && (fundConfigService.ifLightAsset(bank)
                || commonConfigs.getLightAssetCreditLogSupportList().contains(bank))) {
            Pair<String, String> needCredit = Pair.of(NEED_CREDIT_APPLY, YesNoEnum.YES.name());
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, needCredit, null);
        }
        String checkKey = String.format(ONCE_CREDIT_CHECK, lendForm.getUid());
        boolean isLocked = distributedLock.tryLock(checkKey);
        if (isLocked) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfo(lendTransBo.getCreditInfoCondition());
            try {
                // 没有授信记录，插入授信记录，直接走授信流程，设置输入项走授信
                if (ObjectUtils.isEmpty(creditInfo)) {
                    creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendForm));
                    lendTransBo.setBizSupport(BizSupportEnum.CREDIT);
                    Pair<String, String> needCredit = Pair.of(NEED_CREDIT_APPLY, YesNoEnum.YES.name());
                    return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, needCredit, null);
                }

                // 判断是否有卡在授信环节的记录，有的话就暂停等待
                if (CREDIT_PROCESSING_STATUS.contains(creditInfo.getCreditStatus())) {
                    log.info("有正常授信中的记录，业务流暂停,uid={},bizSerial={}", lendForm.getUid(), lendForm.getBizSerial());
                    return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, null, "有正常处理的授信记录，请稍候");
                }

                if (DENIED.name().equals(creditInfo.getCreditStatus())) {
                    return (singleSpecialCreidtCheck ? creditInfoService.checkFundForBidden(bank, creditInfo) : creditInfoService.checkFundForBiddenToSingle(bank, creditInfo)) ? updateCreditInfoReCredit(lendTransBo, creditInfo) : buildCreditDeniedInfo(lendTransBo, lendForm);
                }

                // 授信成功的，判断有效期
                if (CREDIT_SUCCESS_STATUS.contains(creditInfo.getCreditStatus())) {
                    Integer effectiveDay = Optional.ofNullable(lendRule.getCreditPeriod()).orElse(0);
                    if (effectiveDay == 0) {
                        log.warn("循环额度授信有效期配置为0，资方信息,bank={},assetId={},bizSerial={}", lendForm.getBank(), lendForm.getAssetId(), lendForm.getBizSerial());
                    }
                    // 授信结束时间
                    Date creditEndDate = getCreditEndDate(creditInfo, bank, effectiveDay);

                    // 在授信有效期内，直接走放款 或 过了授信有效期，会自动续期
                    if (singleCreditValid(creditEndDate) || autoRenewalCreditEffectiveDate(lendForm.getBank())) {
                        Pair<String, String> needCredit = Pair.of(NEED_CREDIT_APPLY, YesNoEnum.NO.name());
                        if(configs.getBankAssetidList().containsKey(CREDIT_BEFORE_CHECK_LEND)
                                && configs.getBankAssetidList().get(CREDIT_BEFORE_CHECK_LEND).contains(bank)
                                && CreditBeforeCheckLend(lendTransBo, lendForm,creditInfo)){
                            //超30天未借款，重新走授信
                            return updateCreditInfoReCredit(lendTransBo, creditInfo);
                        }
                        if(!singleSpecialCreidtCheck && Optional.ofNullable(creditInfo.getCreditAvailableLimit()).orElse(0) <= 0){
                            //可用额度为0，重新走授信
                            return updateCreditInfoReCredit(lendTransBo, creditInfo);
                        }
                        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, needCredit, null);
                    } else {
                        //授信时间过了，重新走授信
                        return updateCreditInfoReCredit(lendTransBo, creditInfo);
                    }
                }
            } finally {
                distributedLock.unlock(checkKey);
            }
        } else {
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, null, String.format("%s未获取到资源", lendForm.getStageOrderNo()));
        }

        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, null, null);

    }


    private boolean autoRenewalCreditEffectiveDate(String bank) {
        return configs.getBankAssetidList().containsKey(AUTO_RENEWAL_CREDIT_EFFECTIVE_DATE_BANK)
                && configs.getBankAssetidList().get(AUTO_RENEWAL_CREDIT_EFFECTIVE_DATE_BANK).contains(bank);
    }

    private ApplyCreditInfo buildApplyCreditInfoReq(LendForm lendFrom) {
        Map<String, Object> params = new HashMap<>();
        if (Objects.equals(lendFrom.getFundLendMode(), CutLineModelEnum.CUT_LINE_MODE.name())) {
            params.put(CutLineConstant.CUT_LINE_MODE, lendFrom.getFundLendMode());
        }
        return ApplyCreditInfo.builder()
                .uid(lendFrom.getUid())
                .bank(lendFrom.getBank())
                .assetId(lendFrom.getAssetId())
                .bizSerial(lendFrom.getBizSerial())
                .isApplyCredit(true)
                .params(params)
                .shareGroup(standardGrayChecker.queryShareGroup(lendFrom.getBank(), lendFrom.getAssetId()))
                .build();
    }

    private void buildLendFailedResult(LendForm lendForm, LendTransBo lendTransBo) {
        lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("用户已在该资方授信失败，不允许再次授信")
                .orderNo(lendForm.getStageOrderNo())
                .useAmt(lendForm.getAmount())
                .build());
    }

    /**
     * 单次授信时间有效
     *
     * @param creditEndDate 授信结束时间
     * @return true 授信有效期内
     */
    public boolean singleCreditValid(Date creditEndDate) {
        DateTime creditEndTime = new DateTime(creditEndDate);
        return creditEndTime.isAfterNow();
    }

    public CreditBeforeCheckResult updateCreditInfoReCredit(LendTransBo lendTransBo, CreditInfo creditInfo) {
        if (creditInfoService.insertOrUpdateCreditInfo(buildApplyCreditInfoReq(lendTransBo.getLendForm())) == 1) {

            Pair<String, String> needCredit = Pair.of(NEED_CREDIT_APPLY, YesNoEnum.YES.name());
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, needCredit, null);
        } else {
            return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_PAUSE_STATUS, null, String.format("用户%s的授信记录入库失败", lendTransBo.getLendForm().getUid()));
        }
    }

    public CreditBeforeCheckResult buildCreditDeniedInfo(LendTransBo lendTransBo, LendForm lendForm) {
        // 第一次授信失败，再次授信也是失败，直接放款失败
        buildLendFailedResult(lendForm, lendTransBo);
        Pair<String, String> creditStatus = Pair.of(FACT_CREDIT_APPLY_STATUS, StatusEnum.FAIL.name());
        return buildCreditBeforeCheckResult(lendTransBo, BizFlowFactsConstants.BIZ_FLOW_SUCCESS_STATUS, creditStatus, "已有授信失败记录");
    }
    public boolean CreditBeforeCheckLend(LendTransBo lendTransBo, LendForm lendForm,CreditInfo creditInfo) {
        int noLendReCreditDay = 30;
        String noLendReCreditDayKey ="noLendReCreditDay";
        Map bankProperties = configs.getBankProperties().get(lendForm.getBank());
        if(MapUtils.isNotEmpty(bankProperties) && !Objects.isNull(bankProperties.get(noLendReCreditDayKey))){
            noLendReCreditDay = (int) bankProperties.get(noLendReCreditDayKey);
        }
        if(new DateTime(creditInfo.getCreatedAt()).plusDays(noLendReCreditDay).toDate().before(new Date())){
            List<StageOrder> stageOrders = stageOrderService.queryStageOrderByUid(lendForm.getUid());
             return (CollectionUtils.isEmpty(stageOrders) ||
                     stageOrders.stream().filter(stageOrder -> stageOrder.getTransSerial() != null ).map(StageOrder::getTransSerial).collect(Collectors.toList()).isEmpty()) ? true : false;
        }
        return false;
    }

    private Date getCreditEndDate(CreditInfo creditInfo, String bank, int effectiveDay) {
        if (StringUtils.isNotBlank(creditInfo.getRsv2())) {
            return DateUtils.stringToDate(creditInfo.getRsv2(), DateStyle.YYYY_MM_DD);
        }
        Date creditForcedExpiredDate = getCreditForcedExpiredDate(bank);
        return Objects.isNull(creditForcedExpiredDate)
                ? new DateTime(creditInfo.getCreatedAt()).plusDays(effectiveDay).toDate()
                : creditForcedExpiredDate;

    }

    /**
     * 获取配置的资方授信强制过期时间
     *
     * @param bank 资方
     * @return 资方授信强制过期时间
     */
    private Date getCreditForcedExpiredDate(String bank) {
        try {
            Map<String, Map<String, Object>> bankProperties = configs.getBankProperties();
            Map<String, Object> bankPropertiesMap = bankProperties.get(bank);
            if (MapUtils.isEmpty(bankPropertiesMap)) {
                return null;
            }
            String creditForcedExpiredDate = (String) bankPropertiesMap.get("creditForcedExpiredDate");
            if (StringUtils.isBlank(creditForcedExpiredDate)) {
                return null;
            }
            return DateUtils.stringToDate(creditForcedExpiredDate, DateStyle.YYYY_MM_DD);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getCheckItemName() {
        return CHECK_ITEM;
    }


}
