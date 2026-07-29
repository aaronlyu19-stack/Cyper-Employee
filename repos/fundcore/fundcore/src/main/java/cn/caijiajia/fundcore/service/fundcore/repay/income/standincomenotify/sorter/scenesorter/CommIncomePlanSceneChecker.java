package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.StandIncomeConstants.FUNDER_ATTRIBUTE_TRUST;

/**
 * @desc ：入账场景： 资方已结清
 * @auth ：majc
 * @date ：2023/9/22
 **/
@Slf4j
@Component
public class CommIncomePlanSceneChecker implements IncomePlanSceneChecker {

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;
    @Autowired
    protected CommonConfigs commonConfigs;
    @Autowired
    protected StandIncomeHelper standIncomeHelper;
    @Autowired
    protected RepayPlanService repayPlanService;


    @Override
    public Pair<Boolean,Boolean> checkAbleIncomeByOrder(StandIncomeNotifyContext context) {
        // 校验已推送无需推送的资方
        if (checkNoNeedPushFund(context)) {
            return Pair.of(false,false);
        }
        IncomeNotify incomeNotify = context.getIncomeNotify();
        List<StagePlan> stagePlans = context.getStage2PlanMap().values().stream().collect(Collectors.toList());
        List<String> checkItems = context.getCheckItems();
        // ============== 个性化hold账，不推送 ====================
        if (personalizedServiceFactory.isPersonalizedHold(incomeNotify, stagePlans, checkItems)) {
            log.info("还款入账，个性化hold账:{}", JSON.toJSONString(incomeNotify));
            return Pair.of(false,false);
        }
        if (Boolean.TRUE.equals(personalizedServiceFactory.noNeedIncome(incomeNotify, context.getStageOrder()))) {
            return Pair.of(false,false);
        }
        boolean checkBuyback = checkBuyback(context);
        return Pair.of(!checkBuyback, true);
    }

    private boolean checkBuyback(StandIncomeNotifyContext context) {
        StageOrder order = context.getStageOrder();
        RepayRule repayRule = context.getRepayRule();
        boolean ifBuyback = context.isFundConfigCheckFlag() ? standIncomeHelper.ifBuybackV2(order, context.getFundConfigFundRepayRule()) : standIncomeHelper.ifBuyback(order, repayRule);
        if (ifBuyback) {
            List<RepayPlanItemBo> repayPlanList = repayPlanService.listRepayPlan(order.getStageOrderNo(), order.getFund());
            // 回购的资方，且已经存在过回购标记，则不在进行入账
            if (repayPlanList.stream().anyMatch(s -> ClearingRepayLabelEnum.BUYBACK.getCode().equals(s.getActualLabel()))) {
                return true;
            }
            // 获取资方状态未结清，且符合回购日期的分期集合
            List<RepayPlanItemBo> lendingPlans = repayPlanList.stream()
                    .filter(v -> !v.getFundStatus().equals(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
                            && standIncomeHelper.checkBuyback(v, context.getIncomeRule().getIncomePushDeadlineIntervalDays(), context.getIncomeRule().getIncomePushDeadlineTime()))
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(lendingPlans)) {
                return false;
            }
            // 获取符合回购分期的最小期数，判断translog中是否存在入账，存在则继续入账
            int minStage = lendingPlans.stream().mapToInt(RepayPlanItemBo::getStageNo).min().orElse(0);
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoAndTransType(order.getStageOrderNo(), minStage, TransType.INCOME.name());
            return transLog == null || TransResultStatus.FAILED.name().equals(transLog.getResult());
        }
        return false;
    }

    private boolean checkNoNeedPushFund(StandIncomeNotifyContext context) {

        IncomeNotify incomeNotify = context.getIncomeNotify();
        StageOrder order = context.getStageOrder();
        // 校验不要推送信息流的直接返回
        TransLog transLog = transLogService.findTransLogByBizSerial(incomeNotify.getBizSerial());

        // 是否在灰度内，判断信托类，停止推送时间
        if (context.isFundConfigCheckFlag() && FUNDER_ATTRIBUTE_TRUST.equals(context.getFunderAttribute())
                && standIncomeHelper.checkTrustPushIncomeDeadline(order.getFund(), order.getAssetId(), context.getFundConfigFundRepayRule())) {
             return true;
        }

        // 南京银行或富民银行逾期还款需要推送资方
        if ((BankEnum.NJBANK.name().equals(order.getFund()) || BankEnum.FMBANK.name().equals(order.getFund())) && AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(order.getAssetId())
                && Objects.nonNull(transLog.getTransSerial())
                && RepaymentTypeEnum.OVERDUE_REPAY.name().equals(transLog.getSubTransType())) {
            log.warn("灵活还款逾期还款，存在translog，也需要推信息流：{}", JSONObject.toJSONString(incomeNotify));
            return false;
        }

        if (commonConfigs.getFundRepayNotChangeFundStatus().contains(order.getFund())) {
            return false;
        }

        if (transLog != null && Objects.nonNull(transLog.getTransSerial())) {
            log.warn("该入账已存在，不推信息流：{}", JSONObject.toJSONString(incomeNotify));
            return true;
        }
        return false;
    }


    @Override
    public Pair<Boolean, Boolean> checkAbleIncomeByPlan(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo, StandIncomeNotifyContext context) {
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        StagePlan stagePlan = stage2PlanMap.get(stageIncomePlanBo.getStageNo());
        Pair<Boolean, Boolean> fundPayOff2DebtRepay = standIncomeHelper.checkFundPayOff2DebtRepay(stagePlan, context.getIncomeRule());
        Boolean fundNotPayOff = !fundPayOff2DebtRepay.getLeft();
        AtomicBoolean debtRepay = new AtomicBoolean(fundPayOff2DebtRepay.getRight());
        if (fundNotPayOff) {
            try {
                StageOrder order = context.getStageOrder();
                List<TransLog> transLogs = transLogService.listByOrderNoAndTransType(order.getStageOrderNo(), TransType.INCOME.name());
                if (CollectionUtils.isNotEmpty(transLogs)) {
                    fundNotPayOff = transLogs.stream().noneMatch(v -> {
                        if (TransResultStatus.UNKNOWN.name().equals(v.getResult())) {
                            Integer stageNo = stageIncomePlanBo.getStageNo();
                            boolean existStage = v.getBeginStage() <= stageNo & stageNo <= v.getEndStage();
                            debtRepay.set(existStage ? false : debtRepay.get());
                            return existStage;
                        }
                        return false;
                    });
                }
            } catch (Exception e) {
                log.warn("StandIncomeNotifyHandler,校验transLog分期异常,{}", JSONObject.toJSONString(stageIncomePlanBo));
            }
        }

        return Pair.of(fundNotPayOff, debtRepay.get());
    }

    public boolean isDebit(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo) {
        return stageIncomePlanBo.getStageSceneType() == null;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        return false;
    }
}
