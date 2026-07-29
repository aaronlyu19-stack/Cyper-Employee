package cn.caijiajia.feecalculator.service.adjust.order;

import cn.caijiajia.feecalculator.common.bo.AdjustOrderBo;
import cn.caijiajia.feecalculator.common.bo.AdjustPlanBo;
import cn.caijiajia.feecalculator.common.bo.AdjustPlanInfoBo;
import cn.caijiajia.feecalculator.common.bo.AdjustTrialOrderBo;
import cn.caijiajia.feecalculator.common.constant.AdjustTypeEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.adjust.order.*;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustTrialResp;
import cn.caijiajia.feecalculator.common.resp.adjust.order.PlanInfo;
import cn.caijiajia.feecalculator.common.resp.adjust.order.ReduceFeeAdjustOrderResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2019-07-16 15:13
 */
@Deprecated
@Service
public class AdjustOrderCalculateService {

    private static final List<ComponentsEnum> CAN_ADJUST_COMPONENTS_LIST = Lists.newArrayList(
            ComponentsEnum.PRINCIPAL
            , ComponentsEnum.FEE
            , ComponentsEnum.WARRANTY_FEE
            , ComponentsEnum.EARLY_SETTLE_FEE
            , ComponentsEnum.INTEREST
            , ComponentsEnum.LATE_FEE
            , ComponentsEnum.COMPOUND_INTEREST
    );

    public AdjustOrderCalculateResp adjustOrderCalculate(AdjustOrderCalculateReq calculateReq) {

        valid(calculateReq);

        Map<String, List<AdjustComponentDetail>> planAdjustMap = Maps.newHashMap();

        calculateReq.getComponentDetails().forEach(adjustComponentDetail -> {
            Map<String, AdjustComponentDetail> adjustMap = adjustCalculate(calculateReq.getPlanInfos(), adjustComponentDetail);
            buildPlanAdjust(planAdjustMap, adjustMap);
        });

        return getAdjustOrderCalculateResp(calculateReq, planAdjustMap);
    }

    /**
     * 根据订单总金额计算分期调账明细
     * @param adjustOrderReq
     * @return
     */
    public AdjustOrderCalculateResp adjustOrderCalculate(AdjustOrderReq adjustOrderReq){

        List<AdjustPlanInfoBo> planInfos = adjustOrderReq.getPlanInfos();

        int originalAmount = planInfos.stream().mapToInt(AdjustPlanInfoBo::getAmount).sum();

        if(adjustOrderReq.getOrderTotalAmount() > originalAmount){
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "订单总金额有误");
        }

        List<ComponentsEnum> components = adjustOrderReq.getComponents();
        //分期按还款日从前往后排序
        planInfos = planInfos.stream().sorted(Comparator.comparing(AdjustPlanInfoBo::getRepaymentDate)).collect(Collectors.toList());
        //调整总金额
        int adjustTotalAmount = originalAmount - adjustOrderReq.getOrderTotalAmount();
        //计算每个分期调账金额
        List<PlanInfo> planInfoList = getAdjustPlanInfos(planInfos, components, adjustTotalAmount);

        return buildResp(adjustOrderReq.getOrderNo(), planInfoList);
    }

    private AdjustOrderCalculateResp buildResp(String orderNo, List<PlanInfo> planInfoList) {
        AdjustOrderCalculateResp resp = new AdjustOrderCalculateResp();
        resp.setOrderNo(orderNo);
        resp.setPlanInfos(planInfoList);
        return resp;
    }

    private List<PlanInfo> getAdjustPlanInfos(List<AdjustPlanInfoBo> planInfos, List<ComponentsEnum> components, int adjustTotalAmount) {
        List<PlanInfo> planInfoList = Lists.newArrayList();

        for (AdjustPlanInfoBo planInfoBo : planInfos){
            List<AdjustComponentDetail> adjustComponentDetailList = Lists.newArrayList();

            for (ComponentsEnum component : components){

                if(adjustTotalAmount == 0){
                    break;
                }

                int componentAmount = ObjectUtils.defaultIfNull(getComponentAmount(planInfoBo, component), 0);
                //当前分期调整金额
                int adjustAmount = Math.min(componentAmount, adjustTotalAmount);

                if(adjustAmount == 0){
                    continue;
                }

                adjustTotalAmount -= adjustAmount;

                AdjustComponentDetail detail = new AdjustComponentDetail();
                detail.setAmount(adjustAmount);
                detail.setComponents(component);
                detail.setDirection(DirectionEnum.DOWN);

                adjustComponentDetailList.add(detail);
            }

            PlanInfo planInfo = new PlanInfo();
            planInfo.setStagePlanNo(planInfoBo.getStagePlanNo());
            planInfo.setAdjustComponentDetails(adjustComponentDetailList);

            planInfoList.add(planInfo);
        }
        return planInfoList;
    }


    private void valid(AdjustOrderCalculateReq calculateReq) {
        List<AdjustOrderCalculateReq.PlanInfo> planInfos = calculateReq.getPlanInfos();
        List<String> planNos = planInfos.stream().map(AdjustOrderCalculateReq.PlanInfo::getStagePlanNo)
                .distinct().collect(Collectors.toList());

        if (planNos.size() != planInfos.size()) {
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "分期重复");
        }

        int totalFee = 0;
        int totalInterest = 0;
        int totalLateFee = 0;
        int totalWarrantyFee = 0;
        int totalEarlySettleFee = 0;

        int adjustDownTotalFee = 0;
        int adjustDownTotalInterest = 0;
        int adjustDownTotalLateFee = 0;
        int adjustDownTotalWarrantyFee = 0;
        int adjustDownTotalEarlySettleFee = 0;

        for (AdjustOrderCalculateReq.PlanInfo planInfo : planInfos) {
            totalFee += planInfo.getFee();
            totalInterest += planInfo.getInterest();
            totalLateFee += planInfo.getLateFee();
            totalWarrantyFee += planInfo.getWarrantyFee();
            totalEarlySettleFee += ObjectUtils.defaultIfNull(planInfo.getEarlySettleFee(), 0);

            adjustDownTotalFee += planInfo.getAdjustDownTotalFee();
            adjustDownTotalInterest += planInfo.getAdjustDownTotalInterest();
            adjustDownTotalLateFee += planInfo.getAdjustDownTotalLateFee();
            adjustDownTotalWarrantyFee += planInfo.getAdjustDownTotalWarrantyFee();
            adjustDownTotalEarlySettleFee += ObjectUtils.defaultIfNull(planInfo.getAdjustDownTotalEarlySettleFee(), 0);
        }

        for (AdjustComponentDetail componentDetail : calculateReq.getComponentDetails()) {
            int amount = componentDetail.getAmount();
            ComponentsEnum components = componentDetail.getComponents();
            int planAmount = 0;
            int planAdjustDownAmount = 0;

            switch (components) {
                case FEE:
                    planAmount = totalFee;
                    planAdjustDownAmount = adjustDownTotalFee;
                    break;
                case INTEREST:
                    planAmount = totalInterest;
                    planAdjustDownAmount = adjustDownTotalInterest;
                    break;
                case LATE_FEE:
                    planAmount = totalLateFee;
                    planAdjustDownAmount = adjustDownTotalLateFee;
                    break;
                case WARRANTY_FEE:
                    planAmount = totalWarrantyFee;
                    planAdjustDownAmount = adjustDownTotalWarrantyFee;
                    break;
                case EARLY_SETTLE_FEE:
                    planAmount = totalEarlySettleFee;
                    planAdjustDownAmount = adjustDownTotalEarlySettleFee;
                default:

            }

            int compareAmount = planAmount;
            if(componentDetail.getDirection() == DirectionEnum.UP){
                compareAmount = planAdjustDownAmount;
            }

            if (compareAmount < amount) {
                throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "调账金额有误");
            }
        }
    }

    private AdjustOrderCalculateResp getAdjustOrderCalculateResp(AdjustOrderCalculateReq calculateReq, Map<String, List<AdjustComponentDetail>> planAdjustMap) {
        AdjustOrderCalculateResp resp = new AdjustOrderCalculateResp();
        resp.setOrderNo(calculateReq.getOrderNo());

        List<PlanInfo> planInfos = Lists.newArrayList();
        planAdjustMap.forEach((key, value) -> {
            PlanInfo planInfo = new PlanInfo();
            planInfo.setStagePlanNo(key);
            planInfo.setAdjustComponentDetails(value);
            planInfos.add(planInfo);
        });

        resp.setPlanInfos(planInfos);

        return resp;
    }


    private void buildPlanAdjust(Map<String, List<AdjustComponentDetail>> planAdjustMap, Map<String, AdjustComponentDetail> adjustMap) {
        adjustMap.forEach((key, value) -> {
            List<AdjustComponentDetail> adjustComponentDetailList = planAdjustMap.get(key);
            if (adjustComponentDetailList == null) {
                adjustComponentDetailList = Lists.newArrayList();
            }
            adjustComponentDetailList.add(value);
            planAdjustMap.put(key, adjustComponentDetailList);
        });
    }


    private Map<String, AdjustComponentDetail> adjustCalculate(List<AdjustOrderCalculateReq.PlanInfo> planInfos
            , AdjustComponentDetail adjustComponentDetail) {
        Map<String, AdjustComponentDetail> adjustMap = Maps.newHashMap();

        int adjustTotalAmount = adjustComponentDetail.getAmount();
        DirectionEnum direction = adjustComponentDetail.getDirection();

        ComponentsEnum componentsEnum = adjustComponentDetail.getComponents();

        for (AdjustOrderCalculateReq.PlanInfo planInfo : planInfos) {
            //分期对应金额
            int planAmount = 0;
            if (direction == DirectionEnum.DOWN) {
                planAmount = getComponentAmount(planInfo, componentsEnum);
            } else {
                planAmount = getComponentAdjustDownTotalAmount(planInfo, componentsEnum);
            }
            //当前分期调整金额
            int adjustAmount = Math.min(planAmount, adjustTotalAmount);

            AdjustComponentDetail detail = new AdjustComponentDetail();
            detail.setAmount(adjustAmount);
            detail.setComponents(componentsEnum);
            detail.setDirection(direction);

            adjustMap.put(planInfo.getStagePlanNo(), detail);

            adjustTotalAmount -= adjustAmount;
        }

        return adjustMap;
    }


    private Integer getComponentAmount(AdjustOrderCalculateReq.PlanInfo planInfo, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case FEE:
                return planInfo.getFee();
            case INTEREST:
                return planInfo.getInterest();
            case LATE_FEE:
                return planInfo.getLateFee();
            case WARRANTY_FEE:
                return planInfo.getWarrantyFee();
            case EARLY_SETTLE_FEE:
                return ObjectUtils.defaultIfNull(planInfo.getEarlySettleFee(), 0);
            default:
                return 0;
        }
    }

    private Integer getComponentAmount(AdjustPlanInfoBo planInfoBo, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case FEE:
                return planInfoBo.getFee();
            case INTEREST:
                return planInfoBo.getInterest();
            case LATE_FEE:
                return planInfoBo.getLateFee();
            case WARRANTY_FEE:
                return planInfoBo.getWarrantyFee();
            case PRINCIPAL:
                return planInfoBo.getPrincipal();
            default:
                return 0;
        }
    }

    private Integer getComponentAdjustDownTotalAmount(AdjustOrderCalculateReq.PlanInfo planInfo, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case FEE:
                return planInfo.getAdjustDownTotalFee();
            case INTEREST:
                return planInfo.getAdjustDownTotalInterest();
            case LATE_FEE:
                return planInfo.getAdjustDownTotalLateFee();
            case WARRANTY_FEE:
                return planInfo.getAdjustDownTotalWarrantyFee();
            case EARLY_SETTLE_FEE:
                return ObjectUtils.defaultIfNull(planInfo.getAdjustDownTotalEarlySettleFee(), 0);
            default:
                return 0;
        }
    }

    /**
     * 息费减免试算
     */
    public ReduceFeeAdjustOrderResp reduceFeeAdjustCalculate(ReduceFeeAdjustReq reduceFeeAdjustReq){
        List<AdjustOrderCalculateResp> orderCalculateResps = Lists.newArrayList();
        reduceFeeAdjustReq.getOrderBoList().forEach(adjustOrderBo -> {
            AdjustOrderCalculateResp calculateResp = reduceFeeCalculate(adjustOrderBo);
            orderCalculateResps.add(calculateResp);
        });
        return ReduceFeeAdjustOrderResp.builder().orderCalculateResps(orderCalculateResps).build();
    }

    private AdjustOrderCalculateResp reduceFeeCalculate(AdjustOrderBo adjustOrderBo){
        List<PlanInfo> planInfoList = getAdjustPlanInfo(adjustOrderBo.getComponents(), adjustOrderBo.getPrincipal(),
                adjustOrderBo.getAnnualFeeRate(), adjustOrderBo.getPlanInfoBoList());
        return buildResp(adjustOrderBo.getOrderNo(), planInfoList);
    }

    public List<PlanInfo> getAdjustPlanInfo(List<ComponentsEnum> components, Integer principal, BigDecimal annualFeeRate,List<AdjustPlanInfoBo> planInfoBoList) {
        //调减一日息金额
        int adjustAmount = new BigDecimal(principal).multiply(annualFeeRate)
                .divide(new BigDecimal(360), 0, BigDecimal.ROUND_HALF_UP).intValue();

        return getAdjustPlanInfos(planInfoBoList, components, adjustAmount);
    }

    /**
     * 调账试算
     */
    public AdjustTrialResp adjustTrial(AdjustTrialReq adjustTrialReq){
        List<AdjustOrderCalculateResp> respList = Lists.newArrayList();
        adjustTrialReq.getAdjustTrialOrderBos().forEach(adjustTrialOrderBo -> {
            AdjustOrderCalculateResp resp  = adjustTrialOrder(adjustTrialOrderBo);
            respList.add(resp);
        });

        return AdjustTrialResp.builder()
                .adjustOrderResps(respList)
                .build();
    }

    /**
     * 订单调账
     */
    private AdjustOrderCalculateResp adjustTrialOrder(AdjustTrialOrderBo adjustTrialOrderBo) {

        List<PlanInfo> adjustPlanDetail = Lists.newArrayList();

        if(AdjustTypeEnum.BY_FINAL_PLAN == adjustTrialOrderBo.getAdjustTypeEnum()) {
            adjustByFinalPlan(adjustTrialOrderBo, adjustPlanDetail);
        }

        AdjustOrderCalculateResp resp = new AdjustOrderCalculateResp();
        resp.setOrderNo(adjustTrialOrderBo.getOrderNo());
        resp.setPlanInfos(adjustPlanDetail);
        resp.setNeedAdjust(CollectionUtils.isNotEmpty(adjustPlanDetail));

        return resp;
    }

    private void adjustByFinalPlan(AdjustTrialOrderBo adjustTrialOrderBo, List<PlanInfo> adjustPlanDetail) {
        Map<Integer, AdjustPlanBo> finalPlanMap = adjustTrialOrderBo.getFinalPlan()
                .stream().collect(Collectors.toMap(AdjustPlanBo::getStageNo, planBo -> planBo, (key1, key2) -> key2));

        adjustTrialOrderBo.getOriginalPlan().forEach(originalPlan -> {
            AdjustPlanBo finalPlan = finalPlanMap.get(originalPlan.getStageNo());

            Map<ComponentsEnum, AdjustPlanBo.ComponentAmount> originalAmountMap = originalPlan.getComponentAmountMap();
            Map<ComponentsEnum, AdjustPlanBo.ComponentAmount> finalAmountMap;

            if(finalPlan == null) {
                finalAmountMap = Maps.newHashMap();
            }else {
                finalAmountMap = finalPlan.getComponentAmountMap();
            }

            List<AdjustComponentDetail> adjustDetails = Lists.newArrayList();

            CAN_ADJUST_COMPONENTS_LIST.forEach(componentsEnum -> {
                AdjustComponentDetail adjustComponentDetail = getAdjustComponentDetail(originalPlan, originalAmountMap, finalAmountMap, componentsEnum);
                if(adjustComponentDetail.getAmount() != 0){
                    //需要调账
                    adjustDetails.add(adjustComponentDetail);
                }
            });

            if(CollectionUtils.isNotEmpty(adjustDetails)){
                PlanInfo planInfo  = new PlanInfo();
                planInfo.setStagePlanNo(originalPlan.getStagePlanNo());
                planInfo.setAdjustComponentDetails(adjustDetails);
                adjustPlanDetail.add(planInfo);
            }
        });
    }

    private AdjustComponentDetail getAdjustComponentDetail(AdjustPlanBo originalPlan, Map<ComponentsEnum, AdjustPlanBo.ComponentAmount> originalAmountMap, Map<ComponentsEnum, AdjustPlanBo.ComponentAmount> finalAmountMap, ComponentsEnum componentsEnum) {
        int originalAmount = 0;
        int originalLeftAmount = 0;

        int finalAmount = 0;
        int finalLeftAmount = 0;

        if(originalAmountMap.containsKey(componentsEnum)){
            originalAmount = ObjectUtils.defaultIfNull(originalAmountMap.get(componentsEnum).getAmount(), 0);
            originalLeftAmount = ObjectUtils.defaultIfNull(originalAmountMap.get(componentsEnum).getLeftAmount(), 0);
        }

        if(finalAmountMap.containsKey(componentsEnum)){
            finalAmount = ObjectUtils.defaultIfNull(finalAmountMap.get(componentsEnum).getAmount(), 0);
            finalLeftAmount = ObjectUtils.defaultIfNull(finalAmountMap.get(componentsEnum).getLeftAmount(), 0);
        }

        int adjustAmount = finalAmount - originalAmount;
        int adjustLeftAmount = finalLeftAmount - originalLeftAmount;

        if(adjustAmount != adjustLeftAmount){
            throw new CjjClientException(ErrorCode.ERR_ADJUST_PLAN_AMOUNT_NOT_MATCH.getCode()
                    , String.format("试算原始分期和最终分期剩余金额不一致, 分期号：%s", originalPlan.getStagePlanNo()));
        }

        DirectionEnum directionEnum = DirectionEnum.DOWN;

        if(adjustAmount > 0){
            //调增
            directionEnum = DirectionEnum.UP;
        }

        AdjustComponentDetail adjustComponentDetail = new AdjustComponentDetail();
        adjustComponentDetail.setDirection(directionEnum);
        adjustComponentDetail.setComponents(componentsEnum);
        adjustComponentDetail.setAmount(Math.abs(adjustAmount));
        return adjustComponentDetail;
    }

}
