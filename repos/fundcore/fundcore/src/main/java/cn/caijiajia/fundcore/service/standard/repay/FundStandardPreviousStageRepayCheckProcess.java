package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.FundIncomeHoldRuleModule;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.CheckNeedRepayTrailServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial.FundConfigRepayTrialCheckService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.service.standard.repay.analyse2marker.FundStandardRepayAnalyse2Marker;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.hutool.core.map.MapUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.CommonConstant.NEED_DERATE_SYNC;
import static cn.caijiajia.fundcore.constant.CommonConstant.SYN_AFTER_REPAY_NOTIFY_SUCCESS;

/**
 * 上一期还款检查
 *
 * @author liuchenglong
 * @date 2022/01/19/5:54 下午
 */
@Slf4j
@Service
public class FundStandardPreviousStageRepayCheckProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CheckNeedRepayTrailServiceFactory checkNeedRepayTrailServiceFactory;
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private Configs configs;
    @Autowired
    private FundConfigRepayTrialCheckService fundConfigRepayTrialCheckService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private FundStandardRepayAnalyse2Marker fundStandardRepayAnalyse2Marker;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            boolean repayCheckGrayFlag = repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId());
            int minStage = repayTransBo.getStageNoList().stream().mapToInt(Integer::intValue).min().orElse(1);
            if (minStage > 1) {
                StagePlanExample stagePlanExample = new StagePlanExample();
                stagePlanExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getOrderNo()).andStageNoLessThan(minStage);
                List<StagePlan> stagePlans = stagePlanService.selectByExample(stagePlanExample);
                boolean hasStageNotPayOff = stagePlans.stream().anyMatch(stagePlan -> !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()));
                List<TransLog> transLogList = transLogService.getLogByOrderNoAndTypeAndResult(repayTransBo.getOrderNo(), TransType.DEBT_REPAY.name(), TransResultStatus.UNKNOWN.name(), null);
                boolean hasDebtRepayUnknown = transLogList.stream().anyMatch(log -> log.getBeginStage() < minStage);
                if (hasStageNotPayOff || hasDebtRepayUnknown) {
                    String msg = hasStageNotPayOff ? "存在结清之前没有清分的期数，先hold住" : "存在推送资方没有成功的业务，先hold住";
                    log.info("{} bizSerial={}", msg, repayTransBo.getBizSerial());
                    return createPausedProcessResult(msg);
                }
            }
            // 资金配置中心灰度判断逻辑
            if (repayCheckGrayFlag) {
                StagePlan stagePlanByStage = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), 1);
                FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(stagePlanByStage.getFund(), stagePlanByStage.getAssetId());
                FundIncomeHoldRuleModule fundIncomeHoldRuleModule = fundConfigFundRepayRule.getFundIncomeHoldRuleModule();
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
                Date bizDate = order.getBizDate();
                int earlyRepayPushIntervalDaysAfterLendDate = fundIncomeHoldRuleModule.getEarlyRepayPushIntervalDaysAfterLendDate() != null ? fundIncomeHoldRuleModule.getEarlyRepayPushIntervalDaysAfterLendDate() : 0;
                Date supportRepayDate = DateUtils.addDay(bizDate, earlyRepayPushIntervalDaysAfterLendDate);
                if (DateUtils.compareDate(new Date(), supportRepayDate) < 0) {
                    // 拿放款日加上时间
                    // 20号放款日，D+2可还款也就是22号可还。当天时间 >= 22号
                    return createPausedProcessResult("未到推送时间" + DateUtils.dateToString(supportRepayDate, DateStyle.YYYY_MM_DD));
                }

                // 校验到期当日推，提前结清次日推送的逻辑
                String dueDateSettleMergePush = fundConfigFundRepayRule.getFundIncomePushRuleModule().getDueDateSettleMergePush();
                // 大于第一期并且是到期当日推，提前结清次日推送
                if (minStage > 1 && PushRuleEnum.DUE_PUSH_EARLY_SETTLE_NEXT_DAY_PUSH.name().equals(dueDateSettleMergePush)) {
                    // 取上一期的分期，拿对资的还款时间做判断
                    StagePlan prePlan = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), Collections.min(repayTransBo.getStageNoList()) - 1);
                    // 如果不为空，并且在当前时间之前，就暂停
                    if (prePlan.getFundRepaidTime() != null && DateUtils.compareDate(new Date(), prePlan.getFundRepaidTime()) <= 0) {
                        return createPausedProcessResult("需要等上一期结清后第二天推送");
                    }
                }
            }


            // 这边判断如果是还款日结清，后面全部走新还款环节，会自动打hold账标志
            SparklingStrategyOutBo sparklingStrategyOutBo = repayTransBo.getSparklingStrategyOutBo();
            if (sparklingStrategyOutBo != null
                    && CollectionUtils.isNotEmpty(sparklingStrategyOutBo.getRepayCheckItems())) {
                List<String> checkItems = sparklingStrategyOutBo.getRepayCheckItems().stream().map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem).collect(Collectors.toList());
                // 这边是方便测试使用的。
                if (!EnvUtil.isProd() && repayConfigs.getPreRepayCheckConfig().containsKey(repayTransBo.getBank())) {
                    checkItems.addAll(repayConfigs.getPreRepayCheckConfig().get(repayTransBo.getBank()));
                }
                if (checkDueSettle(repayTransBo, checkItems)) {
                    return createPausedProcessResult("上一期在还款日结清，余下分期需要等隔日推送");
                }

            }

            Map<String, Integer> resultMap = repayTransBo.getResultMap();
            if (Objects.isNull(resultMap)) {
                resultMap = new HashMap<>(2);
            }
            if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
                resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
            }


            // 1.还款单期，并且是提前还
            // 2.不属于结清
            // 3.属于提前还当期
            // 将支持提前结清的标志放到上下文中
            if (repayTransBo.getStageNoList().size() == 1 && commonRepayCheckService.isRepayAdvance(stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), Collections.min(repayTransBo.getStageNoList())))
                    && !resultMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.name())) {
                resultMap.put(RepayCheckEnum.REPAY_ADVANCE.name(), 1);
            }

            repayTransBo.setResultMap(resultMap);

            boolean needRepayTrial;
            if (repayCheckGrayFlag) {
                needRepayTrial = fundConfigRepayTrialCheckService.checkNeedRepayTrial(repayTransBo);
                fundStandardRepayAnalyse2Marker.analyse2Marker(repayTransBo);
            } else {
                needRepayTrial = checkNeedRepayTrailServiceFactory.checkNeedRepayTrail(repayTransBo);
            }
            // 债转后通知场景：仅是债转结清后通知资方，没有真实还款发生，不需要走还款试算
            // 回购场景下该标志也为true，但仍需要试算，需通过transLog是否存在债转流水来区分
            if (YesNoEnum.YES.name().equals(MapUtil.getStr(processContext.getFacts(), DecisionInputConstant.FACT_DEBT_REPAY))
                    && transLogService.selectRepayTransLogByBizSerial(repayTransBo.getBizSerial(), TransType.DEBT_REPAY.name()) != null) {
                needRepayTrial = false;
            }
            // 添加还款试算标识
            if (needRepayTrial) {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.YES);
            } else {
                processContext.addFact(DecisionInputConstant.FACT_NEED_REPAY_TRIAL, YesNoEnum.NO);
            }

            // 灵活还款，如果是逾期还款，就不推送资方信息流
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
                processContext.addFact(DecisionInputConstant.FACT_FUND_STANDARD_NO_SEND_REPAY_REQUEST_FLAG, RepaymentTypeEnum.OVERDUE_REPAY.equals(repayTransBo.getRepaymentType()) ? YesNoEnum.YES : YesNoEnum.NO);
            }

            // 信息流入账，减免推送
            List<String> derateSyncBankList = Optional.ofNullable(configs.getBankAssetidList())
                    .map(v -> v.get(NEED_DERATE_SYNC))
                    .orElse(null);
            if (CollectionUtils.isNotEmpty(derateSyncBankList) && derateSyncBankList.contains(repayTransBo.getBank())) {
                // 当前资方信息流入账，满足减免，需要减免推送
                processContext.addFact(DecisionInputConstant.FACT_NEED_DERATE_SYNC, YesNoEnum.YES);
            }

            // 入账成功后异步操作
            List<String> synAfterRepaySuccessBankList = Optional.ofNullable(configs.getBankAssetidList())
                    .map(v -> v.get(SYN_AFTER_REPAY_NOTIFY_SUCCESS))
                    .orElse(null);
            if (CollectionUtils.isNotEmpty(synAfterRepaySuccessBankList)
                    && synAfterRepaySuccessBankList.contains(repayTransBo.getBank())) {
                // 当前资方信息流入账成功后，执行异步操作
                processContext.addFact(DecisionInputConstant.FACT_SYN_AFTER_REPAY_NOTIFY_SUCCESS, YesNoEnum.YES);
            }
        } catch (Exception e) {
            log.warn("还款试算异常：{}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("还款试算异常");
        }

        return createSuccessProcessResult();
    }

    /**
     * 这边主要判断，在还款日结清的场景下，推送资方分两笔的时候，第二笔的推送时间是当天还是隔日
     *
     * @param repayTransBo
     * @param checkItems
     * @return
     */
    private boolean checkDueSettle(RepayTransBo repayTransBo, List<String> checkItems) {
        Date nowDay = new Date();
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        // 如果还款检查包含了还款日结清分两笔的情况
        if (checkItems.contains(RepayCheckEnum.DUE_SETTLE_SPLIT_REPAY.name())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
            Integer minStage = Collections.min(stageNoList);
            StagePlan minPlan = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), minStage);
            boolean isOrderSettle = StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus());
            // 如果订单结清，并且当前期等于还款，上下文其次数量为1，就直接推送
            if (isOrderSettle && DateUtils.compareDate(minPlan.getRepayDate(), minPlan.getHbRepaidTime()) == 0 && stageNoList.size() == 1) {
                return false;
            }

            // 否则判断余下的分期推送的时间，
            StagePlan lastPlan = stagePlanService.getStagePlanByStage(repayTransBo.getOrderNo(), minStage > 1 ? minStage - 1 : 1);
            if (isOrderSettle && checkItems.contains(RepayCheckEnum.DUE_SETTLE_PUSH_NEXT_DAY.name())
                    && DateUtils.compareDate(lastPlan.getHbRepaidTime(), lastPlan.getRepayDate()) == 0
                    && DateUtils.compareDate(nowDay, order.getSettleUpAt()) <= 0) {
                return true;
            }
        }
        return false;
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
