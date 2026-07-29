package cn.caijiajia.channelcore.service.common.repay.impl;

import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.repay.SoldPayOffRequest;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.ISoldPayOffNotifyService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.msg.PayResultItem;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.PlanRepayEnhanceDetail;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2024/12/14 15:26
 */
@Slf4j
@Service
public class SoldPayOffService {

    @Autowired
    private IRepayPlanService repayPlanService;

    @Autowired
    private List<ISoldPayOffNotifyService> soldPayOffServiceList;


    @Autowired
    private ILendBasicService lendBasicService;

    /**
     * 出让订单结清通知
     *
     * @param soldPayOffRequest 包含债转结清所需信息的请求对象
     */
    public void payOffNotify(SoldPayOffRequest soldPayOffRequest) {
        //查询订单记录
        LendOrder lendOrder = lendBasicService.queryByOrderNo(soldPayOffRequest.getBillNo());
        if (Objects.isNull(lendOrder)) {
            log.warn("订单债转结清 orderNo {}，不存在，忽略处理！", soldPayOffRequest.getBillNo());
            return;
        }
        //查询核心订单
        RepayPlanReq repayPlanReq = RepayPlanReq.builder().orderNo(soldPayOffRequest.getBillNo()).build();
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlanV2(repayPlanReq);
        if (Objects.isNull(orderInfoResp) || !Indicator.Y.name().equals(orderInfoResp.getSoldPayoff())) {
            log.warn("订单债转结清 orderNo {}，查询无返回或未出让结清，忽略处理！", soldPayOffRequest.getBillNo());
            return;
        }
        //获取渠道通知实现类并通知
        ISoldPayOffNotifyService soldPayOffService = getISoldPayOffService(lendOrder.getChannel());
        if (Objects.isNull(soldPayOffService)) {
            log.warn("未获取通知实现类，channel {}", lendOrder.getChannel());
            return;
        }
        //出让结清通知
        soldPayOffService.soldPayOffNotify(orderInfoResp, lendOrder);
    }

    /**
     * 构建出让结清还款结果消息
     *
     * @param orderInfoResp 订单详情
     * @return RepayApplyResultMsg 还款结果性消息
     */
    public RepayApplyResultMsg soldPayOffRepayApplyResultMsg(OrderInfoResp orderInfoResp) {
        //过滤出让已结清的计划
        List<OrderPlanResp> orderPlanResps = Lists.newArrayList();

        List<PlanRepayEnhanceDetail> repayEnhanceDetailList = Lists.newArrayList();

        for (OrderPlanResp planResp : orderInfoResp.getPlans()) {
            if (Indicator.Y.name().equals(planResp.getSoldPayoff())) {
                orderPlanResps.add(planResp);
            }

            // 应还 = 应还本金 + 已还的其余费项
            Integer amount  = planResp.getPrincipal() + planResp.getPaidFee() + planResp.getPaidWarrantyFee() + planResp.getPaidInterest() + planResp.getPaidLateFee() + planResp.getPaidPrepaymentFee() + planResp.getPaidCompoundInterest();

            //还款入账后客户账详情
            PlanRepayEnhanceDetail planRepayEnhanceDetail = PlanRepayEnhanceDetail.builder()
                    .orderNo(orderInfoResp.getOrderNo())
                    .stagePlanNo(planResp.getStagePlanNo())
                    .uid(orderInfoResp.getUid())
                    .stage(planResp.getStageNo())
                    .bank(orderInfoResp.getBank())
                    .assetId(orderInfoResp.getAssetId())
                    .orderStatus(orderInfoResp.getLendStatus())
                    .planStatus(planResp.getLendStatus())
                    .planExceedStatus(planResp.getExceedStatus())
                    .repaymentDate(planResp.getRepaymentDate())
                    .annualFeeRate(orderInfoResp.getAnnualFeeRate())
                    .productCd(orderInfoResp.getProductCd())
                    .businessType(BusinessTypeEnum.valueOf(orderInfoResp.getBusinessType()))
                    .amount(amount)
                    .principal(planResp.getPrincipal())
                    .fee(planResp.getPaidFee())
                    .warrantyFee(planResp.getPaidWarrantyFee())
                    .interest(planResp.getPaidInterest())
                    .lateFee(planResp.getPaidLateFee())
                    .compoundInterest(planResp.getPaidCompoundInterest())
                    .earlySettleFee(planResp.getPaidPrepaymentFee())
                    .deductType(DeductTypeEnum.OFFLINE_REPAY.name())
                    .repaymentAmount(planResp.getLeftPrincipal())
                    .repaymentPrincipal(planResp.getLeftPrincipal())
                    .repaymentFee(0)
                    .repaymentWarrantyFee(0)
                    .repaymentInterest(0)
                    .repaymentLateFee(0)
                    .repaymentCompoundInterest(0)
                    .repaymentEarlySettleFee(0)
                    .leftAmount(0)
                    .leftPrincipal(0)
                    .leftFee(0)
                    .leftWarrantyFee(0)
                    .leftInterest(0)
                    .leftLateFee(0)
                    .leftCompoundInterest(0)
                    .leftEarlySettleFee(0)
                    .build();
            repayEnhanceDetailList.add(planRepayEnhanceDetail);
        }

        orderPlanResps.sort(Comparator.comparing(OrderPlanResp::getStageNo));

        Integer successAmount = 0;
        List<String> stagePlanNoList = Lists.newArrayList();
        List<PlanRepayDetail> repayDetailList = Lists.newArrayList();

        for (OrderPlanResp orderPlanResp : orderPlanResps) {
            successAmount += orderPlanResp.getLeftPrincipal();
            stagePlanNoList.add(orderPlanResp.getStagePlanNo());
            //还款入账明细
            PlanRepayDetail planRepayDetail = PlanRepayDetail.builder()
                    .orderNo(orderInfoResp.getOrderNo())
                    .stagePlanNo(orderPlanResp.getStagePlanNo())
                    .uid(orderInfoResp.getUid())
                    .payChannel(PayChannel.AO_OFFLINE)
                    .payType(PayType.AO_OFFLINE_PAY)
                    .deductStatus(DeductStatus.RECORD_SUCCESS)
                    .repayAmount(orderPlanResp.getLeftPrincipal())
                    .principle(orderPlanResp.getLeftPrincipal())
                    .fee(0)
                    .lateFee(0)
                    .interest(0)
                    .warrantyFee(0)
                    .earlySettleFee(0)
                    .compoundInterest(0)
                    .deductCreatedAt(orderPlanResp.getSoldPayoffTime())
                    .deductEndedAt(orderPlanResp.getSoldPayoffTime())
                    .recordEndedAt(orderPlanResp.getSoldPayoffTime())
                    .recordStartedAt(orderPlanResp.getSoldPayoffTime())
                    .build();

            repayDetailList.add(planRepayDetail);

        }

        //支付工具支付详情
        PayResultItem payResultItem = new PayResultItem();
        payResultItem.setSuccessAmount(successAmount);
        payResultItem.setFailureAmount(0);
        payResultItem.setPayType(PayType.AO_OFFLINE_PAY);

        String bizSerial = UuidUtil.randomUUID();
        RepayApplyResultMsg request = new RepayApplyResultMsg();
        request.setUid(orderInfoResp.getUid());
        request.setBizSerial(bizSerial);
        request.setRepayApplyNo(bizSerial);
        request.setRepayType(RepayType.BY_STAGE_PLAN);
        request.setRepayCategory(RepayCategory.STAGE);
        request.setRepayWay(RepayWay.AO_OFFLINE);
        request.setSuccessAmount(successAmount);
        request.setFailureAmount(0);
        request.setStatus(RepayStatus.SUCCESS);
        request.setFinishedTime(orderPlanResps.get(orderPlanResps.size() - 1).getSoldPayoffTime());
        request.setStageOrderNoList(Lists.newArrayList(orderInfoResp.getOrderNo()));
        request.setStagePlanNoList(stagePlanNoList);
        request.setPayResultItemList(Lists.newArrayList(payResultItem));
        request.setRepayDetailList(repayDetailList);
        request.setRepayEnhanceDetailList(repayEnhanceDetailList);
        request.setReduceAmount(0);
        request.setRebackAmount(0);
        return request;
    }


    private ISoldPayOffNotifyService getISoldPayOffService(String channel) {
        for (int i = 0; (soldPayOffServiceList != null && i < soldPayOffServiceList.size()); i++) {
            if (channel.equals(soldPayOffServiceList.get(i).getChannel())) {
                return soldPayOffServiceList.get(i);
            }
        }
        return null;
    }

}
