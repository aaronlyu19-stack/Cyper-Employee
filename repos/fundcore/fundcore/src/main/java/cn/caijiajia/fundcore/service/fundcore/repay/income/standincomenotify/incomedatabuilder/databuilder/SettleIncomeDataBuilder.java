package cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.incomedatabuilder.databuilder;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundconfig.common.workshop.constant.PushRuleEnum;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeDataBuilderType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeSceneType;
import cn.caijiajia.fundcore.enums.standincomenotify.StandIncomeStageSceneType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.helper.StandIncomeHelper;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * @desc ：结清场景构建
 * @auth ：majc
 * @date ：2023/10/10
 **/
@Slf4j
@Component
public class SettleIncomeDataBuilder implements IncomeDataBuilder {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StandIncomeHelper standIncomeHelper;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;

    /**
     * 支持场景：订单结清or 最后一期本息结清
     * 特殊规则场景：
     * a. 提前还当期后，又提前结清，是否需要合并推送
     * b. 还款日结清后，推送资方入账分一笔还是两笔
     *
     * @param context
     * @param stageIncomePlanBos
     * @return
     */
    @Override
    public List<Integer> hand(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {

        List<Integer> flagStageList = new ArrayList<>();
        // 提前还当期后，又提前结清，是否需要合并推送
        // 判断是否存在历史提前还款，并返回符合的相关分期集合
        List<StandIncomeNotifyContext.StageIncomePlanBo> advancePlans = checkIsSettleAdvance(context, stageIncomePlanBos);
        if (CollectionUtils.isNotEmpty(advancePlans)) {
            // 将需要合并历史提前还款分期计划，存储到上下文，后续处理
            context.getStageIncomeBos().addAll(advancePlans);
            stageIncomePlanBos.addAll(advancePlans);
        }
        // 还款日结清的逻辑放下面的原因是：如果提前还当期后又结清，还需要判断是否在还款日发生的结清。执行对应的逻辑
        List<Integer> dueDateStageList = checkDueSettleSplitRepay(context, stageIncomePlanBos);
        if (CollectionUtils.isNotEmpty(dueDateStageList)) {
            // 拆分的场景，重新过滤掉当前可用的分期集合
            stageIncomePlanBos = stageIncomePlanBos.stream().filter(v -> !dueDateStageList.contains(v.getStageNo())).collect(Collectors.toList());
            // 标识当前分期已处理
            flagStageList.addAll(dueDateStageList);
        }

        // 将现在可用的入账分期，构建到入账分期上下文中（包含提前还当期合并的分期）
        List<Integer> incomeStages = stageIncomePlanBos.stream().map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(incomeStages)) {
            context.getIncomeStageBatchList().add(Pair.of(incomeStages.stream().reduce(Integer::min).get(), incomeStages));
            flagStageList.addAll(incomeStages);
        }
        return flagStageList;
    }

    private List<Integer> checkDueSettleSplitRepay(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<String> checkItems = context.getCheckItems();
        Map<Integer, StagePlan> stage2PlanMap = context.getStage2PlanMap();
        int minStage = stageIncomePlanBos.stream().mapToInt(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).min().orElse(0);

        StagePlan minPlan = stage2PlanMap.get(minStage);
        List<Integer> filterIncomePlan = new ArrayList<>();
        // 判断还款日结清推送是否拆分
        boolean lasStagePayOff = context.getSceneType().contains(StandIncomeSceneType.LAST_STAGE_PAY_OFF);

        // 检测是否到期日还款
        Function<StagePlan, Boolean> checkDueDate = stagePlan -> standIncomeHelper.checkIfDueDate(stagePlan, context.getIncomeRule());
        boolean dueSettleSplitRepay;
        if (context.isFundConfigCheckFlag()) {
            // 不需要合并推送，就将到期日的分期拆分出来，后面的其次单独等前面一期推送成功后推送
            dueSettleSplitRepay = !PushRuleEnum.MERGE_PUSH.name().equals(context.getFundConfigFundRepayRule().getFundIncomePushRuleModule().getDueDateSettleMergePush());
        } else {
            dueSettleSplitRepay = checkItems.contains(RepayCheckEnum.DUE_SETTLE_SPLIT_REPAY.name());
        }
        if (dueSettleSplitRepay && lasStagePayOff && checkDueDate.apply(minPlan)) {
            // 将还款日的分期，存储可入账分期集上下文
            stageIncomePlanBos.stream().filter(v -> v.getStageNo().equals(minStage)).findFirst().ifPresent(v -> {
                context.getIncomeStageBatchList().add(Pair.of(v.getStageNo(), Arrays.asList(v.getStageNo())));
                filterIncomePlan.add(v.getStageNo());
            });
        }
        return filterIncomePlan;

    }

    /**
     * 特殊场景检测
     * a.  提前还当期后，又提前结清，是否需要合并推送
     *
     * @param context
     * @param stageIncomePlanBos
     * @return 返回符合提前还当期的 分期入账计划
     */
    private List<StandIncomeNotifyContext.StageIncomePlanBo> checkIsSettleAdvance(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        List<String> checkItems = context.getCheckItems();
        StageOrder order = context.getStageOrder();
        IncomeNotify incomeNotify = context.getIncomeNotify();
        // 查询所有lending的分期
        List<StagePlan> fundLendingPlan = stagePlanService.getPlansByOrderNoAndFundStatus(order.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());
        List<Integer> incomeStage = stageIncomePlanBos.stream().map(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo).collect(Collectors.toList());
        List<StagePlan> advancePlans = fundLendingPlan.stream()
                .filter(v -> !incomeStage.contains(v.getStageNo()))
                .filter(v -> {
                    boolean checkAdvanceByNow = standIncomeHelper.checkAdvanceByNow(v, context.getIncomeRule());
                    return checkAdvanceByNow && v.getHbRepaidTime() != null;
                })
                .collect(Collectors.toList());

        List<StandIncomeNotifyContext.StageIncomePlanBo> mergeIncomePlans = new ArrayList<>();
        boolean repayAdvanceMergePush;
        if (context.isFundConfigCheckFlag()) {
            repayAdvanceMergePush = PushRuleEnum.MERGE_PUSH.name().equals(context.getFundConfigFundRepayRule().getFundIncomePushRuleModule().getEarlySettleAfterRepayAdvanceMergePush());
        } else {
            repayAdvanceMergePush = checkItems.contains(RepayCheckEnum.REPAY_ADVANCE_SETTLE_ADVANCE_MERGE_REPAY.name());
        }
        if (repayAdvanceMergePush && CollectionUtils.isNotEmpty(advancePlans)) {

            List<Integer> advanceStages = Lists.transform(advancePlans, StagePlan::getStageNo);
            // 优先检查资方状态为lending的首期是否已经有推送资方的记录，
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoAndTransType(incomeNotify.getStageOrderNo(), Collections.min(advanceStages), TransType.INCOME.name());
            // 没有的话，就添加进去。线下的job已经判断订单表为结清就不会推送
            if (transLog == null) {
                // 将所有的待还的分期的入账记录查出来，重新填充plan
                List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(incomeNotify.getStageOrderNo(), advanceStages);
                Map<Integer, List<RepayDetailLog>> repayLogsMap = repayDetailLogWithBLOBs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

                for (Map.Entry<Integer, List<RepayDetailLog>> integerListEntry : repayLogsMap.entrySet()) {
                    Integer stageNo = integerListEntry.getKey();
                    List<RepayDetailLog> repayDetailLogs = integerListEntry.getValue();
                    IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
                    notifyPlan.setStatus(PAY_OFF.name());
                    notifyPlan.setLeftAmount(0);
                    notifyPlan.setStageNo(stageNo);
                    notifyPlan.setStageOrderNo(incomeNotify.getStageOrderNo());
                    fundStrandIncomeNotifyPusher.fillNotifyPlan(notifyPlan, repayDetailLogs);
                    advancePlans.stream().forEach(v -> context.getStage2PlanMap().put(v.getStageNo(), v));
                    mergeIncomePlans.add(StandIncomeNotifyContext.StageIncomePlanBo.builder()
                            .ableIncome(true)
                            .stageNo(notifyPlan.getStageNo())
                            .stageSceneType(StandIncomeStageSceneType.ADVANCE)
                            .notifyPlan(notifyPlan)
                            .build());

                }

            }
        }
        return mergeIncomePlans;
    }

    @Override
    public boolean support(StandIncomeNotifyContext context, List<StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBos) {
        return context.getSceneType().contains(StandIncomeSceneType.LAST_STAGE_PAY_OFF);
    }

    @Override
    public StandIncomeDataBuilderType scene() {
        return StandIncomeDataBuilderType.SETTLE;
    }
}
