package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.bo.RepayTrialOrderBo;
import cn.caijiajia.feecalculator.common.bo.RepayTrialPlanBo;
import cn.caijiajia.feecalculator.common.constant.EarlySettleFeeRuleEnum;
import cn.caijiajia.feecalculator.common.constant.EarlySettleJudgeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.service.repaytrial.impl.EarlySettleByAprImpl;
import cn.caijiajia.feecalculator.service.repaytrial.impl.EarlySettleByFullImpl;
import cn.caijiajia.feecalculator.service.repaytrial.impl.EarlySettleByHighestIrr;
import cn.caijiajia.feecalculator.service.repaytrial.impl.EarlySettleFeeByDayImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2019-12-04 14:13
 */
@Service
public class EarlySettleCalculatorMethodFactory {

    @Autowired
    private EarlySettleFeeByDayImpl earlySettleFeeByDay;

    @Autowired
    private EarlySettleByHighestIrr earlySettleByHighestIrr;

    @Autowired
    private EarlySettleByFullImpl earlySettleByFull;

    @Autowired
    private EarlySettleByAprImpl EarlySettleByAprImpl;


    public EarlySettleCalculatorMethod getEarlySettleCalculatorMethod(RepayTrialOrder order) {
        EarlySettleFeeRuleEnum earlySettleFeeRule = EarlySettleFeeRuleEnum.valueOf(order.getEarlySettleFeeRule());
        switch (earlySettleFeeRule) {
            case EARLY_SETTLE_BY_DAY:
                return earlySettleFeeByDay;
            case EARLY_SETTLE_BY_HIGHEST_IRR:
                return earlySettleByHighestIrr;
            case EARLY_SETTLE_BY_FULL:
                return earlySettleByFull;
            case EARLY_SETTLE_BY_APR:
                return EarlySettleByAprImpl;
            default:
                return earlySettleFeeByDay;
        }
    }

    /**
     * 提前结清逻辑处理
     */
    public List<RepayTrialOrderBo> earlySettleTrialResult(boolean isBill, boolean changeRepayAmount, int repayAmount, Date repayDate, List<RepayTrialOrderBo> repayTrialOrderBos, List<RepayTrialOrder> originalOrderList){

        if(isBill){
            //还享花订单
            for (RepayTrialOrder repayTrialOrder : originalOrderList){
                //不走提前结清逻辑的还享花订单
                if(!RepayTrialService.isEnjoyPayCalEarlySettle(repayTrialOrder)){
                    return repayTrialOrderBos;
                }
            }

            //还享花订单按还款日期从前往后排序
            originalOrderList = originalOrderList.stream().sorted(Comparator.comparing((RepayTrialOrder repayTrialOrder) -> {
                RepayTrialPlan repayTrialPlan = repayTrialOrder.getRepayStagePlans().get(0);
                return repayTrialPlan.getRepaymentDate();
            }).thenComparing(RepayTrialOrder::getOrderNo)).collect(Collectors.toList());
        }

        repayTrialOrderBos.forEach(repayTrialOrderBo -> repayTrialOrderBo.setIsEarlySettle(false));

        //聚合后的订单
        List<RepayTrialOrderBo> gatherOrder = BeanCopyUtil.listDepthCopy(repayTrialOrderBos, RepayTrialOrderBo.class);

        Map<String, RepayTrialOrderBo> orderBoMap = Maps.newHashMap();
        gatherOrder.forEach(orderBo -> {
            if(orderBoMap.containsKey(orderBo.getOrderNo())) {
                RepayTrialOrderBo repayTrialOrderBo = orderBoMap.get(orderBo.getOrderNo());
                repayTrialOrderBo.getRepayTrialPlanBoList().addAll(orderBo.getRepayTrialPlanBoList());
            }else {
                orderBoMap.put(orderBo.getOrderNo(), orderBo);
            }
        });

        //提前结清的分期
        List<String> earlySettleOrderNo = Lists.newArrayList();

        for (RepayTrialOrder order : originalOrderList) {

            RepayTrialOrderBo orderBo = orderBoMap.get(order.getOrderNo());

            //深度复制，提前结清时不直接修改orderBo的分期信息
            List<RepayTrialPlanBo> repayTrialPlanBoList = BeanCopyUtil.listDepthCopy(orderBo.getRepayTrialPlanBoList(), RepayTrialPlanBo.class);

            //判断是否提前结清
            if (!isEarlySettle(order, repayDate)){
                continue;
            }

            checkParam(order);

            //根据分期号排序
            repayTrialPlanBoList = repayTrialPlanBoList.stream().sorted(Comparator.comparing(RepayTrialPlanBo::getStageNo)).collect(Collectors.toList());

            //提前结清逻辑处理
            EarlySettleCalculatorMethod calculatorMethod = getEarlySettleCalculatorMethod(order);
            calculatorMethod.earlySettleCalculator(order, repayDate, repayTrialPlanBoList, changeRepayAmount, isBill);

            //订单提前结清减免后待还金额
            int needRepayAmount = repayTrialPlanBoList.stream().mapToInt(RepayTrialPlanBo::getLeftAmount).sum();

            int needRepayPrincipalAndFee = repayTrialPlanBoList.stream()
                    .mapToInt(repayTrialPlanBo -> repayTrialPlanBo.getLeftPrincipal() + repayTrialPlanBo.getLeftFee())
                    .sum();

            if(order.getEarlySettleJudgeType() == null){
                order.setEarlySettleJudgeType(EarlySettleJudgeTypeEnum.ALL);
            }

            if(order.getBankEarlySettleInfo() != null){
                order.setEarlySettleJudgeType(EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE);
            }

            switch (order.getEarlySettleJudgeType()) {
                case PRINCIPAL_AND_FEE:
                    if (repayAmount < needRepayPrincipalAndFee) {
                        continue;
                    }
                    break;
                case ALL:
                    if (repayAmount < needRepayAmount) {
                        //不是提前结清
                        continue;
                    }
                    break;
                default:
                    if (repayAmount < needRepayAmount) {
                        //不是提前结清
                        continue;
                    }
            }

            repayAmount -= needRepayAmount;

            orderBo.setIsEarlySettle(true);

            orderBo.setRepayTrialPlanBoList(repayTrialPlanBoList);

            earlySettleOrderNo.add(order.getOrderNo());
        }

        if(CollectionUtils.isNotEmpty(earlySettleOrderNo)) {
            List<String> processedOrderNo = Lists.newArrayList();
            List<RepayTrialOrderBo> needRemoveOrder = Lists.newArrayList();

            repayTrialOrderBos.forEach(orderBo -> {
                if(processedOrderNo.contains(orderBo.getOrderNo())) {
                    needRemoveOrder.add(orderBo);
                }else if(earlySettleOrderNo.contains(orderBo.getOrderNo())){
                    RepayTrialOrderBo earlySettleOrderBo = orderBoMap.get(orderBo.getOrderNo());
                    orderBo.setRepayTrialPlanBoList(earlySettleOrderBo.getRepayTrialPlanBoList());
                    orderBo.setIsEarlySettle(earlySettleOrderBo.getIsEarlySettle());
                    processedOrderNo.add(orderBo.getOrderNo());
                }
            });

            if(CollectionUtils.isNotEmpty(needRemoveOrder)) {
                repayTrialOrderBos.removeAll(needRemoveOrder);
            }
        }

        return repayTrialOrderBos.stream()
                .sorted(Comparator.comparing(orderBo -> {
                    if(orderBo.getIsEarlySettle()){
                        return 0;
                    }else {
                        return 1;
                    }
                }))
                .collect(Collectors.toList());


    }

    private static void checkParam(RepayTrialOrder order) {

        if(order.getTotalStage() == null){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "totalStage不能为空");
        }

        if(order.getPrincipal() == null){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "principal不能为空");
        }

        if(CollectionUtils.isEmpty(order.getOriginalStagePlans())){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "originalStagePlans不能为空");
        }

        if(StringUtils.isBlank(order.getEarlySettleFeeRule())){
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "earlySettleFeeRule不能为空");
        }

        if(order.getFirstInterestDate() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "firstInterestDate不能为空");
        }

        if(order.getAnnualFeeRate() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "annualFeeRate不能为空");
        }
    }

    public static boolean isEarlySettle(RepayTrialOrder originalOrder, Date repayDate) {
        List<OrdersInfo.PlanInfo> originalStagePlans = originalOrder.getOriginalStagePlans().stream().sorted(Comparator.comparing(OrdersInfo.PlanInfo::getStageNo)).collect(Collectors.toList());
        //如果还款日期大于等于最后一期的还款日，不是提前结清
        OrdersInfo.PlanInfo lastPlan = originalStagePlans.stream()
                .filter(planInfo -> planInfo.getStageNo().equals(originalOrder.getTotalStage()))
                .collect(Collectors.toList())
                .get(0);
        if(!lastPlan.getRepaymentDate().after(repayDate)){
            return false;
        }

        //还款的分期号
        List<String> repayPlanNos = originalOrder.getRepayStagePlans()
                .stream()
                .map(RepayTrialPlan::getStagePlanNo)
                .collect(Collectors.toList());

        //还款分期不包含最后一期
        if(!repayPlanNos.contains(lastPlan.getStagePlanNo())){
            return false;
        }

        for (RepayTrialPlan repayTrialPlan : originalOrder.getRepayStagePlans()){
            if(ObjectUtils.defaultIfNull(repayTrialPlan.getEarlySettleFee(), 0) > 0){
                //待还分期有提前结清手续费，不是提前结清
                return false;
            }
        }


        Date repayDay = new DateTime(repayDate).withTimeAtStartOfDay().toDate();
        //判断还款的分期是否逾期
        List<OrdersInfo.PlanInfo> exceedPlan = originalStagePlans.stream()
                .filter(planInfo -> repayPlanNos.contains(planInfo.getStagePlanNo()) && planInfo.getRepaymentDate().before(repayDay))
                .collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(exceedPlan)) {
            return false;
        }
        //原始未结清的分期号
        List<String> originalNotPayOffPlanNos = originalOrder.getOriginalStagePlans().stream()
                .filter(stagePlan -> stagePlan.getLeftAmount() != 0).map(OrdersInfo.PlanInfo::getStagePlanNo)
                .collect(Collectors.toList());
        boolean isEarlySettle = false;


        if(originalNotPayOffPlanNos.size() == repayPlanNos.size()){
            originalNotPayOffPlanNos.removeAll(repayPlanNos);

            if(originalNotPayOffPlanNos.size() == 0){
                //是提前结清
                isEarlySettle = true;
            }
        }

        return isEarlySettle;
    }

}
