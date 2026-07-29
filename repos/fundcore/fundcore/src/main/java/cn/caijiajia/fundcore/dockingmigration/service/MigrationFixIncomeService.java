package cn.caijiajia.fundcore.dockingmigration.service;


import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.dockingmigration.bo.MigrationFixIncomeContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyServiceFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MigrationFixIncomeService {
    private static final String INCOME_TRANS_TYPE = "INCOME";
    private static final String DEBT_REPAY = "DEBT_REPAY";
    private static final String FAILED_MESSAGE = "入账推送检查失败:截止推送";
    private static final String SUCCESS_RESULT = "SUCCESS";
    private static final String FAILED_RESULT = "FAILED";
    private static final String PAYMENT_CHANNEL = "PAYMENT";
    private static final int DEFAULT_VALUE = 0;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private IncomeNotifyServiceFactory incomeNotifyServiceFactory;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private TransLogService transLogService;


    public void fixIncome(MigrationFixIncomeContext context) {
        if (context.getAutoRePushFlag() && context.getSupportCompensationPushFlag() && StringUtils.isNotEmpty(context.getBank())) {
            List<TransLog> transLogs = getTransLogs(context.getBank());
            transLogs.forEach(log -> income(log.getStageOrderNo(), Collections.singletonList(String.valueOf(log.getBeginStage())), true));
            return;
        }

        if (CollectionUtils.isEmpty(context.getOrder2StageNoList())) {
            return;
        }
        context.getOrder2StageNoList().forEach((key, value) -> income(key, value, context.getSupportCompensationPushFlag()));

    }

    public void income(String orderNo, List<String> stageNoList, Boolean supportCompensationPushFlag) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        List<StagePlan> stagePlanList = null;
        if (!supportCompensationPushFlag) {
            stagePlanList = stagePlans.stream()
                    .filter(stagePlan -> {
                        boolean fundLending = StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus());
                        if (!CollectionUtils.isEmpty(stageNoList)) {
                            return fundLending && stageNoList.contains(stagePlan.getStageNo().toString());
                        }
                        boolean payOff = StagePlanStatus.PAY_OFF.name().equals(stagePlan.getHbStatus()) && StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus());
                        return payOff;
                    })
                    .collect(Collectors.toList());
        } else {
            stagePlanList = getFilteredPlans(orderNo, stageNoList);
        }
        if (CollectionUtils.isEmpty(stagePlanList)) {
            log.warn("数据无需处理:{}", JSONObject.toJSONString(stagePlanList));
            return;
        }
        Map<String, List<StagePlan>> stagePlanMap = stagePlanList.stream().collect(Collectors.groupingBy(stagePlan -> DateUtils.dateToString(Optional.ofNullable(stagePlan.getHbRepaidTime()).orElse(new Date()), DateStyle.YYYYMMDD)));
        List<String> collect = stagePlanList.stream().map(stagePlan -> DateUtils.dateToString(Optional.ofNullable(stagePlan.getHbRepaidTime()).orElse(new Date()), DateStyle.YYYYMMDD)).distinct().collect(Collectors.toList());
        collect.stream().sorted();
        for (String date : collect) {
            List<StagePlan> vPlan = stagePlanMap.get(date);
            Integer max = Collections.max(vPlan.stream().map(StagePlan::getStageNo).collect(Collectors.toList()));
            Date hbRepaidTimeDate = new Date();
            String hbRepaidTime = DateUtils.dateToString(hbRepaidTimeDate, DateStyle.YYYY_MM_DD_HH_MM_SS);
            IncomeNotify incomeNotify = new IncomeNotify();
            incomeNotify.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            incomeNotify.setBizSerial(UUID.randomUUID().toString());
            incomeNotify.setCardBank(UUID.randomUUID().toString());
            incomeNotify.setCardNo(stageOrder.getLendCardNo());
            incomeNotify.setDeductChannel(PAYMENT_CHANNEL);
            JSONObject ext = new JSONObject();
            ext.put("payFinishTime", hbRepaidTime);
            if (Objects.equals(max, stageOrder.getTotalStage())) {
                ext.put("settle", true);
            }
            ext.put("online", false);
            ext.put("multiShare", false);
            incomeNotify.setExt(ext.toJSONString());
            incomeNotify.setRepaymentDate(hbRepaidTimeDate);
            incomeNotify.setStageOrderNo(orderNo);
            incomeNotify.setUid(stageOrder.getUid());
            List<IncomeNotify.NotifyPlan> notifyPlans = Optional.ofNullable(incomeNotify.getNotifyPlans()).orElse(new ArrayList<>());
            vPlan.stream().forEach(v -> {
                IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
                notifyPlan.setStageNo(v.getStageNo());
                notifyPlan.setStageOrderNo(v.getStageOrderNo());
                notifyPlan.setPrinciple(v.getPrincipal());
                notifyPlan.setFee(v.getInterest());
                notifyPlan.setTotalAmount(v.getTotalAmount());
                notifyPlan.setLeftPrinciple(DEFAULT_VALUE);
                notifyPlan.setLeftAmount(DEFAULT_VALUE);
                notifyPlan.setStatus(StagePlanStatusEnum.PAY_OFF.name());
                notifyPlan.setLeftFee(DEFAULT_VALUE);
                notifyPlan.setInterest(DEFAULT_VALUE);
                notifyPlan.setWarrantyFee(DEFAULT_VALUE);
                notifyPlan.setLateFee(DEFAULT_VALUE);
                notifyPlan.setMerchantFee(DEFAULT_VALUE);
                notifyPlan.setPrepaymentFee(DEFAULT_VALUE);
                notifyPlan.setPrepaymentFeeFree(DEFAULT_VALUE);
                notifyPlan.setRealRepayAmount(v.getTotalAmount());
                notifyPlans.add(notifyPlan);

            });
            incomeNotify.setNotifyPlans(notifyPlans);

            incomeNotifyServiceFactory.incomeNotify(incomeNotify);

            repayDetailLogService.delInvalidLog(incomeNotify.getBizSerial());

        }


    }

    /**
     * 过滤分期集合里对应的分期计划
     *
     * @param orderNo
     * @param stageNos
     * @return
     */
    private List<StagePlan> getFilteredPlans(String orderNo, List<String> stageNos) {
        List<StagePlan> allPlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        if (CollectionUtils.isEmpty(allPlans)) {
            return Collections.emptyList();
        }
        return allPlans.stream()
                .filter(plan -> stageNos.contains(plan.getStageNo().toString()))
                .collect(Collectors.toList());
    }


    /**
     * 根据资方查询入账截止推送导致失败的income类型入账并且已经被代偿了的数据
     *
     * @param bank
     * @return
     */
    private List<TransLog> getTransLogs(String bank) {
        TransLogExample example = createTransLogExample(bank);
        List<TransLog> transLogs = transLogService.selectTransLogs(example);
        if (CollectionUtils.isEmpty(transLogs)) {
            return Collections.emptyList();
        }

        return transLogs.stream()
                .filter(log -> log.getBeginStage().equals(log.getEndStage()))
                .filter(log -> stagePlanService.getStagePlan(
                        log.getStageOrderNo(),
                        log.getBeginStage()).getIsMargin())
                .filter(log -> !hasDebtRepaySuccess(log.getBank(), log.getStageOrderNo(), log.getBeginStage()))
                .collect(Collectors.toList());
    }

    private TransLogExample createTransLogExample(String bank) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBankEqualTo(bank)
                .andMerchDateEqualTo(DateTime.now().minusDays(2).withTimeAtStartOfDay().toDate())
                .andTransTypeEqualTo(INCOME_TRANS_TYPE)
                .andResultEqualTo(FAILED_RESULT)
                .andMessageEqualTo(FAILED_MESSAGE);
        return example;
    }

    /**
     * 过滤已经推送过代偿后还款的数据
     *
     * @param bank
     * @return
     */
    private boolean hasDebtRepaySuccess(String bank, String stageOrder, Integer stageNo) {
        TransLogExample example = new TransLogExample();
        example.createCriteria()
                .andBankEqualTo(bank)
                .andStageOrderNoEqualTo(stageOrder)
                .andTransTypeEqualTo(DEBT_REPAY)
                .andResultEqualTo(SUCCESS_RESULT)
                .andBeginStageEqualTo(stageNo);
        List<TransLog> logs = transLogService.selectTransLogs(example);
        return !CollectionUtils.isEmpty(logs);
    }
}
