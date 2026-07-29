package cn.caijiajia.fundcore.service.individuation.repay.dxalbank;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.infrustracture.mq.info.RepayResultMsgBo;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.mapper.datahub.DefaultDatahubMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.FundStrandIncomeNotifyPushService;
import cn.caijiajia.fundcore.service.fundcore.repay.result.IRepayResultService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

/**
 * Created by huangshimin on 2022-02-18.
 */
@Slf4j
@Service
public class DxalBankRepaySuccessProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DefaultDatahubMapper defaultDatahubMapper;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;
    @Autowired
    private Configs configs;
    @Autowired
    private ClearingRepayReconAgentAdapter clearingRepayReconAgentAdapter;

    @Autowired
    private BankDockingProducer bankDockingProducer;

    // 减免金额
    public static final String DERATE_AMOUNT = "derateAmount";
    // 结清
    private static final String REPAY_SETTLE = "REPAY_SETTLE";
    // 正常单期还款
    private static final String REPAY_SINGLE_NORMAL = "REPAY_SINGLE_NORMAL";
    // 逾期单期还款
    private static final String REPAY_SINGLE_OVERDUE = "REPAY_SINGLE_OVERDUE";
    // 逾期多期还款
    private static final String REPAY_MULTI_OVERDUE = "REPAY_MULTI_OVERDUE";
    // 结清包含逾期
    private static final String SETTLE_MIX_OVER_DUE = "SETTLE_MIX_OVER_DUE";
    // 还款类型
    private static final String REPAY_TYPE = "repayType";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo context) {
        RepayReq repayReq = context.getRepayReq();
        List<Integer> stageNoList = context.getStageNoList();
        TransLog transLog = transLogService.selectTransLogByBizSerial(context.getBizSerial());

        JSONObject dataJson = context.getDataJson();

        String repayType = dataJson.getString(REPAY_TYPE);

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());

        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(repayReq.getOrderNo(), stageNoList);
        int repayAmount = repayDetailLogWithBLOBs.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum();


        IncomeNotify incomeNotify;
        if (StringUtils.isNotBlank(transLog.getRespInfo())) {
            incomeNotify = JSONObject.parseObject(transLog.getRespInfo(), IncomeNotify.class);
        } else {
            incomeNotify = IncomeNotify.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .ext("")
                    .build();
        }

        // 只有线上的分账或者线上线下的结清走这里更新还款计划，其他走else
        if (TransType.INCOME.name().equals(transLog.getTransType()) || REPAY_SETTLE.equals(repayType)) {
            List<StagePlan> settlePlans = stagePlanService.getStagePlans(repayReq.getOrderNo(), stageNoList);
            settlePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));
            updatePlan(settlePlans, context, repayType, transLog, order, repayDetailLogWithBLOBs);

        }

        updateTransLogResultToSuc(context, transLog);

        IncomeNotify.NotifyPlan notifyPlan = JSONObject.parseObject(repayDetailLogWithBLOBs.get(0).getRsvTxt1(), IncomeNotify.NotifyPlan.class);
        if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
            incomeNotify.setNotifyPlans(Lists.newArrayList(notifyPlan));
        }

        int actualPrincipal = repayDetailLogWithBLOBs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
        int actualInterest = repayDetailLogWithBLOBs.stream().mapToInt(RepayDetailLog::getInterest).sum();
        int actualWarrantyFee = repayDetailLogWithBLOBs.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum();


        // 根据本金、利息和保费，计算是否需要推送减免金额
        int derateAmount = IntegerMathUtil.add(notifyPlan.getSchdPrinciple(), notifyPlan.getSchdFee(), notifyPlan.getSchdWarrantyFee())
                - IntegerMathUtil.add(actualPrincipal, actualInterest, actualWarrantyFee);
        // 如果是多期还款，就需要变更translog的开始和结束期次
        if (Lists.newArrayList(REPAY_MULTI_OVERDUE, SETTLE_MIX_OVER_DUE).contains(repayType)) {
            updateTransLog(transLog, notifyPlan, repayAmount);
        }

        // 如果应还 - 实还 > 0。就代表有减免，需要再推送一次减免的金额
        if (derateAmount > 0 && !REPAY_SETTLE.equals(repayType) && !TransType.DERATE_REPAY.name().equals(transLog.getTransType())) {
            runDerateProcess(repayReq, derateAmount, transLog, incomeNotify, context.getIsMargin());
        } else {
            if (Lists.newArrayList(REPAY_MULTI_OVERDUE, SETTLE_MIX_OVER_DUE).contains(repayType)) {
                incomeNotify.getNotifyPlans().removeIf(plan -> transLog.getBeginStage().equals(plan.getStageNo()));
                incomeNotify.setBizSerial(String.join("_", incomeNotify.getBizSerial(), "0"));
                fundStrandIncomeNotifyPushService.pushIncomeNotify(incomeNotify, context.getIsMargin());
            }
        }

        // 发送还款结果消息
        sendRepayResultMqMsg(context.getBizSerial(), context);
        return createSuccessProcessResult();
    }

    private void updateTransLogResultToSuc(RepayTransBo context, TransLog transLog) {
        RepayResult result = context.getRepayResult();

        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setResult(result.getStatus().name());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> updateLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            updateLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        updateLog.setMerchDate(merchDate);
        transLogService.updateByPrimaryKeySelective(updateLog);
    }

    private void updatePlan(List<StagePlan> settlePlans, RepayTransBo context, String repayType,
                            TransLog transLog, StageOrder order, List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs) {
        Date settleTime = new Date();
        // 下一个工作日的时间
        Date nextWorkDay = nextWorkDay(settleTime);
        // 获取到首期的分期
        StagePlan firstPlan = settlePlans.get(0);

        int realInterest = repayDetailLogWithBLOBs.stream().mapToInt(RepayDetailLogWithBLOBs::getInterest).sum();
        if (REPAY_SETTLE.equals(repayType)) {

            // 如果提前结清发起日< 最近到期日<（提前结清发起日+1工作日），则到期日结清日落到期日期（代偿），其余期次提前结清日期落（提前结清发起日+1工作日）
            // 如果最近到期日=（提前结清发起日+1工作日），则到期日结清日落到期日期（代偿），其余期次提前结清日期落（（提前结清发起日+1工作日）+1个工作日）
            if ((DateUtils.compareDate(settleTime, firstPlan.getRepayDate()) < 0 && DateUtils.compareDate(nextWorkDay, firstPlan.getRepayDate()) > 0)
                    || DateUtils.compareDate(nextWorkDay, firstPlan.getRepayDate()) == 0) {
                updateSingleStagePlan(firstPlan, true);
                settlePlans.removeIf(plan -> firstPlan.getStageNo().equals(plan.getStageNo()));
                realInterest -= firstPlan.getInterest();
            }
            settleTime = DateUtils.compareDate(nextWorkDay, firstPlan.getRepayDate()) == 0 ? nextWorkDay(nextWorkDay) : nextWorkDay;
            // 如果最近到期日> （提前结清发起日+1工作日）,则所有提前结清分期落（提前结清发起日+1工作日）
            // 如果还款类型为线下，全部记代偿
            updateSettlePlan(settlePlans, realInterest, settleTime, RepayTypeEnum.OFFLINE.name().equals(transLog.getSubTransType()));

        } else {
            updateSingleStagePlan(firstPlan, RepayTypeEnum.OFFLINE.name().equals(transLog.getSubTransType()));
            settleTime = firstPlan.getRepayDate();
        }

        // 上面已经逆序排序后的
        if (transLog.getEndStage().equals(firstPlan.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setFundStatus(PAY_OFF.name());
            updateOrder.setFundRepayTime(settleTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

        // 只有线上三方分账的，才走这边去更新二清
        if (RepayTypeEnum.ONLINE.name().equals(transLog.getSubTransType()) && CollectionUtils.isNotEmpty(settlePlans)) {
            List<Integer> integers = settlePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
            // 3. 二清还款计划 还款成功更新应还
            if (context.getResultMap() != null) {
                context.getResultMap().put(String.valueOf(Collections.min(integers)), realInterest);
            } else {
                Map<String, Integer> resultMap = new HashMap<>();
                resultMap.put(String.valueOf(Collections.min(integers)), realInterest);
                context.setResultMap(resultMap);
            }
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(context).build());

        }

    }

    /**
     * 结清首期走代偿
     *
     * @param firstPlan
     */
    private void compensatoryRecon(StagePlan firstPlan) {
        JSONObject json = new JSONObject();
        json.put(MarginReconConstant.STAGE_NO, firstPlan.getStageNo());
        json.put(MarginReconConstant.MARGIN_DATE, DateUtils.dateToString(firstPlan.getRepayDate(), DateStyle.YYYYMMDD));
        json.put(MarginReconConstant.LOAN_NO, firstPlan.getLoanReceiptNo());
        json.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, firstPlan.getPrincipal());
        json.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, firstPlan.getInterest());
        clearingRepayReconAgentAdapter.handleMargin(json, ClearingRepayLabelEnum.COMPENSATORY);
    }

    /**
     * 修改结清的还款计划
     *
     * @param settlePlans
     * @param realInterest
     * @param nextWorkDay
     */
    private void updateSettlePlan(List<StagePlan> settlePlans, int realInterest, Date nextWorkDay, boolean isMargin) {
        // 反推资方扣款信息
        List<StagePlan> plansToUpdate = Lists.newArrayList();
        List<StagePlan> compensatoryPlanList = Lists.newArrayList();
        for (int i = settlePlans.size() - 1; i >= 0; i--) {
            StagePlan plan = settlePlans.get(i);
            StagePlan stagePlan = new StagePlan();
            stagePlan.setId(plan.getId());
            stagePlan.setFundStatus(PAY_OFF.name());
            stagePlan.setFundRepaidTime(nextWorkDay);
            int planActualAmount = i == 0 ? realInterest + plan.getPrincipal() : plan.getPrincipal();
            stagePlan.setActualAmount(planActualAmount);
            stagePlan.setIsMargin(isMargin);
            plansToUpdate.add(stagePlan);
            if (isMargin) {
                StagePlan compensatoryPlan = new StagePlan();
                compensatoryPlan.setLoanReceiptNo(plan.getLoanReceiptNo());
                compensatoryPlan.setInterest(i == 0 ? realInterest : 0);
                compensatoryPlan.setPrincipal(plan.getPrincipal());
                compensatoryPlan.setRepayDate(nextWorkDay);
                compensatoryPlan.setStageNo(plan.getStageNo());
                compensatoryPlanList.add(compensatoryPlan);
            }
        }
        plansToUpdate.forEach(stagePlanService::updateByPrimaryKeySelective);
        compensatoryPlanList.forEach(comPlan -> compensatoryRecon(comPlan));
    }

    /**
     * 更改分账单期的还款计划
     *
     * @param firstPlan
     * @param isMargin
     */
    private void updateSingleStagePlan(StagePlan firstPlan, boolean isMargin) {
        StagePlan settleFirstPlan = new StagePlan();
        settleFirstPlan.setId(firstPlan.getId());
        settleFirstPlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        settleFirstPlan.setFundRepaidTime(firstPlan.getRepayDate());
        settleFirstPlan.setActualAmount(firstPlan.getTotalAmount());
        settleFirstPlan.setIsMargin(isMargin);
        if (isMargin) {
            // 首期记录实代偿
            compensatoryRecon(firstPlan);
        }
        stagePlanService.updateByPrimaryKeySelective(settleFirstPlan);
    }

    private void updateTransLog(TransLog transLog, IncomeNotify.NotifyPlan notifyPlan, int repayAmount) {
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(transLog.getTransSerial());
        updateLog.setBeginStage(notifyPlan.getStageNo());
        updateLog.setEndStage(notifyPlan.getStageNo());
        updateLog.setAmount(repayAmount);
        transLogService.updateByPrimaryKeySelective(updateLog);
    }

    /**
     * 推送减免数据
     *
     * @param repayReq
     * @param derateAmount
     * @param transLog
     * @param incomeNotify
     * @param isMargin
     */
    private void runDerateProcess(RepayReq repayReq, int derateAmount, TransLog transLog, IncomeNotify incomeNotify, Boolean isMargin) {
        TransLog updateLog = new TransLog();
        updateLog.setTransSerial(repayReq.getBizSerial() + "_" + transLog.getBeginStage());
        updateLog.setBizSerial(repayReq.getBizSerial() + "_" + transLog.getBeginStage());
        updateLog.setCardNo(transLog.getCardNo());
        updateLog.setTransType(TransType.DERATE_REPAY.name());
        updateLog.setStageOrderNo(transLog.getStageOrderNo());
        updateLog.setBeginStage(incomeNotify.getNotifyPlans().get(0).getStageNo());
        updateLog.setEndStage(incomeNotify.getNotifyPlans().get(incomeNotify.getNotifyPlans().size() - 1).getStageNo());
        updateLog.setResult(TransResultStatus.UNKNOWN.toString());
        updateLog.setUid(incomeNotify.getUid());
        updateLog.setAmount(derateAmount);
        updateLog.setBank(repayReq.getBank());
        updateLog.setDeductChannel(incomeNotify.getDeductChannel());
        updateLog.setRespInfo(JSON.toJSONString(incomeNotify));
        updateLog.setAssetId(transLog.getAssetId());
        updateLog.setSubTransType(transLog.getSubTransType());
        transLogService.insertTransLog(updateLog);
        incomeNotify.setBizSerial(repayReq.getBizSerial() + "_" + transLog.getBeginStage());
        fundStrandIncomeNotifyPushService.runProcess(incomeNotify, isMargin);
    }


    /**
     * 统计下一个工作日的日期
     *
     * @return
     */
    private Date nextWorkDay(Date day) {
        int holidayDays = 1;
        try {
            DbKeyThreadlocalStore.setBankThreadLocal("DATAHUB");
            Date now = new DateTime(day).plusDays(1).toDate();
            boolean isWorkDay = (configs.getWorkDayConfList().containsKey(BankEnum.DXALBANK.name()) && configs.getWorkDayConfList().get(BankEnum.DXALBANK.name()).contains(DateUtils.dateToString(now, DateStyle.YYYY_MM_DD))) || isWorkDay(now);
            while (!isWorkDay) {
                now = new DateTime(now).plusDays(1).toDate();
                holidayDays++;
                isWorkDay = isWorkDay(now);
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.DXALBANK.name());
        // 如5号星期五，67为周末，需要加三天才是周一的工作日
        return new DateTime(day).plusDays(holidayDays).toDate();
    }

    /**
     * 判断是否是工作日 	是否工作日:1-是、0-否
     *
     * @param date
     * @return
     */
    private boolean isWorkDay(Date date) {
        String str = defaultDatahubMapper.selectCurDayIsWorkDay(DateUtils.dateToString(date, DateStyle.YYYY_MM_DD));
        log.info("{}查询日历数据库返回:{}", DateUtils.dateToString(date, DateStyle.YYYY_MM_DD), str);
        return Objects.equals("1", str);
    }

    private void sendRepayResultMqMsg(String bizSerial,RepayTransBo repayTransBo) {
        try {
            log.info("send dxal repay success msg {}", repayTransBo);
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(transLog.getStageOrderNo(), repayTransBo.getStageNoList());

            RepayResultMsgBo repayResultMsgBo = RepayResultMsgBo.builder()
                    .uid(transLog.getUid())
                    .stageOrderNo(transLog.getStageOrderNo())
                    .repayMode(transLog.getSubTransType())
                    .bank(transLog.getBank())
                    .assetId(transLog.getAssetId())
                    .result(transLog.getResult())
                    .stagePlans(stagePlans)
                    .settleFlag(repayTransBo.getSettle())
                    .build();

            bankDockingProducer.sendRepayResultMsg(repayResultMsgBo);
        } catch (Exception e) {
            log.warn("send repay result error", e);
        }

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
