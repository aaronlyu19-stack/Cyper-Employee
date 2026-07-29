package cn.caijiajia.fundcore.service.fundcore.incomeDetail;

import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.SubTransType;
import cn.caijiajia.fundcore.service.bizflow.BizFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author huchen
 */
@Slf4j
@Service
@SupportBank(BankEnum.AIBANKDCP)
public class AIBANKDCPIncomeDetailService implements IncomeDetailService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private BizFlowService bizFlowService;

    private static final String SUFFIX = "-sync_repay_plan";

    @Override
    public List<IncomeNotifyDetailResp> getIncomeNotifyDetailResp(String bank, String bizSerial) {
        List<IncomeNotifyDetailResp> result = new ArrayList<>();
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria().andIncomeSerialEqualTo(bizSerial);
        List<RepayDetailLogWithBLOBs> repayDetailLogList = repayDetailLogService.getRepayDetailLogListByExample(repayDetailLogExample);
        List<TransLog> transLogs = transLogService.selectTranslogByParentSerial(bizSerial, bank);
        // 异常场景
        if (repayDetailLogList == null && transLogs == null) {
            log.info("Translog和DetailLog为空");
            result.add(IncomeNotifyDetailResp.builder().incomeStatus(IncomeNotifyDetailResp.IncomeStatus.UNKNOWN).build());
            return result;
        }
        Map<String, List<Integer>> orderNoAndStageNos = getOrderNoAndStageNos(repayDetailLogList, transLogs);
        orderNoAndStageNos.forEach((key, value) -> {
            IncomeNotifyDetailResp incomeNotifyDetailResp = buildIncomeDetailResp(key, value, bank, bizSerial);
            result.add(incomeNotifyDetailResp);
        });
        return result;
    }

    private IncomeNotifyDetailResp buildIncomeDetailResp(String orderNo, List<Integer> stageNos, String bank, String bizSerial) {
        IncomeNotifyDetailResp incomeNotifyDetailResp = IncomeNotifyDetailResp.builder()
                .orderNo(orderNo)
                .bank(bank)
                .build();
        incomeNotifyDetailResp.setBalanceItemList(buildBalanceItemList(orderNo, stageNos, incomeNotifyDetailResp, bizSerial));
        return incomeNotifyDetailResp;
    }

    /**
     * 获取本次入账明细的订单号和期数
     *
     * @param repayDetailLogList
     * @param transLogs
     * @return
     */
    private Map<String, List<Integer>> getOrderNoAndStageNos(List<RepayDetailLogWithBLOBs> repayDetailLogList, List<TransLog> transLogs) {
        Map<String, List<Integer>> orderNoAndStageNos = new HashMap<>();

        // 走资方扣款 (单条数据 结清或者单期还款)
        if (repayDetailLogList == null) {
            transLogs.forEach(transLog -> {
                List<Integer> stageNos = new ArrayList<>();
                for (int i = transLog.getBeginStage(); i <= transLog.getEndStage(); i++) {
                    stageNos.add(i);
                }
                orderNoAndStageNos.put(transLog.getStageOrderNo(), stageNos);
            });
        } else {
            Map<String, List<RepayDetailLogWithBLOBs>> stringListMap = repayDetailLogList.stream().collect(Collectors.groupingBy(RepayDetailLogWithBLOBs::getStageOrderNo));
            stringListMap.forEach((key, value) -> {
                for (RepayDetailLogWithBLOBs repayDetailLog : value) {
                    if (orderNoAndStageNos.containsKey(key) && (!orderNoAndStageNos.get(key).contains(repayDetailLog.getStageNo()))) {
                        List<Integer> list = orderNoAndStageNos.get(key);
                        list.add(repayDetailLog.getStageNo());
                        orderNoAndStageNos.put(key, list);
                    } else {
                        List<Integer> stageNos = new ArrayList<>();
                        stageNos.add(repayDetailLog.getStageNo());
                        orderNoAndStageNos.put(key, stageNos);
                    }
                }
            });
        }
        return orderNoAndStageNos;
    }

    private List<IncomeNotifyDetailResp.BalanceItemPlan> buildBalanceItemList(String orderNo, List<Integer> stageNos, IncomeNotifyDetailResp incomeNotifyDetailResp, String bizSerial) {
        List<IncomeNotifyDetailResp.BalanceItemPlan> balanceItemPlanList = new ArrayList<>();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        Integer totalStage = order.getTotalStage();
        Integer minStageNo = stageNos.stream().min(Comparator.comparing(Integer::new)).get();
        Integer maxStageNo = stageNos.stream().max(Comparator.comparing(Integer::new)).get();
        boolean isSettle = Objects.equals(totalStage, maxStageNo);
        TransLog transLog = transLogService.getByStageNoAndType(orderNo, minStageNo, Arrays.asList(TransType.REPAY.name(), TransType.INCOME.name(), TransType.REFUND.name()));
        List<BfFlowInfo> bfFlowInfos = bizFlowService.queryByBizSerial(bizSerial + SUFFIX);
        // 判断是否 打了回购标 和 hold账标
        List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(orderNo, stageNos);
        for (RepayDetailLogWithBLOBs repayDetailLog : repayDetailLogs) {
            String rsvTxt1 = repayDetailLog.getRsvTxt1();
            // 打了特殊标记的直接返回
            if (StringUtils.isNotEmpty(rsvTxt1)) {
                incomeNotifyDetailResp.setIncomeStatus((IncomeNotifyDetailResp.IncomeStatus.valueOf(rsvTxt1)));
                return null;
            }
        }
        // 未到终态的返回UNKNOWN
        if (transLog == null) {
            incomeNotifyDetailResp.setIncomeStatus((IncomeNotifyDetailResp.IncomeStatus.UNKNOWN));
            return null;
        }
        // 退货场景
        if (checkIsIGNORE(transLog)) {
            incomeNotifyDetailResp.setIncomeStatus((IncomeNotifyDetailResp.IncomeStatus.IGNORE));
            return null;
        }
        // 同步还款计划业务流 未结束返回UNKNOWN
        if (CollectionUtils.isNotEmpty(bfFlowInfos) && !"SUCCESS".equals(bfFlowInfos.get(0).getExecStatus())) {
            log.warn("正在同步资方最新还款计划，请稍等重试！");
            incomeNotifyDetailResp.setIncomeStatus((IncomeNotifyDetailResp.IncomeStatus.UNKNOWN));
            return null;
        }
        // 查询资方最新还款计划 => 流程结束查不到还款计划 则认为无需同步资方还款计划 核心自己入账
        List<RepayPlanStoreResult.RepayPlan> planList = getRepayPlan(transLog);
        if (CollectionUtils.isEmpty(planList)) {
            log.warn("无需同步最新还款计划，核心自己入账！");
            incomeNotifyDetailResp.setIncomeStatus((IncomeNotifyDetailResp.IncomeStatus.HOLD));
            return null;
        }
        for (RepayPlanStoreResult.RepayPlan plan : planList) {
            // 结清的
            if (plan.getStageNo() >= minStageNo) {
                balanceItemPlanList.add(IncomeNotifyDetailResp.BalanceItemPlan.builder().stage(plan.getStageNo())
                        .balanceItems(buildBalanceItems(plan)) // 应还
                        .currentItems(buildCurrentItems(plan, isSettle, minStageNo)) // 实还
                        .build());
            }
            incomeNotifyDetailResp.setIncomeStatus(IncomeNotifyDetailResp.IncomeStatus.NORMAL);

        }
        return balanceItemPlanList;
    }

    private List<IncomeNotifyDetailResp.BalanceItem> buildBalanceItems(RepayPlanStoreResult.RepayPlan plan) {
        return plan.getComponents().stream().map(v -> new IncomeNotifyDetailResp.BalanceItem(v.getType(), v.getAmount())).collect(Collectors.toList());
    }

    private List<IncomeNotifyDetailResp.BalanceItem> buildCurrentItems(RepayPlanStoreResult.RepayPlan plan, boolean isSettle, Integer minStage) {
        if (isSettle || plan.getStageNo().equals(minStage)) {
            return plan.getRealComponents().stream().map(v -> new IncomeNotifyDetailResp.BalanceItem(v.getType(), v.getAmount())).collect(Collectors.toList());
        }
        IncomeNotifyDetailResp.BalanceItem principalItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0);
        //利息
        IncomeNotifyDetailResp.BalanceItem feeItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.FEE.toString(), 0);
        //罚息
        IncomeNotifyDetailResp.BalanceItem interestItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0);
        //复利
        IncomeNotifyDetailResp.BalanceItem compoundItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
        //保费
        IncomeNotifyDetailResp.BalanceItem warrantyItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0);
        //提前结清手续费
        IncomeNotifyDetailResp.BalanceItem earlySettleFeeItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), 0);
        //滞纳金
        IncomeNotifyDetailResp.BalanceItem lateFeeItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0);
        //总额2
        IncomeNotifyDetailResp.BalanceItem amountItem = new IncomeNotifyDetailResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0);
        return Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, amountItem, lateFeeItem, earlySettleFeeItem);
    }

    private List<RepayPlanStoreResult.RepayPlan> getRepayPlan(TransLog transLog) {
        NotifyResultBo notifyResultBo = JSON.parseObject(transLog.getRespInfo(), NotifyResultBo.class);
        if (notifyResultBo == null) {
            return Collections.emptyList();
        }
        return notifyResultBo.getRepayPlanList();
    }

    private boolean checkIsIGNORE(TransLog transLog) {
        NotifyResultBo notifyResultBo = JSON.parseObject(transLog.getRespInfo(), NotifyResultBo.class);
        if (TransType.REFUND.name().equals(transLog.getTransType()) || SubTransType.REFUND.name().equals(transLog.getSubTransType())) {
            return true;
        }
        if (Objects.equals(IncomeNotifyDetailResp.IncomeStatus.IGNORE.name(), notifyResultBo.getType())) {
            return true;
        }
        return false;
    }

}

