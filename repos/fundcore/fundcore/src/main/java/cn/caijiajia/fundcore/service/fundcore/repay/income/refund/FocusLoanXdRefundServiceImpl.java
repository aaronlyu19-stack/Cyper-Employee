package cn.caijiajia.fundcore.service.fundcore.repay.income.refund;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.refund.RefundTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.SubTransType;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.income.PreCheckIncomeNotifyService;
import cn.caijiajia.fundcore.service.fundcore.refund.AibankdcpRefundService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.standincomenotify.FundStrandIncomeNotifyPusher;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;
import static java.util.stream.Collectors.toList;

/**
 * 小贷单独退货逻辑实现
 *
 * @author 黄士民
 * @date 2024/12/3 15:36
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.FOCUS_LOAN_XD)
public class FocusLoanXdRefundServiceImpl extends AibankdcpRefundService implements IncomeNotifyService {

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private FundStrandIncomeNotifyPusher fundStrandIncomeNotifyPusher;

    @Autowired
    private PreCheckIncomeNotifyService preCheckIncomeNotifyService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    protected ClearingRepayService clearingRepayService;

    @Override
    public void incomeNotify(IncomeNotify incomeNotify) {
        // 不是退货就推出
        if (!isRefund(incomeNotify)) {
            return;
        }

        log.info("{}接到incomeNotify退货消息,{}", incomeNotify.getBank(), JSON.toJSONString(incomeNotify));
        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        jsonObject.put("multiShare", false);
        incomeNotify.setExt(JSON.toJSONString(jsonObject));

        // 纪录入账信息
        fundStrandIncomeNotifyPusher.recordIncomeLog(incomeNotify);

        // 是否已处理 或者在处理中
        if (preCheckIncomeNotifyService.checkInfoFinished(incomeNotify)) {
            List<TransLog> transLogs = transLogService.selectTransLogListByOrderNoAndTransType(incomeNotify.getStageOrderNo(), TransType.REFUND.name());
            // 是否已经处理，处理过直接记录入账明细即可
            if (transLogs.stream().anyMatch(
                    transLog -> (TransType.REFUND.name().equals(transLog.getTransType()) || SubTransType.REFUND.name().equals(transLog.getSubTransType()))
                            && StatusEnum.SUCCESS.name().equals(transLog.getResult()))) {
                log.info("已推送退货信息，无需再次处理={}", JSON.toJSONString(incomeNotify));
            }
            return;
        }

        if (preCheckIncomeNotifyService.checkIsProcessing(incomeNotify)) {
            log.info("已有处理中记录，无需再次处理={}", JSON.toJSONString(incomeNotify));
            return;
        }

        // 退货
        refund(incomeNotify);
    }

    @Override
    public void createRepayBizFlowTask(String bank, List<StagePlan> stagePlans, StageOrder stageOrder, String bizSerial, boolean isSettle, JSONObject dataJson) {
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(INCOME_NOTIFY_TEMPLATE, bank));
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                .bizSerial(bizSerial)
                .loanNo(stageOrder.getLoanReceiptNo())
                //是否提前结清
                .settle(isSettle)
                .bank(bank)
                .assetId(stageOrder.getAssetId())
                .repayReq(RepayReq.builder().orderNo(stageOrder.getStageOrderNo()).uid(stageOrder.getUid())
                        .stagePlans(buildRepayStagePlan(stagePlans)).bizSerial(bizSerial).cardNo(stageOrder.getLendCardNo()).build())
                .orderNo(stageOrder.getStageOrderNo())
                .uid(stageOrder.getUid())
                .stageNoList(stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList()))
                .dataJson(new JSONObject().fluentPut("isIncomeNotify", true))
                .online(false)
                .transType(TransType.INCOME.name())
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();
        bizFlowFactory.runBizFlow(bank, bsKey, bizSerial, Maps.newHashMap(), bo);
    }

    private List<RepayReq.StagePlanBo> buildRepayStagePlan(List<StagePlan> stagePlans) {
        List<RepayReq.StagePlanBo> result = new ArrayList<>();
        stagePlans.forEach(x -> {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(x.getStageOrderNo())
                    .totalStage(x.getTotalStage())
                    .stage(x.getStageNo())
                    .build();
            result.add(stagePlanBo);
        });
        return result;
    }

    @Override
    public TransLog buildTransLog(@NotNull IncomeNotify incomeNotify, String transType, int beginStage, int endStage, String result, Date merchDate) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UuidUtils.getUuid());
        transLog.setTransType(transType);
        transLog.setSubTransType(transType);
        transLog.setBatchNo(incomeNotify.getBizSerial().substring(0, incomeNotify.getBizSerial().lastIndexOf("-")));
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(beginStage);
        transLog.setEndStage(endStage);
        transLog.setResult(result);
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(incomeNotify.getBankAmount());
        transLog.setReconState(ReconResultStatus.UNRECON.toString());
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setMerchDate(merchDate);
        transLog.setRespInfo(JSONObject.toJSONString(incomeNotify));
        transLog.setBizSerial(incomeNotify.getBizSerial());
        return transLog;
    }

    @Override
    protected void updateStagePlan(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {
        try {
            // 先将分期状态更改
            updateStatus(incomeNotify, refundTransBo);

            clearingRepayService.repayStatusAdjust(incomeNotify);

            if (!refundTransBo.isRefundAll()) {
                List<StagePlan> stagePlans = this.stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()));
                JSONObject ext = JSONObject.parseObject(incomeNotify.getExt());
                Date refundTime = DateUtils.parseDate(ext.getString("refundTime"));
                stagePlans = stagePlans.stream().filter(x -> StagePlanStatus.LENDING.name().equals(x.getFundStatus()) && DateUtils.compareDate(refundTime, x.getRepayDate()) == 0).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(stagePlans)) {
                    StagePlan target = stagePlans.get(0);
                    if (incomeNotify.getNotifyPlans().stream().anyMatch(x -> x.getStageNo().equals(target.getStageNo()) && StagePlanStatus.PAY_OFF.name().equals(x.getStatus()))) {

                        //主动创建一条还款流水
                        updateStagePlanHbPayOff(target.getStageOrderNo(), target.getStageNo(), target.getRepayDate(), true);

                        String bizSerial = addTranslog(target, incomeNotify.getUid(), incomeNotify.getBank());

                        createRepayBizFlowTask(incomeNotify.getBank(), Arrays.asList(target), getStageOrder(incomeNotify), bizSerial, refundTransBo.isRefundAll(), null);
                    }

                }
            }
        } catch (ParseException e) {
            log.warn("转换refundTime异常,{}", JSON.toJSONString(incomeNotify), e);
        }
    }

    @Override
    protected void recordRefundInfo(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {
        int beginStage = incomeNotify.getNotifyPlans().stream().min(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo)).get().getStageNo();
        int endStage = incomeNotify.getNotifyPlans().stream().max(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo)).get().getStageNo();
        //和本地数据过滤
        List<StagePlan> stagePlanByStageOrderNo = this.stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo());
        int minStage = stagePlanByStageOrderNo.stream().filter(x -> StagePlanStatus.LENDING.name().equals(x.getFundStatus())).min(Comparator.comparing(StagePlan::getStageNo)).get().getStageNo();

        Optional<StagePlan> firstPlan = stagePlanByStageOrderNo.stream().filter(x -> StagePlanStatus.LENDING.name().equals(x.getFundStatus()) && DateUtils.compareDate(refundTransBo.getRefundTime(), x.getRepayDate()) == 0).findFirst();

        Date holdDate = refundTransBo.getHoldDate();
        if (firstPlan.isPresent()) {
            StagePlan stagePlan = firstPlan.get();
            holdDate = stagePlan.getRepayDate();
        }

        beginStage = Math.max(beginStage, minStage);


        TransLog transLog = buildTransLog(incomeNotify, TransType.REFUND.name(), beginStage, endStage, StatusEnum.INIT.name(), holdDate);
        transLogService.insertTransLog(transLog);
    }

    /***
     * 修改stagePlan 和 stageOrder 状态数据
     *
     * @param incomeNotify 入账信息
     */
    public void updateStatus(IncomeNotify incomeNotify, RefundTransBo refundTransBo) {
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());
        List<Integer> stageNos = notifyPlans.stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        Map<Integer, StagePlan> stagePlanMap = getStagePlanMap(incomeNotify.getStageOrderNo(), stageNos);

        // ========================== 1.更新分期 ==========================
        for (IncomeNotify.NotifyPlan stagePlanBo : notifyPlans) {
            // 入账对应数据库中的stagePlan
            StagePlan stagePlan = stagePlanMap.get(stagePlanBo.getStageNo());
            StagePlan updatePlan = new StagePlan();

            if (Objects.isNull(stagePlan)) {
                continue;
            }

            updatePlan.setId(stagePlan.getId());

            if (Objects.equals(stagePlan.getHbStatus(), PAY_OFF.name())
                    || !Objects.equals(stagePlanBo.getStatus(), PAY_OFF.name())) {
                // 未PAY_OFF，跳过
                continue;
            }
            updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
            updatePlan.setHbRepaidTime(refundTransBo.getRefundTime());
            stagePlanService.updateStagePlanSelective(updatePlan);
        }

        // ========================== 2.更新订单 ==========================

        List<Integer> allStageNos = IntStream.range(1, order.getTotalStage() + 1)
                .boxed().collect(toList());

        IntSummaryStatistics intSummaryStatistics = stageNos.stream().mapToInt(Integer::intValue).summaryStatistics();
        int minStageNo = intSummaryStatistics.getMin();

        if (!Objects.equals(order.getHbStatus(), PAY_OFF.name()) && stagePlanService.isStagePlanHbPayOff(order.getStageOrderNo(), allStageNos)) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(refundTransBo.getRefundTime());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
            StagePlan updatePlan = new StagePlan();
            updatePlan.setIsSettleUpStart("settle start");
            stagePlanService.updatePlanByOrderNoAndStageNo(updatePlan, order.getStageOrderNo(), minStageNo);
        }

    }

    private Map<Integer, StagePlan> getStagePlanMap(String stageOrderNo, List<Integer> stageNos) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, stageNos);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return new HashMap<>(16);
        }
        return stagePlans.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
    }
}
