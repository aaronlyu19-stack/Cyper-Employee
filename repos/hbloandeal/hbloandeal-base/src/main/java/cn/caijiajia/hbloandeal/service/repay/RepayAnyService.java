package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.feecalculator.common.constant.RepayTrialTypeEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.repay.AssetLightPlanBo;
import cn.caijiajia.hbloandeal.bo.repay.RepayAmountBo;
import cn.caijiajia.hbloandeal.bo.repay.RepayAnyAmountDetailBo;
import cn.caijiajia.hbloandeal.delegator.LoanDelegator;
import cn.caijiajia.hbloandeal.delegator.RepayengineFeignClient;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.common.constant.StagePlanStatus;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.repayengine.common.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author shehong
 * @date 2019/8/8
 */
@Slf4j
@Service
public class RepayAnyService {

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepayengineFeignClient repayengineFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private CommonService commonService;


    public RepayAnyAmountDetailBo getRepayAnyAmountDetail(List<String> repaymentList, String repaymentType, String uid) {
        if (CollectionUtils.isEmpty(repaymentList)) {
            return null;
        }
        RepayAnyAmountDetailBo repayAnyAmountDetailBo = null;
        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            repayAnyAmountDetailBo = getTotalRepayAnyAmountDetail(repaymentList, uid);
        } else if (PendingRepaymentTypeEnum.THIRTY_DAY.name().equals(repaymentType)) {
            repayAnyAmountDetailBo = getThirtyDayRepayAnyAmountDetail(repaymentList, uid);
        } else {
            repayAnyAmountDetailBo = getSingleOrderRepayAnyAmountDetail(repaymentList, uid);
        }
        return repayAnyAmountDetailBo;
    }


    /**
     * 总待还随借随还费用明细组装
     *
     * @param orderNoList
     * @param uid
     * @return
     */
    public RepayAnyAmountDetailBo getTotalRepayAnyAmountDetail(List<String> orderNoList, String uid) {
        List<String> repayAnyOrderNoList = Lists.newArrayList();
        List<String> normalOrderNoList = Lists.newArrayList();
        for (String orderNo : orderNoList) {
            if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo))) {
                repayAnyOrderNoList.add(orderNo);
            } else {
                normalOrderNoList.add(orderNo);
            }
        }
        return buildRepayAnyAmountDetailBo(repayAnyOrderNoList, normalOrderNoList, PendingRepaymentTypeEnum.TOTAL, uid);
    }


    /**
     * 三十日待还随借随还费用明细组装
     *
     * @param stagePlanNoList
     * @param uid
     * @return
     */
    public RepayAnyAmountDetailBo getThirtyDayRepayAnyAmountDetail(List<String> stagePlanNoList, String uid) {
        List<StagePlanResp> stagePlanDtoList = getStagePlanDtoList(uid, stagePlanNoList);
        Map<String, List<StagePlanResp>> stagePlanMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
        List<String> repayAnyPlanNoList = Lists.newArrayList();
        List<String> normalPlanNoList = Lists.newArrayList();
        for (String orderNo : stagePlanMap.keySet()) {
            List<StagePlanResp> stagePlanDtos = stagePlanMap.get(orderNo);
            List<String> stagePlanNos = stagePlanDtos.stream().map(StagePlanResp::getStagePlanNo).collect(Collectors.toList());
            boolean isRepayAny = BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo));
            boolean isContainLastPlan = stagePlanDtos.stream().anyMatch(stagePlanDto -> stagePlanDto.getStageTotal().equals(stagePlanDto.getStageNo()));
            //随借随还且结清
            if (isRepayAny && isContainLastPlan) {
                repayAnyPlanNoList.addAll(stagePlanNos);
            } else {
                normalPlanNoList.addAll(stagePlanNos);
            }
        }
        if (CollectionUtils.isEmpty(repayAnyPlanNoList)) {
            return null;
        }
        return buildRepayAnyAmountDetailBo(repayAnyPlanNoList, normalPlanNoList, PendingRepaymentTypeEnum.THIRTY_DAY, uid);
    }


    /**
     * 借还详情随借随还费用明细
     *
     * @param stagePlanNoList
     * @param uid
     * @return
     */
    public RepayAnyAmountDetailBo getSingleOrderRepayAnyAmountDetail(List<String> stagePlanNoList, String uid) {
        if (CollectionUtils.isEmpty(stagePlanNoList)) {
            return null;
        }
        List<StagePlanResp> stagePlanDtoList = getStagePlanDtoList(uid, stagePlanNoList);

        StagePlanResp stagePlan = stagePlanDtoList.get(0);
        boolean isRepayAny = BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(stagePlan.getOrderNo()));
        boolean isContainLastPlan = stagePlanDtoList.stream().anyMatch(stagePlanDto -> stagePlanDto.getStageTotal().equals(stagePlanDto.getStageNo()));
        if (isRepayAny && isContainLastPlan) {
            return buildRepayAnyAmountDetailBo(stagePlanNoList, Lists.newArrayList(), null, uid);
        }
        return null;
    }

    /**
     * 随借随还费用明细组装
     *
     * @param repayAnyList
     * @param normalList
     * @param uid
     * @return
     */
    private RepayAnyAmountDetailBo buildRepayAnyAmountDetailBo(List<String> repayAnyList, List<String> normalList, PendingRepaymentTypeEnum repaymentType, String uid) {
        if (CollectionUtils.isEmpty(repayAnyList)) {
            return null;
        }
        Integer principal = 0;
        Integer fee = 0;
        Integer lateFee = 0;
        Integer interest = 0;
        Integer earlySettleFee = 0;
        Integer amount = 0;
        Integer reduceInterestAmount = 0;
        RepayAmountBo repayAmountBo = null;
        List<String> normalStagePlanNoList = Lists.newArrayList();
        List<String> repayAnyStagePlanNoList = Lists.newArrayList();
        if (PendingRepaymentTypeEnum.TOTAL.equals(repaymentType)) {
            for (String repayAnyOrderNo : repayAnyList) {
                List<StagePlanResp> stagePlanRespList = loanOrderFeignClient.getStagePlans(repayAnyOrderNo);
                List<String> repayAnyStageNos = stagePlanRespList.stream().filter(stagePlanResp -> StagePlanStatus.LENDING.name().equals(stagePlanResp.getStatus())).map(StagePlanResp::getStagePlanNo).collect(Collectors.toList());
                repayAnyStagePlanNoList.addAll(repayAnyStageNos);
            }
            if (CollectionUtils.isNotEmpty(normalList)) {
                for (String normalOrderNo : normalList) {
                    List<StagePlanResp> stagePlanRespList = loanOrderFeignClient.getStagePlans(normalOrderNo);
                    List<String> normalStageNos = stagePlanRespList.stream().filter(stagePlanResp -> StagePlanStatus.LENDING.name().equals(stagePlanResp.getStatus())).map(StagePlanResp::getStagePlanNo).collect(Collectors.toList());
                    if(CollectionUtils.isNotEmpty(normalList)) {
                        normalStagePlanNoList.addAll(normalStageNos);
                    }
                }
            }
            repayAmountBo = getTotalRepayAmountBo(normalList, uid);
        } else {
            repayAnyStagePlanNoList.addAll(repayAnyList);
            repayAmountBo = getThirtyDayRepayAmountBo(normalList,uid);
            if(CollectionUtils.isNotEmpty(normalList)){
                normalStagePlanNoList.addAll(normalList);
            }
        }

        if (repayAmountBo != null) {
            earlySettleFee += LPUtils.nvl(repayAmountBo.getEarlySettleFee(), 0);
            amount += LPUtils.nvl(repayAmountBo.getActualTotalAmount(), 0);
        }
        RepayTrialCalculationResp repayTrialCalculationResp = repayTrial(uid, repayAnyStagePlanNoList);

        if (repayTrialCalculationResp != null && CollectionUtils.isNotEmpty(repayTrialCalculationResp.getPlanRepayTrialList())) {
            RepayTrialCalculationResp.PlanRepayTrial planRepayTrial = repayTrialCalculationResp.getPlanRepayTrialList().get(0);
            reduceInterestAmount += repayTrialCalculationResp.getTotalAmount() - repayTrialCalculationResp.getRepayAmount() + LPUtils.nvl(planRepayTrial.getEarlySettleFee(), 0);
            earlySettleFee += LPUtils.nvl(planRepayTrial.getEarlySettleFee(), 0);
            amount += repayTrialCalculationResp.getRepayAmount();
        }

        //随借随还和轻资产本金
        List<String> stagePlanNoList = Lists.newArrayList();
        stagePlanNoList.addAll(normalStagePlanNoList);
        stagePlanNoList.addAll(repayAnyStagePlanNoList);
        List<StagePlanResp> stagePlanDtoList = getStagePlanDtoList(uid, stagePlanNoList);
        for (StagePlanResp stagePlanDto : stagePlanDtoList) {
            principal += stagePlanDto.getLeftPrincipal();
            fee += stagePlanDto.getLeftFee();
            lateFee += LPUtils.nvl(stagePlanDto.getLeftLateFee(), 0);
            interest += LPUtils.nvl(stagePlanDto.getLeftInterest(), 0);
        }

        return RepayAnyAmountDetailBo.builder()
                .amount(amount)
                .earlySettleFee(earlySettleFee)
                .fee(fee)
                .interest(interest)
                .lateFee(lateFee)
                .principal(principal)
                .reduceInterestAmount(reduceInterestAmount)
                .build();
    }

    public RepayTrialCalculationResp repayTrial(String uid, List<String> stagePlanNoList) {
        // 试算
        RepayTrialCalculationReq repayTrialCalculationReq = new RepayTrialCalculationReq();
        repayTrialCalculationReq.setRepayTrialType(RepayTrialTypeEnum.STAGE_ORDER);
        repayTrialCalculationReq.setStagePlanNoList(stagePlanNoList);
        repayTrialCalculationReq.setUid(uid);

        RepayTrialCalculationResp repayTrialCalculationResp = null;
        try {
            repayTrialCalculationResp = repayengineFeignClient.repayTrial(repayTrialCalculationReq);
        } catch (Exception e) {
            log.warn("获取还款试算接口异常");
        }

        return repayTrialCalculationResp;
    }

    private List<StagePlanResp> getStagePlanDtoList(String uid, List<String> planNoList) {
        QueryPlanListReq queryPlanListDto = new QueryPlanListReq();
        queryPlanListDto.setPlanNoList(planNoList);
        queryPlanListDto.setUid(uid);
        return loanOrderFeignClient.getPlanInfo(queryPlanListDto);
    }

    private Integer getEarlySettleUpAmount(StageOrderInfoResp stageOrderInfoResp) {
        OrderInfoResp orderInfoResp = stageOrderInfoResp.getOrderInfoList().get(0);
        Integer earlySettleAmount = 0;
        for (Map<String, Object> planMap : orderInfoResp.getPlanInfoList()) {
            if (StagePlanStatus.LENDING.name().equals(planMap.get("lendStatus"))) {
                earlySettleAmount += (Integer) planMap.get("leftAmount");
            }
        }
        return earlySettleAmount;
    }

    public RepayAmountBo getTotalRepayAmountBo(List<String> repaymentList, String uid) {
        if (CollectionUtils.isEmpty(repaymentList)) {
            return null;
        }
        Integer repayTotalAmount = 0;
        Integer earlySettleFee = 0;
        Integer discountEarlySettleFee = 0;
        for (String orderNo : repaymentList) {
            StageOrderInfoResp stageOrderInfoResp = loanDelegator.getOrders(uid, null, orderNo, true);
            //获取订单，资方
            OrderInfoResp orderInfoResp = stageOrderInfoResp.getOrderInfoList().get(0);
            String assetbank = orderInfoResp.getBank();
            if (BizTypeCode.CASH.toString().equals(orderInfoResp.getBusinessType())) {
                Integer eachOrderEarlySettleFee = getOriginalEarlySettleUpFee(stageOrderInfoResp);
                earlySettleFee += eachOrderEarlySettleFee;
                discountEarlySettleFee += LPUtils.nvl(orderInfoResp.getDiscountedEarlySettleFee(), 0);
                repayTotalAmount += getEarlySettleUpAmount(stageOrderInfoResp);
            } else {
                Integer orderTotalAmount = 0;
                if (commonService.isSeamless(assetbank)) {
                    BankStageOrderBo bankGatewayOrder = pendingRepaymentService.getStageOrderFromBankGateway(assetbank, orderNo);
                    orderTotalAmount += bankGatewayOrder.getAmount() - bankGatewayOrder.getEarlySettleFee(); //不包含提前还款手续费
                    earlySettleFee += bankGatewayOrder.getEarlySettleFee();
                    discountEarlySettleFee += bankGatewayOrder.getEarlySettleFee();
                } else {
                    List<StagePlanResp> stagePlanRespList = loanOrderFeignClient.getStagePlans(orderNo);
                    for (StagePlanResp resp : stagePlanRespList) {
                        orderTotalAmount += resp.getLeftAmount();
                    }
                }
                repayTotalAmount += orderTotalAmount;
            }
        }

        return RepayAmountBo.builder().actualTotalAmount(repayTotalAmount).earlySettleFee(earlySettleFee).discountEarlySettleFee(discountEarlySettleFee).build();

    }


    private Integer getOriginalEarlySettleUpFee(StageOrderInfoResp stageOrderInfoResp) {
        OrderInfoResp orderInfoResp = stageOrderInfoResp.getOrderInfoList().get(0);
        return LPUtils.nvl(orderInfoResp.getOriginalEarlySettleFee(), 0);
    }


    public RepayAmountBo getThirtyDayRepayAmountBo(List<String> stagePlanNoList, String uid) {
        if (CollectionUtils.isEmpty(stagePlanNoList)) {
            return null;
        }
        Integer actualTotalAmount = 0;
        Integer earlySettleFee = 0;
        Integer checkAmount = 0;
        QueryPlanListReq queryPlanListDto = QueryPlanListReq.builder()
                .planNoList(stagePlanNoList)
                .uid(uid)
                .build();
        List<StagePlanResp> stagePlanDtoList = loanOrderFeignClient.getPlanInfo(queryPlanListDto);
        List<StagePlanResp> heavyAssetStagePlanList = Lists.newArrayList();
        Map<String, List<StagePlanResp>> stagePlanMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
        Map<String, List<AssetLightPlanBo>> assetLightPlanMap = Maps.newHashMap();
        for (String orderNo : stagePlanMap.keySet()) {
            List<StagePlanResp> stagePlanDtos = stagePlanMap.get(orderNo);
            cn.caijiajia.loan.common.resp.order.StageOrderInfoResp stageOrder = loanOrderFeignClient.getStageOrder(orderNo, uid);
            //轻资产金额结算
            if (commonService.isSeamless(stageOrder.getBank())) {
                BankStageOrderBo bankGatewayOrder = pendingRepaymentService.getStageOrderFromBankGateway(stageOrder.getBank(), orderNo);
                List<AssetLightPlanBo> assetLightPlanBoList = Lists.newArrayList();
                for (StagePlanResp stagePlanDto : stagePlanDtos) {
                    BankStagePlanBo stagePlanBo = pendingRepaymentService.getSamePlanByStageNo(stagePlanDto.getStageNo(), bankGatewayOrder.getStagePlans());
                    AssetLightPlanBo assetLightPlanBo = AssetLightPlanBo.builder().stagePlan(stagePlanBo).order(bankGatewayOrder).build();
                    assetLightPlanBoList.add(assetLightPlanBo);
                }
                assetLightPlanMap.put(bankGatewayOrder.getOrderNo(), assetLightPlanBoList);
            } else {
                heavyAssetStagePlanList.addAll(stagePlanDtos);
            }
        }

        // 轻资产金额结算的 && 金额不check
        if (MapUtils.isNotEmpty(assetLightPlanMap)) {
            for (String orderNo : assetLightPlanMap.keySet()) {
                List<AssetLightPlanBo> assetLightPlanList = assetLightPlanMap.get(orderNo);
                AssetLightPlanBo lastRepayPlan = assetLightPlanList.stream().max(Comparator.comparingInt(assetLightPlanBo -> assetLightPlanBo.getStagePlan().getStageNo())).get();
                if (lastRepayPlan.getOrder().getTotalStage().equals(lastRepayPlan.getStagePlan().getStageNo())) {
                    earlySettleFee += lastRepayPlan.getOrder().getEarlySettleFee();
                    int planRepayAmount = lastRepayPlan.getOrder().getAmount() - lastRepayPlan.getOrder().getEarlySettleFee();
                    actualTotalAmount += planRepayAmount;
                    //check金额修正
                    checkAmount += planRepayAmount;
                    for (AssetLightPlanBo plan : assetLightPlanList) {
                        checkAmount = checkAmount - plan.getStagePlan().getTotalAmount();
                    }
                } else {
                    for (AssetLightPlanBo plan : assetLightPlanList) {
                        actualTotalAmount += plan.getStagePlan().getTotalAmount();
                    }
                }
            }
        }
        if (CollectionUtils.isNotEmpty(heavyAssetStagePlanList)) {
            for (StagePlanResp stagePlan : heavyAssetStagePlanList) {
                actualTotalAmount += stagePlan.getLeftAmount();
            }
        }

        return RepayAmountBo.builder().actualTotalAmount(actualTotalAmount).earlySettleFee(earlySettleFee).checkAmount(checkAmount).build();
    }
}
