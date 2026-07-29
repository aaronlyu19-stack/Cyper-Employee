package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zjrcbank.ZjrcBankRepaySuccessMqService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 接口推送代偿、回购信息
 * <p>
 * Created by huangshimin on 2019-11-18.
 */
@Service
@Slf4j
public class MarginService {

    @Autowired
    private Configs configs;
    @Autowired
    private ZjrcBankRepaySuccessMqService zjrcBankRepaySuccessMqService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;

    @Autowired
    private ClearingRepayService clearingRepayService;

    @Autowired
    private FundConfigService fundConfigService;

    //紫金推送代偿分期
    public void doMargin(Date startDt) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<StagePlan> marginPlanList = getMarginPlanList(startDt, bank);
        for (StagePlan stagePlan : marginPlanList) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            RepaySuccessInfo successInfo = new RepaySuccessInfo();
            successInfo.setBank(BankEnum.valueOf(bank));
            successInfo.setOrderNo(stagePlan.getStageOrderNo());
            successInfo.setStageList(Lists.newArrayList(stagePlan.getStageNo()));
            successInfo.setUid(order.getUid());

            String bizSerial = stagePlan.getStagePlanNo() + "_repay";
            TransLog repayLog = new TransLog();
            repayLog.setTransSerial(UUID.randomUUID().toString());
            repayLog.setBizSerial(bizSerial);
            repayLog.setUid(order.getUid());
            repayLog.setStageOrderNo(stagePlan.getStageOrderNo());
            repayLog.setBeginStage(stagePlan.getStageNo());
            repayLog.setEndStage(stagePlan.getStageNo());
            repayLog.setTransType(TranType.REPAY.toString());
            repayLog.setSubTransType(bank + "_" + TranType.REPAY);
            repayLog.setResult(TransResultStatus.UNKNOWN.toString());
            repayLog.setBank(bank);
            repayLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            repayLog.setAssetId(order.getAssetId());
            TransLog transLog = transLogService.selectTransLogByBizSerial(bizSerial);
            if (transLog == null) {
                transLogService.insertSelective(repayLog);
                zjrcBankRepaySuccessMqService.createZjrcBankRepayBizFlowTask(successInfo, Lists.newArrayList(stagePlan), bizSerial, stagePlan.getTotalAmount(), true);
            }
        }
    }

    private List<StagePlan> getMarginPlanList(Date marginDate, String bank) {
        Integer gracePeriod = configs.getFundcoreRepayGracePeriod().get(bank);

        // 通过资金配置中心获取，代偿/回购天数配置
        String assetId = Optional.ofNullable(configs.getAssetIdByConfig()).map(map -> map.get(bank)).orElseGet(() -> fundConfigService.getRandomAssetId(bank));
        Integer incomePushDeadlineIntervalDays = null;
        try {
            incomePushDeadlineIntervalDays = fundConfigService.getIncomePushDeadlineIntervalDays(null, bank, assetId);
        } catch (Exception e) {
            log.warn("获取资金配置中心还款环节配置为空{}, {}", bank, assetId);
        }

        gracePeriod = Optional.ofNullable(incomePushDeadlineIntervalDays).map(x -> x + 1).orElse(gracePeriod);

        DateTime compensateEndDate = new DateTime(marginDate)
                .withTimeAtStartOfDay().minusDays(gracePeriod);

        List<StagePlan> marginPlanList = new ArrayList<>();
        //添加getMaxCompensateDay的意义在于，扩大查询天数
        for (int i = 0; i <= configs.getMaxCompensateDay(); i++) {
            StagePlanCondition condition = new StagePlanCondition();
            // 先获取用户未还款的分期
            condition.setFundStatus(StagePlanStatusEnum.LENDING.toString());
            condition.setHbStatus(StagePlanStatusEnum.LENDING.toString());
            condition.setRepayDate(compensateEndDate.minusDays(i).toDate());

            marginPlanList.addAll(stagePlanService.listByCondition(condition));
            condition = new StagePlanCondition();
            // 如果用户还款，再判断用户还款日 大于等于 【传入日期（默认是job触发日） -1 】
            condition.setFundStatus(StagePlanStatusEnum.LENDING.toString());
            condition.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            condition.setRepayDate(compensateEndDate.minusDays(i).toDate());
            condition.setHbRepaidTimeGreaterOrEqual(DateUtils.addDay(marginDate, -1));
            marginPlanList.addAll(stagePlanService.listByCondition(condition));
        }
        return marginPlanList;
    }


    public void doBuyBack(Date startDt, String bank) {
        List<StagePlan> buyBackPlan = getMarginPlanList(startDt, bank);
        Map<String, List<StagePlan>> collect = buyBackPlan.stream().filter(this::filterNeedRebuyPlan)
                .collect(Collectors.groupingBy(StagePlan::getStageOrderNo));
        log.info("检查到需要回购的数据,条数：{},明细：{}",collect.size(), JSON.toJSONString(collect));
        if (MapUtils.isNotEmpty(collect)) {
            collect.forEach((stageOrderNo, stagePlanList) -> newBuyBackBizFlow(stagePlanService.getPlansByOrderNoAndFundStatus(stageOrderNo, StagePlanStatusEnum.LENDING.toString())));
        }

    }

    private void newBuyBackBizFlow(List<StagePlan> buyBackPlans) {
        if (CollectionUtils.isNotEmpty(buyBackPlans)) {
            // 打上回购标
            updateRebuyStagePlan(buyBackPlans);


            StagePlan stagePlan = buyBackPlans.get(0);
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            String bizSerial = String.join("_", order.getStageOrderNo(), order.getFund(), TransType.BUY_BACK.name());
            List<Integer> integerList = Lists.transform(buyBackPlans, StagePlan::getStageNo);
            createBuyBackLog(bizSerial, order, integerList);

            fundStrandIncomeNotifyPushService.runProcess(IncomeNotify.builder()
                    .notifyPlans(buildNotifyPlan(buyBackPlans))
                    .stageOrderNo(order.getStageOrderNo())
                    .bank(order.getFund())
                    .repaymentDate(new Date())
                    .uid(order.getUid())
                    .bizSerial(bizSerial)
                    .ext(buildExtParam())
                    .build(), true);

        }

    }

    private void updateRebuyStagePlan(List<StagePlan> buyBackPlans) {
        List<Integer> integerList = Lists.transform(buyBackPlans, StagePlan::getStageNo);
        StagePlan buyBackPlan = new StagePlan();
        buyBackPlan.setIsMargin(true);
        buyBackPlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
        stagePlanService.updatePlanByOrderNoAndStageNoList(buyBackPlan, buyBackPlans.get(0).getStageOrderNo(), integerList);

        buyBackPlans.stream().forEach(stagePlan -> clearingRepayService.markPreActualLabel(stagePlan, ClearingRepayLabelEnum.BUYBACK));

    }

    private String buildExtParam() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("online", false);

        return jsonObject.toJSONString();
    }

    private List<IncomeNotify.NotifyPlan> buildNotifyPlan(List<StagePlan> buyBackPlans) {
        List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
        buyBackPlans.forEach(localPlan -> {
            notifyPlans.add(IncomeNotify.NotifyPlan.builder()
                    .principle(localPlan.getPrincipal())
                    .interest(localPlan.getInterest())
                    .stageNo(localPlan.getStageNo())
                    .stageOrderNo(localPlan.getStageOrderNo())
                    .status(StagePlanStatusEnum.PAY_OFF.name())
                    .realRepayAmount(localPlan.getTotalAmount())
                    .fee(BigDecimal.ZERO.intValue())
                    .warrantyFee(BigDecimal.ZERO.intValue())
                    .leftAmount(BigDecimal.ZERO.intValue())
                    .leftPrinciple(BigDecimal.ZERO.intValue())
                    .leftFee(BigDecimal.ZERO.intValue())
                    .prepaymentFee(BigDecimal.ZERO.intValue())
                    .build());
        });

        return notifyPlans;
    }


    public void createBuyBackLog(String serial, StageOrder order, List<Integer> integerList) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(serial);
        transLog.setUid(order.getUid());
        transLog.setStageOrderNo(order.getStageOrderNo());
        transLog.setBeginStage(Collections.min(integerList));
        transLog.setEndStage(Collections.max(integerList));
        transLog.setTransType(TransType.BUY_BACK.name());
        transLog.setSubTransType(order.getFund() + "_" + TransType.BUY_BACK.name());
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(order.getFund());
        transLog.setAssetId(order.getAssetId());
        transLogService.insertSelective(transLog);
    }

    public Boolean filterNeedRebuyPlan(StagePlan stagePlan) {
        return StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus()) && StringUtils.isBlank(stagePlan.getFundPreStatus())
                && !transLogService.existSyncRepayPlan(stagePlan.getStageOrderNo(), TransType.INCOME.name())
                && !transLogService.existSyncRepayPlan(stagePlan.getStageOrderNo(), TransType.REPAY.name())
                && !transLogService.existSyncRepayPlan(stagePlan.getStageOrderNo(), TransType.BUY_BACK.name());
    }

}
