package cn.caijiajia.fundcore.service.fundcore.common.impl.citiccfc.zsph;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

/**
 * 中世普惠业务处理
 *
 * @Author wangjingyuan
 * @Date 2020/12/18 10:44 上午
 * @Version 1.0
 **/
@Slf4j
@Service
public class CiticcfcZsphRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;

    /**
     * 更新还款后业务
     *
     * @param result
     * @param repayTransBo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        if (repayTransBo.getSettle() == null || !repayTransBo.getSettle()) {
            // 更新trans_log日志
            TransLog transLogByBizSerial = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());

            // 更新还款计划状态
            StagePlan plan = stagePlanService.getStagePlansByOrderNoAndStageNo(repayTransBo.getStageNoList(), repayTransBo.getOrderNo()).get(0);
            Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(plan.getId());
            updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setHbRepaidTime(repayTime);
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setActualAmount(plan.getTotalAmount());
            updatePlan.setFundRepaidTime(repayTime);
            JSONObject jsonObject = new JSONObject();
            BigDecimal planTotalAmount = new BigDecimal(plan.getTotalAmount());
            Integer repayTotal = repayTransBo.getRepayReq().getRepayTotal();
            jsonObject.put(SplitAmountConstant.BANK_AMOUNT, planTotalAmount);
            jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT,
                    repayTotal == null ? 0 : new BigDecimal(repayTotal).subtract(planTotalAmount));

            if (RepayChannelEnum.CITICCFC.name().equals(transLogByBizSerial.getDeductChannel())) {
                updatePlan.setExtraParam(jsonObject.toJSONString());
            }

            stagePlanService.updateStagePlanSelective(updatePlan);

            TransLog transLog = new TransLog();
            transLog.setResult(TransResultStatus.SUCCESS.toString());
            Optional.ofNullable(repayTransBo.getRepayReq().getCardNo()).ifPresent(cardNo -> transLog.setCardNo(cardNo));
            Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> transLog.setRespCode(result.getRetCode()));
            Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
                transLog.setRespInfo(JSONObject.toJSONString(result));
                transLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
            });
            if (transLogByBizSerial.getAmount() == null) {
                transLog.setAmount(repayTotal == null ? plan.getTotalAmount() : repayTotal);
            }
            Optional.ofNullable(result.getRepaymentNo()).ifPresent(repaymentNo -> transLog.setSerialNo(repaymentNo));
            Optional.ofNullable(result.getRepayChannel()).ifPresent(repayChannel -> transLog.setDeductChannel(repayChannel));
            Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
            transLog.setMerchDate(merchDate);
            transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());
            return;
        } else {
            updateSettlePlans(result, repayTransBo, true);
        }
    }

    /**
     * 更新提前结清
     *
     * @param result
     * @param repayTransBo
     * @param updateHbStatus
     */
    private void updateSettlePlans(RepayResult result, RepayTransBo repayTransBo, boolean updateHbStatus) {
        // 获取订单号
        String orderNo = Optional.ofNullable(result.getOrderNo())
                .orElseGet(() -> {
                    String reqOrderNo = repayTransBo.getRepayReq().getOrderNo();
                    if (Strings.isNullOrEmpty(reqOrderNo)) {
                        reqOrderNo = repayTransBo.getRepayReq().getStagePlans().get(0).getStageOrderNo();
                    }
                    return reqOrderNo;
                });
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        //防止上下文里的期次有的已经发生了还款，导致实扣金额不正确，重新获取资方状态是lending的订单
        BigDecimal trialAmount = repayTransBo.getRepayTrialResp().getTrialAmount();
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        List<StagePlan> toHandlePlans = plans.stream()
                .filter(plan -> StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus()))
                .sorted(Comparator.comparingInt(StagePlan::getStageNo).reversed())
                .collect(toList());
        // 反推资方扣款信息
        List<StagePlan> plansToUpdate = Lists.newArrayList();
        for (StagePlan plan : toHandlePlans) {
            BigDecimal principal = new BigDecimal(plan.getPrincipal());
            BigDecimal leftTrialAmount = trialAmount.subtract(principal);
            if (leftTrialAmount.compareTo(BigDecimal.ZERO) >= 0) {
                StagePlan updatePlan = new StagePlan();
                updatePlan.setId(plan.getId());
                updatePlan.setStageNo(plan.getStageNo());
                updatePlan.setActualAmount(plan.getPrincipal());
                if (updateHbStatus) {
                    updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                    updatePlan.setHbRepaidTime(repayTime);
                }
                updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updatePlan.setFundRepaidTime(repayTime);
                plansToUpdate.add(updatePlan);
                trialAmount = leftTrialAmount;
            } else {
                break;
            }
        }
        // 设置还款成功结果
        TransLog transLogByBizSerial = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());

        // 将利息金额放在最小期次中
        StagePlan planMin = plansToUpdate.stream().min(Comparator.comparingInt(StagePlan::getStageNo)).get();
        planMin.setActualAmount(new BigDecimal(planMin.getActualAmount()).add(trialAmount).intValue());
        JSONObject jsonObject = new JSONObject();
        BigDecimal initTrialAmount = repayTransBo.getRepayTrialResp().getTrialAmount();
        Integer repayTotal = repayTransBo.getRepayReq().getRepayTotal();
        jsonObject.put(SplitAmountConstant.BANK_AMOUNT, Optional.ofNullable(initTrialAmount).orElse(BigDecimal.ZERO).intValue());
        jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT,
                repayTotal == null ? 0 : new BigDecimal(repayTotal).subtract(Optional.ofNullable(initTrialAmount).orElse(BigDecimal.ZERO)).intValue());
        if (RepayChannelEnum.CITICCFC.name().equals(transLogByBizSerial.getDeductChannel())) {
            planMin.setExtraParam(jsonObject.toJSONString());
        }
        for (StagePlan plan : plansToUpdate) {
            stagePlanService.updateStagePlanSelective(plan);
        }

        List<Integer> planNos = Lists.transform(plansToUpdate, StagePlan::getStageNo);
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            if (updateHbStatus) {
                updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
            }
            updateOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

        TransLog updateLog = new TransLog();
        if (transLogByBizSerial.getAmount() == null) {
            Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).ifPresent(amt -> updateLog.setAmount(amt.intValue()));
        }
        Optional.ofNullable(result.getRepaymentNo()).ifPresent(repaymentNo -> updateLog.setSerialNo(repaymentNo));
        Optional.ofNullable(result.getRepayChannel()).ifPresent(repayChannel -> updateLog.setDeductChannel(repayChannel));
        Date merchDate = Optional.ofNullable(result.getRepayTime()).orElse(new Date());
        updateLog.setMerchDate(merchDate);
        if (updateHbStatus) {
            updateLog.setResult(TransResultStatus.SUCCESS.toString());
        }
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

}
