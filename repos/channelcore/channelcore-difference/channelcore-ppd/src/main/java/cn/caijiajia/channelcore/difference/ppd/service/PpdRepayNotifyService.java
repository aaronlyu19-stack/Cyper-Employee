package cn.caijiajia.channelcore.difference.ppd.service;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.mqdto.PPdActiveRepayNotifyBo;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.vo.StagePlanItemVo;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2024/4/19 11:21
 */
@Service
@Slf4j
public class PpdRepayNotifyService {
    @Autowired
    private CreditQueryServiceImpl creditQueryServiceImpl;
    @Autowired
    private CommonService commonService;
    @Autowired
    private IRepayPlanService repayPlanService;

    static List<DeductStatus> SUCCESS_DEDUCT_STATUS_LIST = Lists.newArrayList(DeductStatus.DEDUCT_SUCCESS, DeductStatus.RECORD_SUCCESS);


    /**
     * 代扣结果通知
     */
    public void deductRepayResultNotify(LendOrder lendOrder, RepayApplyResultMsg repayApplyResultMsg) {
        UserApply credit = creditQueryServiceImpl.getUserApply(lendOrder.getUid(), lendOrder.getChannel());
        PPdActiveRepayNotifyBo notifyBuilder = PPdActiveRepayNotifyBo.builder()
                .orderNo(credit.getSerial())
                .loanNo(lendOrder.getSerial())
                .repayNo(repayApplyResultMsg.getRepayApplyNo())
                .build();

        List<PlanRepayDetail> planRepayDetailList = repayApplyResultMsg.getRepayDetailList().stream()
                .filter(planRepayDetail -> lendOrder.getOrderNo().equals(planRepayDetail.getOrderNo()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(planRepayDetailList)) {
            return;
        }

        List<PlanRepayDetail> successPlanRepayDetailList = planRepayDetailList.stream()
                .filter(planRepayDetail -> SUCCESS_DEDUCT_STATUS_LIST.contains(planRepayDetail.getDeductStatus()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(successPlanRepayDetailList)) {
            return;
        }

        Integer amount = 0;
        Integer principle = 0;
        Integer interestFee = 0;
        int overdueFee = 0;
        int otherFee = 0;
        for (PlanRepayDetail planRepayDetail : successPlanRepayDetailList) {
            amount += planRepayDetail.getRepayAmount();
            principle += planRepayDetail.getPrinciple();
            interestFee += planRepayDetail.getFee();
            overdueFee += (planRepayDetail.getInterest() + planRepayDetail.getLateFee());
            otherFee += (planRepayDetail.getWarrantyFee() + planRepayDetail.getEarlySettleFee());
        }

        notifyBuilder.setAmount(amount);
        notifyBuilder.setPrincipleAmount(principle);
        notifyBuilder.setInterestFee(interestFee);
        notifyBuilder.setOverdueFee(overdueFee);
        notifyBuilder.setOverdueList(Maps.newHashMap());
        notifyBuilder.setOtherFee(otherFee);
        notifyBuilder.setSuccessTime(repayApplyResultMsg.getFinishedTime().getTime());

        List<String> stagePlanNoList = successPlanRepayDetailList.stream().map(PlanRepayDetail::getStagePlanNo).collect(Collectors.toList());
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());

        List<OrderPlanResp> orderPlanRespList = orderInfoResp.getPlans().stream()
                .filter(planResp -> stagePlanNoList.contains(planResp.getStagePlanNo()))
                .collect(Collectors.toList());

        List<Integer> stageNoList= orderPlanRespList.stream()
                .map(OrderPlanResp::getStageNo)
                .collect(Collectors.toList());

        notifyBuilder.setPeriodNos(StringUtils.join(stageNoList,","));
        notifyBuilder.setRepayStatus("1");// 还款成功

        stageNoList.sort(Comparator.comparing(Function.identity()));
        Integer lastStageNo = stageNoList.get(stageNoList.size() - 1);
        OrderPlanResp lastPlanResp = orderPlanRespList.stream()
                .filter(planResp -> planResp.getStageNo().equals(lastStageNo))
                .findFirst().orElse(null);
        notifyBuilder.setSettleType(3);
        if(lastStageNo.equals(orderInfoResp.getTotalStage()) && stageNoList.size() > 1 && Objects.nonNull(lastPlanResp)){
            notifyBuilder.setPeriodNos("all");
            Date repayDate = new DateTime(repayApplyResultMsg.getFinishedTime()).withTimeAtStartOfDay().toDate();
            if(lastPlanResp.getRepaymentDate().before(repayDate)){
                // 因还款日 在 实际还款日 前  逾期结清
                notifyBuilder.setSettleType(2);
            }else if(lastPlanResp.getRepaymentDate().after(repayDate)){
                // 因还款日 在 实际还款日 后  提前结清
                notifyBuilder.setSettleType(1);
            }
        }

        int leftRepaymentAmount = orderPlanRespList.stream().mapToInt(OrderPlanResp::getLeftAmount).sum();
        if(leftRepaymentAmount > 0){
            notifyBuilder.setRepayStatus("3");
        }else{
            notifyBuilder.setRepayStatus("1");
        }

        notifyBuilder.setRepayPlace("2");
        notifyBuilder.setRemark(String.format("本金:%s元，利息%s元，罚息%s元，其他费用%s元", NumberUtil.fen2Yuan(principle),
                NumberUtil.fen2Yuan(interestFee),NumberUtil.fen2Yuan(overdueFee),NumberUtil.fen2Yuan(otherFee)));
        notify(lendOrder.getChannel(),notifyBuilder);
    }



    /**
     * 主动还款结果通知
     *
     * @param lendOrder
     * @param repayOrder
     * @param request
     */
    public void manualRepayResultNotify(LendOrder lendOrder, RepayOrder repayOrder, RepayResultRabbitMqRequest request) {
        UserApply credit = creditQueryServiceImpl.getUserApply(lendOrder.getUid(), lendOrder.getChannel());

        PPdActiveRepayNotifyBo notifyBuilder = PPdActiveRepayNotifyBo.builder()
                .orderNo(credit.getSerial())
                .loanNo(lendOrder.getSerial())
                .repayNo(Objects.nonNull(repayOrder) ? repayOrder.getSerial() : null)
                .build();

        List<String> stageList = JSONArray.parseArray(repayOrder.getStages()).toJavaList(String.class);
        RepayApplyResultResp repayApplyResultResp = request.getRepayApplyResultResp();

        Integer amount = 0;
        Integer principle = 0;
        Integer interestFee = 0;
        int overdueFee = 0;
        int otherFee = 0;
        List<StagePlanVo> successStagePlanVoList = repayApplyResultResp.getRepayDetailList().stream()
                .filter(stagePlanVo -> SUCCESS_DEDUCT_STATUS_LIST.contains(stagePlanVo.getDeductStatus()))
                .collect(Collectors.toList());

        List<String> stagePlanNoList = repayApplyResultResp.getStagePlanItemList().stream()
                .map(StagePlanItemVo::getStagePlanNo)
                .collect(Collectors.toList());
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build());
        // 待还金额
        int leftAmount = orderInfoResp.getPlans().stream()
                .filter(orderPlanResp->stagePlanNoList.contains(orderPlanResp.getStagePlanNo()))
                .mapToInt(OrderPlanResp::getLeftAmount).sum();

        // 成功返回实际还款金额
        if (CollectionUtils.isNotEmpty(successStagePlanVoList)) {
            for (StagePlanVo stagePlanVo : successStagePlanVoList) {
                amount += stagePlanVo.getRepayAmount();
                principle += stagePlanVo.getPrinciple();
                interestFee += stagePlanVo.getFee();
                overdueFee += (stagePlanVo.getInterest() + stagePlanVo.getLateFee());
                otherFee += (stagePlanVo.getWarrantyFee() + stagePlanVo.getEarlySettleFee());
            }
            notifyBuilder.setSuccessTime(repayOrder.getUpdatedAt().getTime() / 1000);
            notifyBuilder.setRepayStatus("1");// 还款成功
            if(leftAmount > 0){
                notifyBuilder.setRepayStatus("3");// 部分还款成功
            }
        } else {
            // 失败返回待还金额
            for (OrderPlanResp plan : orderInfoResp.getPlans()) {
                if (stagePlanNoList.contains(plan.getStagePlanNo())) {
                    amount += plan.getLeftAmount();
                    principle += plan.getLeftPrincipal();
                    interestFee += plan.getLeftFee();
                    overdueFee += (plan.getLeftInterest() + plan.getLeftLateFee());
                    otherFee += (plan.getLeftWarrantyFee() + plan.getLeftPrepaymentFee());
                }
            }
            notifyBuilder.setSuccessTime(null);
            notifyBuilder.setRemark(repayOrder.getMessage());
            notifyBuilder.setRepayStatus("2");// 还款失败
        }

        notifyBuilder.setAmount(amount);
        notifyBuilder.setPrincipleAmount(principle);
        notifyBuilder.setInterestFee(interestFee);
        notifyBuilder.setOverdueFee(overdueFee);
        notifyBuilder.setOverdueList(Maps.newHashMap());
        notifyBuilder.setOtherFee(otherFee);

        notifyBuilder.setPeriodNos(StringUtils.join(stageList, ","));
        notifyBuilder.setRepayPlace("1");//主动还款
        if (repayOrder.getRepayType().equals("PAYOFF")) {
            notifyBuilder.setSettleType(1);
            notifyBuilder.setPeriodNos("all");
        }

        notifyBuilder.setRemark(String.format("本金:%s元，利息%s元，罚息%s元，其他费用%s元", NumberUtil.fen2Yuan(principle),
                NumberUtil.fen2Yuan(interestFee),NumberUtil.fen2Yuan(overdueFee),NumberUtil.fen2Yuan(otherFee)));

        notify(lendOrder.getChannel(),notifyBuilder);
    }

    private void notify(String channel,PPdActiveRepayNotifyBo pPdActiveRepayNotifyBo){
        PPdNotifOutDTO outDto = commonService
                .egressPost(channel, "repayResultNotify", pPdActiveRepayNotifyBo, PPdNotifOutDTO.class);
        if (outDto.getCode() != 200) {
            log.warn("返回结果非成功! code:" + outDto.getCode() + ";mgs:" + outDto.getMsg());
            throw new ServiceException(new RuntimeException(outDto.getMsg()));
        }
    }

}
