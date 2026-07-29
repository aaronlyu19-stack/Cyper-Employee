package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.bank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyCommonMethodsService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.sorter.scenesorter.CommIncomePlanSceneChecker;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;
import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;

/**
 * @desc ：资方结清后， 任然需要入账的资方
 * @auth ：majc
 * @date ：2023/10/30
 **/
@Slf4j
@Component
public class LanHaiIncomePlanSceneChecker extends CommIncomePlanSceneChecker {


    @Autowired
    private TransLogService transLogService;
    @Autowired
    IncomeNotifyCommonMethodsService commonMethodsService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public Pair<Boolean,Boolean> checkAbleIncomeByOrder(StandIncomeNotifyContext context) {
        if (!context.getSceneType().contains(StandIncomeSceneType.LAST_STAGE_PAY_OFF)) {
            if (CollectionUtils.isNotEmpty(context.getStageIncomeBos())) {
                // 还款日前一天 且过了黑暗期 做提前还当期 打repay_advance 标
                context.getStageIncomeBos().sort(Comparator.comparing(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo));
                oneDayBeforeRepayDaySettleAdvance(context.getStageIncomeBos().get(0), context);
            }
            recordTransLog(context.getIncomeNotify(), context.getStageOrder());
            return Pair.of(false, false);
        }
        boolean match = context.getStageIncomeBos().stream().anyMatch(v -> StandIncomeStageSceneType.ADVANCE.equals(v.getStageSceneType()));
        if (!match) {
            if (CollectionUtils.isNotEmpty(context.getStageIncomeBos())) {
                // 还款日前一天 且过了黑暗期 做提前还当期 打repay_advance 标
                context.getStageIncomeBos().sort(Comparator.comparing(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo));
                oneDayBeforeRepayDaySettleAdvance(context.getStageIncomeBos().get(0), context);
            }
            recordTransLog(context.getIncomeNotify(), context.getStageOrder());
            return Pair.of(false,false);
        }
        return Pair.of(true, false);
    }

    @Override
    public Pair<Boolean,Boolean> checkAbleIncomeByPlan(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo, StandIncomeNotifyContext context) {
        // 判断是否是还款日前一日提前结清 并且晚于黑暗期
        boolean beforeRepayDaySettleAdvance = oneDayBeforeRepayDaySettleAdvance(stageIncomePlanBo, context);
        if (beforeRepayDaySettleAdvance || isOverDue(stageIncomePlanBo)) {
            recordSingleTransLog(context.getIncomeNotify(), stageIncomePlanBo, context.getStageOrder());
            return Pair.of(false, isDebit(stageIncomePlanBo));
        }
        if (!StandIncomeStageSceneType.ADVANCE.equals(stageIncomePlanBo.getStageSceneType())) {
            if (super.checkAbleIncomeByPlan(stageIncomePlanBo, context).getLeft()) {
                recordSingleTransLog(context.getIncomeNotify(), stageIncomePlanBo, context.getStageOrder());
            }
            return Pair.of(false, isDebit(stageIncomePlanBo));
        }
        return Pair.of(true,false);
    }

    private boolean isOverDue(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo) {
        IncomeNotify.NotifyPlan notifyPlan = stageIncomePlanBo.getNotifyPlan();
        String stageOrderNo = notifyPlan.getStageOrderNo();
        StagePlan plan = stagePlanService.getStagePlan(stageOrderNo, notifyPlan.getStageNo());
        return stagePlanService.isOverdue(plan);
    }

    /**
     * 是否是还款日前一日提前结清 并且晚于黑暗期
     *
     * @param stageIncomePlanBo stageIncomePlanBo
     * @return boolean
     */
    private boolean oneDayBeforeRepayDaySettleAdvance(StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo, StandIncomeNotifyContext context) {
        try {
            IncomeNotify.NotifyPlan notifyPlan = stageIncomePlanBo.getNotifyPlan();
            String stageOrderNo = notifyPlan.getStageOrderNo();
            StagePlan plan = stagePlanService.getStagePlan(stageOrderNo, notifyPlan.getStageNo());
            StandIncomeNotifyContext.IncomeRule incomeRule = context.getIncomeRule();
            LocalDate localDate = LocalDateUtils.dateToLocalDate(plan.getRepayDate());
            boolean isOneDayBeforeRepayDay = localDate.isEqual(LocalDateUtils.dateToLocalDate(new DateTime().plusDays(1).toDate()));
            if (incomeRule.isIfDarkness() && isOneDayBeforeRepayDay) {
                plan.setHbPreStatus(RepayCheckEnum.REPAY_ADVANCE.name());
                stagePlanService.updateStagePlanSelective(plan);
            }
            return incomeRule.isIfDarkness() && isOneDayBeforeRepayDay;
        } catch (Exception e) {
            log.warn("oneDayBeforeRepayDaySettleAdvance error,{}", JSON.toJSONString(stageIncomePlanBo), e);
        }
        return false;
    }

    public void recordSingleTransLog(IncomeNotify incomeNotify, StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo,StageOrder order) {
        TransLog transLog = new TransLog();
        transLog.setCardNo(Objects.isNull(incomeNotify.getCardNo()) ? order.getLendCardNo() : incomeNotify.getCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(stageIncomePlanBo.getStageNo());
        transLog.setEndStage(stageIncomePlanBo.getStageNo());
        transLog.setResult(TransResultStatus.SUCCESS.name());
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(incomeNotify.getNotifyPlans().stream().filter(v -> v.getStageNo().equals(stageIncomePlanBo.getStageNo())).mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum());
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setRespInfo(JSON.toJSONString(incomeNotify));
        transLog.setAssetId(order.getAssetId());
        transLog.setSubTransType(commonMethodsService.isOnlineByChannel(incomeNotify) ? ONLINE.name() : OFFLINE.name());
        transLog.setCreatedAt(incomeNotify.getRepaymentDate() != null ? incomeNotify.getRepaymentDate() : new Date());
        transLogService.insertSelective(transLog);

    }

    public void recordTransLog(IncomeNotify incomeNotify, StageOrder order) {
        TransLog transLog = new TransLog();
        transLog.setCardNo(Objects.isNull(incomeNotify.getCardNo()) ? order.getLendCardNo() : incomeNotify.getCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(incomeNotify.getNotifyPlans().get(0).getStageNo());
        transLog.setEndStage(incomeNotify.getNotifyPlans().get(incomeNotify.getNotifyPlans().size() - 1).getStageNo());
        transLog.setResult(TransResultStatus.SUCCESS.name());
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum());
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setRespInfo(JSON.toJSONString(incomeNotify));
        transLog.setAssetId(order.getAssetId());
        transLog.setSubTransType(commonMethodsService.isOnlineByChannel(incomeNotify) ? ONLINE.name() : OFFLINE.name());
        transLog.setCreatedAt(incomeNotify.getRepaymentDate() != null ? incomeNotify.getRepaymentDate() : new Date());
        transLogService.insertSelective(transLog);

    }

    @Override
    public boolean support(StandIncomeNotifyContext context) {
        List<String> banks = new ArrayList<>();
        banks.add(BankEnum.LANHAIBANK.name());
        return banks.contains(context.getBank());
    }
}
