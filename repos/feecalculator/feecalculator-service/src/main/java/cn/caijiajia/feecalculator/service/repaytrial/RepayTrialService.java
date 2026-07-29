package cn.caijiajia.feecalculator.service.repaytrial;

import cn.caijiajia.feecalculator.common.bo.*;
import cn.caijiajia.feecalculator.common.bo.config.CustomerIncomeConfig;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.req.repay.*;
import cn.caijiajia.feecalculator.common.resp.repay.*;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.NegotiateRepaymentStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.OverPay;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import cn.caijiajia.feecalculator.common.v3.req.OrderExtInfoByScene;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.common.v3.req.TrialDeduct;
import cn.caijiajia.feecalculator.common.v4.bo.BaseRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2019-05-07 13:50
 */
@Service
@Slf4j
public class RepayTrialService {
    @Autowired
    private RepayTrialMethodFactory repayTrialMethodFactory;

    @Autowired
    private EarlySettleCalculatorMethodFactory earlySettleCalculatorMethodFactory;

    @Autowired
    private IncomeTrialMethodFactory incomeTrialMethodFactory;
    @Autowired
    private LogMonitorService logMonitorService;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private DeductService deductService;
    @Autowired
    private Configs configs;

    /**
     * 还款试算服务类主入口
     *
     * @param repayTrialReq
     * @return
     */
    public RepayTrialResp repayTrial(RepayTrialReq repayTrialReq) {
        //获取试算方式
        RepayTrialMethod repayTrialMethod = repayTrialMethodFactory.getRepayTrialMethod(repayTrialReq.getRepayTrialType());
        if(repayTrialMethod == null){
            return null;
        }
        return repayTrialMethod.repayTrial(repayTrialReq);
    }

    /**
     * 还款试算接口
     * @param repaySplitReq
     * @return
     */
    public RepaymentTrialResp repaymentTrial(RepaymentTrialReq repaySplitReq){

        List<RepaySplitDetail> repaySplitDetails = Lists.newArrayList();

        Map<String, RepayTrialOrder> originalOrderMap = repaySplitReq.getRepayTrialOrders().stream()
                .collect(Collectors.toMap(RepayTrialOrder::getOrderNo, order -> order, (key1, key2) -> key2));

        //总应还金额
        int totalAmount = 0;
        //原始分期剩余金额
        Map<String, Integer> planOriginLeftAmount = Maps.newHashMap();
        for (RepayTrialOrder stageOrder : repaySplitReq.getRepayTrialOrders()){
            for (RepayTrialPlan stagePlan : stageOrder.getRepayStagePlans()){
                planOriginLeftAmount.put(stagePlan.getStagePlanNo(), stagePlan.getLeftAmount());
                totalAmount += stagePlan.getLeftAmount();
            }
        }

        if(CollectionUtils.isEmpty(repaySplitReq.getCoupon())){
            RepaySplitDetail repaySplitDetail = getNoCouponRepayDetail(repaySplitReq, originalOrderMap, planOriginLeftAmount);
            repaySplitDetails.add(repaySplitDetail);
        }else {
            //加入未使用优惠券的试算结果
            RepaySplitDetail noCouponRepayDetail = getNoCouponRepayDetail(repaySplitReq, originalOrderMap, planOriginLeftAmount);
            repaySplitDetails.add(noCouponRepayDetail);

            repaySplitReq.getCoupon().forEach(coupon -> {
                RepaymentTrialReq repaymentTrialReq = BeanCopyUtil.depthCopy(repaySplitReq, RepaymentTrialReq.class);

                Map<String, RepayTrialOrder> orderMap = repaymentTrialReq.getRepayTrialOrders().stream()
                        .collect(Collectors.toMap(RepayTrialOrder::getOrderNo, order -> order, (key1, key2) -> key2));
                //bo转换
                List<RepayTrialOrderBo> repayTrialOrders = transformBo(repaymentTrialReq.getRepayTrialOrders(), repaymentTrialReq.getIsBill());
                //期望还款金额分配
                distribution(repaymentTrialReq.getRepayAmount(), repayTrialOrders);
                //优惠券逻辑处理,先不考虑账期跨期问题
                int couponDownAmount = couponTrialResult(repayTrialOrders, coupon, true);
                //优惠券减免金额同时减少原始分期金额
                reduceOriginalPlanAmount(repayTrialOrders, orderMap);
                //提前结清调整结果
                repayTrialOrders = earlySettleCalculatorMethodFactory.earlySettleTrialResult(repaymentTrialReq.getIsBill(), true, repaymentTrialReq.getRepayAmount(), repaymentTrialReq.getRepayDate(), repayTrialOrders, repaymentTrialReq.getRepayTrialOrders());

                RepaySplitDetail repaySplitDetail = buildRepaySplitDetail(coupon, repayTrialOrders, planOriginLeftAmount, couponDownAmount, ObjectUtils.defaultIfNull(repaymentTrialReq.getOverPayAmount(), 0), orderMap);
                repaySplitDetails.add(repaySplitDetail);
            });
        }

        int realRepayTotalAmount = repaySplitDetails.stream().mapToInt(RepaySplitDetail::getRealRepayAmount).sum();

        return RepaymentTrialResp.builder()
                .totalAmount(totalAmount)
                .realTotalAmount(realRepayTotalAmount)
                .repayAmount(repaySplitReq.getRepayAmount())
                .repaySplitDetails(repaySplitDetails)
                .build();
    }

    private RepaySplitDetail getNoCouponRepayDetail(RepaymentTrialReq repaySplitReq, Map<String, RepayTrialOrder> originalOrderMap, Map<String, Integer> planOriginLeftAmount) {
        //bo转换
        List<RepayTrialOrderBo> repayTrialOrders = transformBo(repaySplitReq.getRepayTrialOrders(), repaySplitReq.getIsBill());
        //优惠券逻辑处理,先不考虑账期跨期问题,未传入优惠券，则使用金额是0
        int couponDownAmount = 0;
        //提前结清调整结果
        repayTrialOrders = earlySettleCalculatorMethodFactory.earlySettleTrialResult(repaySplitReq.getIsBill(), false, repaySplitReq.getRepayAmount(), repaySplitReq.getRepayDate(), repayTrialOrders, repaySplitReq.getRepayTrialOrders());
        //期望还款金额分配
        distribution(repaySplitReq.getRepayAmount(), repayTrialOrders);

        return buildRepaySplitDetail(null, repayTrialOrders, planOriginLeftAmount, couponDownAmount, ObjectUtils.defaultIfNull(repaySplitReq.getOverPayAmount(), 0), originalOrderMap);
    }

    public static void reduceOriginalPlanAmount(List<RepayTrialOrderBo> orderBoList, Map<String, RepayTrialOrder> originalOrderMap){
        orderBoList.forEach(orderBo -> {
            RepayTrialOrder originalOrder = originalOrderMap.get(orderBo.getOrderNo());

            //判断是否处理提前结清逻辑
            if(!isEnjoyPayCalEarlySettle(originalOrder)){
                return;
            }

            Map<String, OrdersInfo.PlanInfo> originalPlanMap = originalOrder.getOriginalStagePlans().stream()
                    .collect(Collectors.toMap(OrdersInfo.PlanInfo::getStagePlanNo, order -> order, (key1, key2) -> key2));

            orderBo.getRepayTrialPlanBoList().forEach(planBo -> {
                OrdersInfo.PlanInfo originalPlanInfo = originalPlanMap.get(planBo.getStagePlanNo());
                //成分变动明细
                Map<ComponentsEnum, AdjustAmountInfoBo> amountInfoBoMap = planBo.getAdjustAmountInfoBo();
                amountInfoBoMap.forEach((key, value) ->{
                    int repayCouponDownValue = value.getRepayCouponDownValue();
                    switch (key){
                        case FEE:
                            originalPlanInfo.setLeftFee(originalPlanInfo.getLeftFee() - repayCouponDownValue);
                            break;
                        case WARRANTY_FEE:
                            originalPlanInfo.setLeftWarrantyFee(ObjectUtils.defaultIfNull(originalPlanInfo.getLeftWarrantyFee(), 0) - repayCouponDownValue);
                        default:

                    }
                });
            });
        });
    }

    public static boolean isEnjoyPayCalEarlySettle(RepayTrialOrder repayTrialOrder){
        if(CollectionUtils.isEmpty(repayTrialOrder.getOriginalStagePlans())){
            //未切到提前结清逻辑的还享花订单，不处理提前结清逻辑
            log.info("未切到提前结清逻辑的还享花订单,订单号{}", repayTrialOrder.getOrderNo());
            return false;
        }
        return true;
    }

    /**
     * 还款金额分配
     * @param repayTotalAmount 本次预期还款金额
     * @param repayTrialOrderBos 分期明细
     */
    private void distribution(int repayTotalAmount, List<RepayTrialOrderBo> repayTrialOrderBos){
        for (RepayTrialOrderBo orderBo : repayTrialOrderBos){
            List<RepayTrialPlanBo> repayTrialPlanBoList = orderBo.getRepayTrialPlanBoList();

            //冲账顺序
            List<ComponentsEnum> incomeComponents = getIncomeComponentsOrder(orderBo.getRepayTrialConfigs());

            for (RepayTrialPlanBo planBo : repayTrialPlanBoList){
                if(repayTotalAmount == 0){
                    return;
                }
                int repayAmount = Math.min(planBo.getLeftAmount(), repayTotalAmount);
                planBo.setRepayAmount(repayAmount);
                //分配到各个成分
                Map<ComponentsEnum, Integer> componentRepayValue = distributionByComponent(planBo, repayAmount, incomeComponents);
                planBo.setComponentRepayValue(componentRepayValue);

                repayTotalAmount -= repayAmount;
            }

        }
    }

    private Map<ComponentsEnum, Integer> distributionByComponent(RepayTrialPlanBo planBo, int repayAmount, List<ComponentsEnum> incomeComponents){
        Map<ComponentsEnum, Integer> componentRepayValueMap = Maps.newHashMap();

        for (ComponentsEnum componentsEnum : incomeComponents) {

            if(repayAmount == 0){
                break;
            }

            int leftValue = getComponentLeftAmount(planBo, componentsEnum);

            int componentRepayValue = Math.min(leftValue, repayAmount);

            componentRepayValueMap.put(componentsEnum, componentRepayValue);

            repayAmount -= componentRepayValue;
        }

        return componentRepayValueMap;
    }

    /**
     * 获取冲账顺序
     */
    public static List<ComponentsEnum> getIncomeComponentsOrder(RepayTrialConfigs configs){

        if(configs == null || CollectionUtils.isEmpty(configs.getIncomeOrder())){
            return Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE, ComponentsEnum.EARLY_SETTLE_FEE
                    , ComponentsEnum.WARRANTY_FEE, ComponentsEnum.LATE_FEE, ComponentsEnum.INTEREST);
        }

        List<OrderedItem<ComponentsEnum>> incomeOrder = configs.getIncomeOrder();

        incomeOrder.sort(Comparator.comparing(OrderedItem::getOrder));
        List<ComponentsEnum> componentsList = Lists.newArrayList();

        incomeOrder.forEach(orderedItem -> {
            componentsList.add(orderedItem.getElement());
        });

        return componentsList;
    }


    private RepaySplitDetail buildRepaySplitDetail(DiscountCoupon coupon, List<RepayTrialOrderBo> repayTrialOrders
            , Map<String, Integer> originPlanLeftAmount, int couponDownAmount, Integer overPayAmount, Map<String, RepayTrialOrder> originalOrderMap) {
        //根据订单聚合
        Map<String, List<RepayTrialOrderBo>> orderMap = repayTrialOrders.stream().collect(Collectors.groupingBy(RepayTrialOrderBo::getOrderNo));

        List<RepayTrialOrderBo> orderBoList = Lists.newArrayList();

        orderMap.forEach((orderNo, orderBos) -> {
            RepayTrialOrderBo orderBo = BeanCopyUtil.depthCopy(orderBos.get(0), RepayTrialOrderBo.class);

            List<RepayTrialPlanBo> repayTrialPlanBoList = Lists.newArrayList();
            orderBos.forEach(bo -> repayTrialPlanBoList.addAll(bo.getRepayTrialPlanBoList()));
            orderBo.setRepayTrialPlanBoList(repayTrialPlanBoList);

            orderBoList.add(orderBo);
        });


        List<RepayTrialOrderResp> repayTrialOrderRespList = Lists.newArrayList();
        orderBoList.forEach(order -> {
            //响应订单信息
            RepayTrialOrderResp orderResp = new RepayTrialOrderResp();
            orderResp.setStageOrderNo(order.getOrderNo());
            orderResp.setBillCycle(order.getBillCycle());

            //响应分期信息
            List<RepayTrialPlanResp> planRespList = Lists.newArrayList();
            order.getRepayTrialPlanBoList().forEach(stagePlan -> {
                RepayTrialPlanResp planResp = new RepayTrialPlanResp();
                planResp.setStagePlanNo(stagePlan.getStagePlanNo());
                planResp.setStageNo(stagePlan.getStageNo());
                //原始待还金额,减免前的金额
                planResp.setTotalAmount(originPlanLeftAmount.get(stagePlan.getStagePlanNo()));
                //本次应还金额
                planResp.setAmount(stagePlan.getRepayAmount());
                planResp.setPrincipal(stagePlan.getLeftPrincipal());
                planResp.setFee(stagePlan.getLeftFee());
                planResp.setWarrantyFee(stagePlan.getLeftWarrantyFee());
                planResp.setLateFee(stagePlan.getLeftLateFee());
                planResp.setInterest(stagePlan.getLeftInterest());
                planResp.setEarlySettleFee(stagePlan.getLeftEarlySettleFee());
                planResp.setReduceAmount(0);
                planResp.setCouponReduceAmount(0);
                planResp.setAdjustAmountInfoBo(stagePlan.getAdjustAmountInfoBo());

                Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlan.getAdjustAmountInfoBo();
                if(adjustAmountInfoBo != null){
                    adjustAmountInfoBo.forEach(((componentsEnum, amountInfoBo) -> {
                        if(componentsEnum != ComponentsEnum.AMOUNT){
                            planResp.setReduceAmount(planResp.getReduceAmount() + amountInfoBo.getReduceValue());
                            planResp.setCouponReduceAmount(planResp.getCouponReduceAmount() + amountInfoBo.getRepayCouponDownValue());
                        }
                    }));
                }


                planRespList.add(planResp);
            });

            //待还总金额
            int totalAmount = 0;
            //实际应还总本金
            int repayPrincipal = 0;
            //实际应还总金额
            int repayAmount = 0;
            //实际应还总保费
            int repayWarrantyFee = 0;
            //实际应还提前结清手续费
            int repayEarlySettleFee = 0;
            //实际应该总利息
            int repayFee = 0;
            //优惠券减免金额
            int couponReduceAmount = 0;

            for (RepayTrialPlanResp planResp : planRespList){
                totalAmount += planResp.getTotalAmount();
                repayAmount += planResp.getAmount();
                repayPrincipal += planResp.getPrincipal();
                repayFee += planResp.getFee();
                repayWarrantyFee += planResp.getWarrantyFee();
                repayEarlySettleFee += planResp.getEarlySettleFee();
                couponReduceAmount += planResp.getCouponReduceAmount();
            }


            orderResp.setTotalAmount(totalAmount);
            orderResp.setRepayAmount(repayAmount);
            orderResp.setRepayTrialPlanRespList(planRespList);
            orderResp.setRepayPrincipal(repayPrincipal);
            orderResp.setRepayFee(repayFee);
            orderResp.setRepayWarrantyFee(repayWarrantyFee);
            orderResp.setRepayEarlySettleFee(repayEarlySettleFee);
            orderResp.setIsEarlySettle(order.getIsEarlySettle());
            orderResp.setCouponReduceAmount(couponReduceAmount);

            RepayTrialOrder originalOrder = originalOrderMap.get(order.getOrderNo());
            orderResp.setEarlySettleFeeRule(originalOrder.getEarlySettleFeeRule());
            orderResp.setBankEarlySettleInfo(originalOrder.getBankEarlySettleInfo());

            repayTrialOrderRespList.add(orderResp);
        });

        //分配溢缴款金额到订单上
        distributionOverPayAmount(overPayAmount, repayTrialOrderRespList);

        //提前结清减免、优惠券减免之后的应还金额
        int realRepayTotalAmount = repayTrialOrderRespList.stream().mapToInt(RepayTrialOrderResp::getRepayAmount).sum();
        //溢缴款使用金额
        int overRepayAmount = Math.min(realRepayTotalAmount, overPayAmount);
        //银行卡需要还款金额
        int cardRepayAmount = realRepayTotalAmount - overRepayAmount;

        RepaySplitDetail detail = new RepaySplitDetail();
        detail.setRealRepayAmount(cardRepayAmount);
        detail.setOverRepayAmount(overRepayAmount);
        detail.setCoupon(coupon);
        detail.setCouponDownAmount(couponDownAmount);

        detail.setRepayTrialOrderResps(repayTrialOrderRespList);

        return detail;
    }

    /**
     * 分配溢缴款金额到订单上,并计算银行卡支付金额
     * @param overPayAmount 溢缴款金额
     * @param repayTrialOrderRespList 订单
     */
    private void distributionOverPayAmount(int overPayAmount, List<RepayTrialOrderResp> repayTrialOrderRespList) {

        for (RepayTrialOrderResp orderResp : repayTrialOrderRespList) {
            int overRepayAmount = Math.min(orderResp.getRepayAmount(), overPayAmount);
            orderResp.setOverRepayAmount(overRepayAmount);
            orderResp.setCardRepayAmount(orderResp.getRepayAmount() - overRepayAmount);

            overPayAmount -= overRepayAmount;
        }
    }


    /**
     * 优惠券使用计算
     * @param repayTrialList 订单信息，引用传递，内部修改
     * @param coupon
     * @return 使用优惠券总金额
     */
    public static int couponTrialResult(List<RepayTrialOrderBo> repayTrialList, DiscountCoupon coupon, boolean checkRepayAmount){
        if(coupon == null || coupon.getLeftValue() == 0){
            return 0;
        }

        //优惠券类型校验
        CouponTypeEnum couponType = coupon.getCouponTypeEnum();
        if(couponType != CouponTypeEnum.REPAY_INTEREST && couponType != CouponTypeEnum.REPAY_INTEREST_DISCOUNT){
            throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "优惠券类型有误");
        }

        if(couponType == CouponTypeEnum.REPAY_INTEREST){
            //利息直减券
            int couponValue = coupon.getLeftValue();
            //使用优惠券逻辑处理
            for (RepayTrialOrderBo repayTrialOrder : repayTrialList){

                List<ComponentsEnum> componentsEnumList = getOrderComponentsEnums(repayTrialOrder);

                for (RepayTrialPlanBo repayTrialPlan : repayTrialOrder.getRepayTrialPlanBoList()){
                    if(couponValue == 0){
                        return coupon.getLeftValue();
                    }
                    int usedAmount = interestUsedAmount(repayTrialPlan, couponValue, componentsEnumList, checkRepayAmount);

                    if(usedAmount > 0) {
                        //分期剩余应还金额
                        repayTrialPlan.setAmount(repayTrialPlan.getAmount() - usedAmount);
                        repayTrialPlan.setLeftAmount(repayTrialPlan.getLeftAmount() - usedAmount);
                        couponValue -= usedAmount;
                        //本次分期还款优惠券减免金额
                        int repayReduceAmount = Math.min(usedAmount, repayTrialPlan.getRepayAmount());
                        //本次分期实际需还金额
                        repayTrialPlan.setRepayAmount(repayTrialPlan.getRepayAmount() - repayReduceAmount);
                        repayTrialPlan.setLeftAmountChanged(true);
                    }
                }
            }

            return coupon.getLeftValue() - couponValue;
        }else {
            //利息折扣券,折扣利率，7折传的是70
            int couponValue = coupon.getValue();
            //折扣券剩余最大可使用金额
            int couponLeftValue = coupon.getLeftValue();

            int useTotalAmount = 0;

            for (RepayTrialOrderBo repayTrialOrder : repayTrialList){

                List<ComponentsEnum> componentsEnumList = getOrderComponentsEnums(repayTrialOrder);

                for (RepayTrialPlanBo repayTrialPlan : repayTrialOrder.getRepayTrialPlanBoList()) {

                    int usedAmount = interestDistinctAmount(repayTrialPlan, couponValue, couponLeftValue, componentsEnumList, checkRepayAmount);

                    if(usedAmount > 0){
                        useTotalAmount += usedAmount;
                        couponLeftValue -= usedAmount;

                        //分期剩余应还金额
                        repayTrialPlan.setAmount(repayTrialPlan.getAmount() - usedAmount);
                        repayTrialPlan.setLeftAmount(repayTrialPlan.getLeftAmount() - usedAmount);

                        //本次分期还款优惠券减免金额
                        int repayReduceAmount = Math.min(usedAmount, repayTrialPlan.getRepayAmount());
                        //本次分期实际需还金额
                        repayTrialPlan.setRepayAmount(repayTrialPlan.getRepayAmount() - repayReduceAmount);
                        repayTrialPlan.setLeftAmountChanged(true);
                    }
                }
            }

            return useTotalAmount;
        }
    }

    /**
     * 优惠券调减成分
     */
    private static List<ComponentsEnum> getOrderComponentsEnums(RepayTrialOrderBo repayTrialOrder) {
        RepayTrialConfigs configs = repayTrialOrder.getRepayTrialConfigs();
        List<ComponentsEnum> componentsEnumList = Lists.newArrayList();
        if(configs == null || CollectionUtils.isEmpty(configs.getAllowCouponComponents())){
            //默认优惠券只调保费和手续费
            componentsEnumList.add(ComponentsEnum.WARRANTY_FEE);
            componentsEnumList.add(ComponentsEnum.FEE);
        }else {
            componentsEnumList = configs.getAllowCouponComponents();
        }
        return componentsEnumList;
    }

    private static int interestUsedAmount(RepayTrialPlanBo repayTrialPlan, int couponValue, List<ComponentsEnum> componentsEnumList, boolean checkRepayAmount){

        int usedAmount = 0;

        for (ComponentsEnum componentsEnum : componentsEnumList){
            if(couponValue == 0){
                return usedAmount;
            }

            //试算时校验还款分配到分期金额，入账不校验
            Map<ComponentsEnum, Integer> componentRepayValue = repayTrialPlan.getComponentRepayValue();
            if(checkRepayAmount && componentRepayValue == null){
                return usedAmount;
            }

            switch (componentsEnum){
                case FEE:
                    //优惠券可使用金额
                    int amount = Math.min(couponValue, repayTrialPlan.getLeftFee());

                    if(checkRepayAmount){
                        //本次还手续费金额
                        int repayAmount = ObjectUtils.defaultIfNull(componentRepayValue.get(componentsEnum), 0);
                        amount = Math.min(amount, repayAmount);
                    }

                    usedAmount += amount;
                    couponValue -= amount;
                    repayTrialPlan.setFee(repayTrialPlan.getFee() - amount);
                    repayTrialPlan.setLeftFee(repayTrialPlan.getLeftFee() - amount);
                    adjustAmountInfo(repayTrialPlan, componentsEnum, amount, 0, 0);
                    break;
                case WARRANTY_FEE:
                    amount = Math.min(couponValue, repayTrialPlan.getLeftWarrantyFee());

                    if(checkRepayAmount){
                        //本次还保费金额
                        int repayAmount = ObjectUtils.defaultIfNull(componentRepayValue.get(componentsEnum), 0);
                        amount = Math.min(amount, repayAmount);
                    }
                    usedAmount += amount;
                    couponValue -= amount;
                    repayTrialPlan.setWarrantyFee(repayTrialPlan.getWarrantyFee() - amount);
                    repayTrialPlan.setLeftWarrantyFee(repayTrialPlan.getLeftWarrantyFee() - amount);
                    adjustAmountInfo(repayTrialPlan, componentsEnum, amount, 0, 0);
                    break;
                default:
            }
        }

        return usedAmount;
    }

    private static int interestDistinctAmount(RepayTrialPlanBo repayTrialPlan, int couponValue, int couponLeftValue, List<ComponentsEnum> componentsEnumList, boolean checkRepayAmount){
        int usedAmount = 0;

        BigDecimal couponDistinctValue = new BigDecimal(couponValue);

        for (ComponentsEnum componentsEnum : componentsEnumList){
            //试算时校验还款分配到分期金额，入账不校验
            Map<ComponentsEnum, Integer> componentRepayValue = repayTrialPlan.getComponentRepayValue();
            if(checkRepayAmount && componentRepayValue == null){
                return usedAmount;
            }

            if(couponLeftValue == 0){
                return usedAmount;
            }

            switch (componentsEnum){
                case FEE:
                    int baseFee = repayTrialPlan.getLeftFee();
                    if(checkRepayAmount){
                        //本次还手续费金额
                        baseFee = ObjectUtils.defaultIfNull(componentRepayValue.get(componentsEnum), 0);
                    }

                    BigDecimal leftAmount = new BigDecimal(baseFee).multiply(couponDistinctValue)
                            .divide(new BigDecimal(100), 0, BigDecimal.ROUND_HALF_UP);
                    //按折扣算减免的金额
                    int distinctValue = baseFee - leftAmount.intValue();
                    //本次实际可以减免的金额
                    int couponDownAmount = Math.min(distinctValue, couponLeftValue);

                    //使用金额增加
                    usedAmount += couponDownAmount;
                    //优惠券剩余可用金额减少
                    couponLeftValue -= couponDownAmount;

                    repayTrialPlan.setFee(repayTrialPlan.getFee() - couponDownAmount);
                    repayTrialPlan.setLeftFee(repayTrialPlan.getLeftFee() - couponDownAmount);
                    adjustAmountInfo(repayTrialPlan, componentsEnum, couponDownAmount, 0, 0);
                    break;
                case WARRANTY_FEE:
                    int baseWarrantyFee = repayTrialPlan.getLeftWarrantyFee();
                    if(checkRepayAmount){
                        //本次还手续费金额
                        baseWarrantyFee = ObjectUtils.defaultIfNull(componentRepayValue.get(componentsEnum), 0);
                    }
                    leftAmount = new BigDecimal(baseWarrantyFee).multiply(couponDistinctValue)
                            .divide(new BigDecimal(100), 0, BigDecimal.ROUND_HALF_UP);

                    //按折扣算减免的金额
                    distinctValue = baseWarrantyFee - leftAmount.intValue();
                    //本次实际可以减免的金额
                    couponDownAmount = Math.min(distinctValue, couponLeftValue);

                    //使用金额增加
                    usedAmount += couponDownAmount;
                    //优惠券剩余可用金额减少
                    couponLeftValue -= couponDownAmount;

                    repayTrialPlan.setWarrantyFee(repayTrialPlan.getWarrantyFee() - couponDownAmount);
                    repayTrialPlan.setLeftWarrantyFee(repayTrialPlan.getLeftWarrantyFee() - couponDownAmount);
                    adjustAmountInfo(repayTrialPlan, componentsEnum, couponDownAmount, 0, 0);
                    break;
                default:
            }
        }

        return usedAmount;
    }

    /**
     * 构造分期成分变动明细
     * @param repayTrialPlanBo
     * @param componentsEnum
     * @param couponDownValue 优惠券调减金额
     * @param reduceValue   调减金额
     */
    public static void adjustAmountInfo(RepayTrialPlanBo repayTrialPlanBo, ComponentsEnum componentsEnum, int couponDownValue, int reduceValue, int repayAmount){
        if(repayTrialPlanBo.getAdjustAmountInfoBo() == null){
            repayTrialPlanBo.setAdjustAmountInfoBo(new HashMap<>());
        }

        AdjustAmountInfoBo adjustAmountInfoBo = buildAdjustAmountInfo(repayTrialPlanBo.getAdjustAmountInfoBo().get(componentsEnum), couponDownValue, reduceValue, repayAmount);

        repayTrialPlanBo.getAdjustAmountInfoBo().put(componentsEnum, adjustAmountInfoBo);
    }

    //构造成分变动明细
    public static AdjustAmountInfoBo buildAdjustAmountInfo(AdjustAmountInfoBo adjustAmountInfo, int couponDownValue
            , int reduceValue, int repayAmount) {

        if(adjustAmountInfo == null){
            adjustAmountInfo = new AdjustAmountInfoBo();
        }

        AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
        adjustAmountInfoBo.setPreValue(adjustAmountInfo.getPreValue());
        adjustAmountInfoBo.setPostValue(adjustAmountInfo.getPostValue() - couponDownValue - reduceValue);
        adjustAmountInfoBo.setChangeValue(adjustAmountInfoBo.getPostValue() - adjustAmountInfoBo.getPreValue());

        adjustAmountInfoBo.setPreLeftValue(adjustAmountInfo.getPreLeftValue());
        adjustAmountInfoBo.setPostLeftValue(adjustAmountInfo.getPostLeftValue() - couponDownValue - reduceValue - repayAmount);
        adjustAmountInfoBo.setChangeLeftValue(adjustAmountInfoBo.getPostLeftValue() - adjustAmountInfoBo.getPreLeftValue());

        adjustAmountInfoBo.setRepayCouponDownValue(adjustAmountInfo.getRepayCouponDownValue() + couponDownValue);
        adjustAmountInfoBo.setReduceValue(adjustAmountInfo.getReduceValue() + reduceValue);
        adjustAmountInfoBo.setRepayValue(adjustAmountInfo.getRepayValue() + repayAmount);

        //用本次调整后的金额赋值给原始成分，作为下一次入账的初始原始值
        adjustAmountInfo.setPreValue(adjustAmountInfoBo.getPostValue());
        adjustAmountInfo.setPostValue(adjustAmountInfoBo.getPostValue());
        adjustAmountInfo.setPreLeftValue(adjustAmountInfoBo.getPostLeftValue());
        adjustAmountInfo.setPostLeftValue(adjustAmountInfoBo.getPostLeftValue());
        return adjustAmountInfoBo;
    }

    public static List<RepayTrialOrderBo> transformBo(List<RepayTrialOrder> repayTrialOrderList, boolean isBill){
        //参数转换，不修改入参
        List<RepayTrialOrderBo> repayTrialOrders = Lists.newArrayList();

//        if(!isBill){
//            //非账期制
//            repayTrialOrderList.forEach(order -> {
//
//                RepayTrialOrderBo repayTrialOrder = new RepayTrialOrderBo();
//                BeanUtils.copyProperties(order, repayTrialOrder);
//
//                List<RepayTrialPlanBo> planList = Lists.newArrayList();
//                order.getRepayStagePlans().forEach(stagePlan -> {
//                    RepayTrialPlanBo trialPlan = BeanCopyUtil.depthCopy(stagePlan, RepayTrialPlanBo.class);
//
//                    //成分明细
//                    Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = buildPlanComponents(trialPlan);
//                    trialPlan.setAdjustAmountInfoBo(adjustAmountInfoBo);
//
//                    planList.add(trialPlan);
//                });
//
//                repayTrialOrder.setRepayTrialPlanBoList(planList);
//                repayTrialOrders.add(repayTrialOrder);
//
//            });
//
//            return repayTrialOrders;
//        }

        //账期制(还享花)按分期还款日排序
        repayTrialOrderList.forEach(order -> {

            order.getRepayStagePlans().forEach(stagePlan -> {
                RepayTrialPlanBo trialPlan = BeanCopyUtil.depthCopy(stagePlan, RepayTrialPlanBo.class);
                //成分明细
                Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = buildPlanComponents(trialPlan);
                trialPlan.setAdjustAmountInfoBo(adjustAmountInfoBo);
                List<RepayTrialPlanBo> planList = Lists.newArrayList();
                planList.add(trialPlan);

                RepayTrialOrderBo repayTrialOrder = new RepayTrialOrderBo();
                BeanUtils.copyProperties(order, repayTrialOrder);
                repayTrialOrder.setRepayTrialPlanBoList(planList);
                repayTrialOrder.setStagePlanNo(stagePlan.getStagePlanNo());
                repayTrialOrder.setRepaymentDate(stagePlan.getRepaymentDate());
                repayTrialOrders.add(repayTrialOrder);
            });

        });

        return repayTrialOrders.stream().sorted(Comparator.comparing(RepayTrialOrderBo::getRepaymentDate).thenComparing(RepayTrialOrderBo::getStagePlanNo)).collect(Collectors.toList());
    }

    private static Map<ComponentsEnum, AdjustAmountInfoBo> buildPlanComponents(RepayTrialPlanBo planBo){
        Map<ComponentsEnum, AdjustAmountInfoBo> map = Maps.newHashMap();

        ComponentsEnum[] componentsEnumList = ComponentsEnum.values();
        for (ComponentsEnum componentsEnum : componentsEnumList){
            if(componentsEnum == ComponentsEnum.MERCHANT_FEE){
                continue;
            }

            int amount = getComponentAmount(planBo, componentsEnum);
            int leftAmount = getComponentLeftAmount(planBo, componentsEnum);

            AdjustAmountInfoBo infoBo = new AdjustAmountInfoBo();
            infoBo.setPreValue(amount);
            infoBo.setPostValue(amount);
            infoBo.setPreLeftValue(leftAmount);
            infoBo.setPostLeftValue(leftAmount);
            map.put(componentsEnum, infoBo);
        }



        return map;
    }

    /**
     * 入账试算
     * @param incomeTrialReq
     * @return
     */
    public IncomeTrialResp incomeTrial(IncomeTrialReq incomeTrialReq){

        Map<String, RepayTrialOrder> originalOrderMap = incomeTrialReq.getRepayStageOrders().stream().
                collect(Collectors.toMap(RepayTrialOrder::getOrderNo, order -> order, (key1, key2) -> key2));

        IncomeTrialService incomeTrialService = incomeTrialMethodFactory.getIncomeTrialService(incomeTrialReq.getIncomeTypeEnum());
        List<IncomeDetailByDeduct> incomeDetailByDeducts = incomeTrialService.incomeTrial(incomeTrialReq, originalOrderMap);

        validDeductIncomeAmount(incomeTrialReq.getIncomeTrialByDeducts(), incomeDetailByDeducts);
        return buildIncomeResp(incomeTrialReq, incomeDetailByDeducts, originalOrderMap);
    }

    private void validDeductIncomeAmount(List<IncomeTrialByDeduct> deducts,  List<IncomeDetailByDeduct> detail){
        Map<String, IncomeDetailByDeduct> detailMap = detail.stream()
                .collect(Collectors.toMap(IncomeDetailByDeduct::getIncomeSerial, incomeDetail -> incomeDetail, (key1, key2) -> key2));

        deducts.forEach(deduct -> {
            //扣款单扣款金额
            int deductAmount = deduct.getRepayAmount();

            IncomeDetailByDeduct incomeDetail = detailMap.get(deduct.getIncomeSerial());
            if(incomeDetail == null){
                LogMonitorUtils.logMonitor(LogMonitorKeyEnum.INCOME_TRIAL_DEDUCT_AMOUNT_MUCH, String.format("扣款金额大于入账所需金额,incomeSerial:%s", deduct.getIncomeSerial()));
            }else {
                //实际入账金额
                int realIncomeAmount = incomeDetail.getIncomeOrderTrials()
                        .stream()
                        .mapToInt(IncomeOrderTrial::getRepayAmount)
                        .sum();
                if(deductAmount > realIncomeAmount) {
                    LogMonitorUtils.logMonitor(LogMonitorKeyEnum.INCOME_TRIAL_DEDUCT_AMOUNT_MUCH, String.format("扣款金额大于入账所需金额,incomeSerial:%s", deduct.getIncomeSerial()));
                }
            }

        });
    }


    private IncomeTrialResp buildIncomeResp(IncomeTrialReq incomeTrialReq, List<IncomeDetailByDeduct> incomeDetailByDeducts, Map<String, RepayTrialOrder> originalOrderMap) {
        List<PayOffOrderBo> payOffOrderBoList = Lists.newArrayList();
        List<PayOffPlanBo> payOffPlanBoList = Lists.newArrayList();

        incomeDetailByDeducts.forEach(incomeDetailByDeduct -> {
            List<IncomeOrderTrial> incomeOrderTrials = incomeDetailByDeduct.getIncomeOrderTrials();
            incomeOrderTrials.forEach(orderTrial -> {
                if(orderTrial.getLeftAmount() == 0){
                    PayOffOrderBo payOffOrderBo = new PayOffOrderBo();
                    payOffOrderBo.setOrderNo(orderTrial.getOrderNo());
                    RepayTrialOrder inputOrder = originalOrderMap.get(orderTrial.getOrderNo());
                    List<String> planNos = Lists.newArrayList();

                    if(CollectionUtils.isNotEmpty(inputOrder.getOriginalStagePlans())){
                        planNos = inputOrder.getOriginalStagePlans().stream().map(OrdersInfo.PlanInfo::getStagePlanNo).collect(Collectors.toList());
                    }

                    payOffOrderBo.setStagePlanNos(planNos);
                    payOffOrderBoList.add(payOffOrderBo);
                }

                List<String> planNoList = orderTrial.getIncomePlanTrial().stream().filter(incomePlanTrial -> incomePlanTrial.getLeftAmount() == 0)
                        .map(IncomePlanTrial::getStagePlanNo).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(planNoList)){
                    planNoList.forEach(planNo -> {
                        PayOffPlanBo payOffPlanBo = new PayOffPlanBo();
                        payOffPlanBo.setStagePlanNo(planNo);
                        payOffPlanBoList.add(payOffPlanBo);
                    });
                }
            });
        });

        return IncomeTrialResp.builder()
                .repayDate(incomeTrialReq.getRepayDate())
                .incomeDetailByDeducts(incomeDetailByDeducts)
                .payOffOrderBoList(payOffOrderBoList)
                .payOffStagePlanNoList(payOffPlanBoList)
                .build();
    }


    public static Integer getComponentLeftAmount(RepayTrialPlanBo planInfoBo, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case PRINCIPAL:
                return planInfoBo.getLeftPrincipal();
            case FEE:
                return planInfoBo.getLeftFee();
            case WARRANTY_FEE:
                return planInfoBo.getLeftWarrantyFee();
            case INTEREST:
                return planInfoBo.getLeftInterest();
            case LATE_FEE:
                return planInfoBo.getLeftLateFee();
            case EARLY_SETTLE_FEE:
                return planInfoBo.getLeftEarlySettleFee();
            case AMOUNT:
                return planInfoBo.getLeftAmount();
            default:
                return 0;
        }
    }

    private static Integer getComponentAmount(RepayTrialPlanBo planInfoBo, ComponentsEnum componentsEnum) {
        switch (componentsEnum) {
            case PRINCIPAL:
                return planInfoBo.getPrincipal();
            case FEE:
                return planInfoBo.getFee();
            case WARRANTY_FEE:
                return planInfoBo.getWarrantyFee();
            case INTEREST:
                return planInfoBo.getInterest();
            case LATE_FEE:
                return planInfoBo.getLateFee();
            case EARLY_SETTLE_FEE:
                return planInfoBo.getEarlySettleFee();
            case AMOUNT:
                return planInfoBo.getAmount();
            default:
                return 0;
        }
    }

    public void buildContext(BaseRepayBizFlowContextV4 repayBizFlowContext, List<OrderInfoBo> origOrderBos, Integer repayAmt, List<TrialDeduct> trialDeducts, TrialTypeEnum trialType, OverPay overPay) {
        Map<String, List<String>> allRepayNo = origOrderBos.stream().collect(Collectors.toMap(OrderInfoBo::getOrderNo, OrderInfoBo::getRepayStagePlanNos));
        TrialModeEnum trialModeEnum = getTrialModeEnum(repayBizFlowContext.getExtraInfo());
        repayBizFlowContext.setAllRepayNoMap(allRepayNo);
        Map<String, List<NegotiateRepaymentStagePlan>> negatePlanMap = origOrderBos.stream()
                .filter(orderInfoBo -> CollectionUtils.isNotEmpty(orderInfoBo.getNegotiateRepaymentStagePlanList()))
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, OrderInfoBo::getNegotiateRepaymentStagePlanList));
        repayBizFlowContext.setNegatePlanMap(negatePlanMap);
        // 订单、分期维度还款模式计算及分组
        Map<RepaySceneEnum, List<OrderInfoBo>> repayOrderInfoByScene = orderInfoService.getRepayOrderInfoByScene(origOrderBos, repayBizFlowContext.getRepayDate(), trialModeEnum);
        repayBizFlowContext.setOrderInfoMapByScene(repayOrderInfoByScene);
        //未传入试算单时，内部构造试算单
        List<TrialDeductBo> trialDeductBos = deductService.buildTrialDeduct(origOrderBos, trialDeducts, repayAmt, trialType, overPay);
        repayBizFlowContext.setTrialDeducts(trialDeductBos);
        repayBizFlowContext.setInitTrialDeducts(BeanCopyUtil.listDepthCopy(trialDeductBos,TrialDeductBo.class));
        int repayAmount = ObjectUtils.defaultIfNull(repayAmt,trialDeductBos.stream().mapToInt(TrialDeductBo::getTrialAmount).sum());
        repayBizFlowContext.setRepayAmount(repayAmount);
        repayBizFlowContext.setInitRepayAmount(repayAmount);
    }

    public void orderInfoCalcByScene(BaseRepayBizFlowContextV4 contextV4, String trialScene, TrialTypeEnum trialType, JSONObject extraInfo) {
        List<OrderInfoBo> orderList = contextV4.getThisRepayOrders();
        Date repayDate = contextV4.getRepayDate();

        TrialModeEnum trialMode = getTrialModeEnum(extraInfo);
        orderList.forEach(orderBo -> {
            // 还款模式赋值
            OrderInfoService.buildRepayTxnModel(orderBo, contextV4.getRepayDate());
            /******************************************************************************************************************************************************************/
            // 资方维度灰度
            /*
             海尔、平安、分润、新网、南京灵活还款 不切换
             兴业切新流程（全回灌）
             稠州、振兴等切新流程，且不再调用/repayTrial,入账时根据扣款类型反推资方金额
             */
            // 新流程按还款场景传递hold账标及回灌明细
            OrderExtInfoByScene orderExtInfoByScene = orderBo.getRepaySceneExtInfoMap() != null ? orderBo.getRepaySceneExtInfoMap().get(contextV4.getThisRepaySceneEnum()) : null;
            // hold账标识
            orderBo.setFundTag(orderInfoService.getFundTag(orderExtInfoByScene != null ? orderExtInfoByScene.getFundTag() : null, orderBo.getOrigFundTag()));
            orderBo.setOrigBankRepayPlans(orderExtInfoByScene != null && CollectionUtils.isNotEmpty(orderExtInfoByScene.getBankRepayPlans()) ? orderExtInfoByScene.getBankRepayPlans() : orderBo.getOrigBankRepayPlans());
            if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
                // 入账额外处理
                incomeExtraDeal(contextV4, orderBo);
            }
            boolean isGray = orderInfoService.trialAndIncomeConfigGray(orderBo.getUid(), orderBo.getAssetId());
            // 灰度控制读取账务车间
            if (isGray) {
                orderInfoService.orderInfoEnhanceNew(contextV4, orderBo, trialScene, trialMode);
            } else {
                /*
                分润资方、新网老包、海尔消金、平安消金、兴业老包等，继续使用现有入账逻辑
                 */
                orderInfoService.orderInfoEnhance(orderBo, contextV4.getRepayAmount(), trialMode, repayDate, trialScene, trialType);
            }
            /******************************************************************************************************************************************************************/
        });
    }

    private static TrialModeEnum getTrialModeEnum(JSONObject extraInfo) {
        TrialModeEnum trialMode;
        if (extraInfo != null && extraInfo.containsKey(Constants.TRIAL_MODE)) {
            trialMode = TrialModeEnum.getTrialModeEnum(extraInfo.getString(Constants.TRIAL_MODE));
        } else {
            trialMode = null;
        }
        return trialMode;
    }

    /**
     * 入账成分及结清判断规则补充
     * 【待所有还款全部改为纵向入账后，本方法可直接去除】
     *
     * 1. 稠州、浙商等资方扣本息（扣资方应扣金额）的订单，试算阶段不再调用资方试算(/repayTrial)
     * 2. 结清判断规则配置废弃
     *
     * 兼容逻辑：
     * 1. 根据扣款方式反推资方应收金额，模拟之前调/repayTrial接口响应（后续改造hengine时，可以重构废弃）
     * 2. 扣款方式为 资方扣资方应收金额：默认本息结清当结清处理；资方扣对客24总金额：默认本息保1结清按结清处理
     * 3. 【振兴、浙商等场景（资方扣资方应收金额，资方本、息、罚），需纵向入账全部成分，会再后续方法中将入账成分再补偿为全部】
     *
     * @param contextV4
     * @param orderBo
     */
    private void incomeExtraDeal(BaseRepayBizFlowContextV4 contextV4, OrderInfoBo orderBo) {
        Map<String, String> incomeTypeByDeductMap = configs.getIncomeConfig().getIncomeTypeByDeductMap();
        // 获取拆扣场景中，资方扣款单
        OrderConfigsBo repayTrialOrderConfigs = orderBo.getRepayTrialOrderConfigs();
        // 灰度内不再区分扣款方式，客账资账各自入账
        EarlySettleJudgeTypeEnum earlySettleJudgeTypeEnum = null;
        List<TrialDeductBo> fundPriAndFeeDeducts = getTrialDeductBos(contextV4.getTrialDeducts(), incomeTypeByDeductMap, CustomerIncomeConfig.IncomeType.FUND_PRINCIPAL_AND_FEE);
        if (CollectionUtils.isNotEmpty(fundPriAndFeeDeducts)) {
            if (fundPriAndFeeDeducts.size() > 1) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_FUND_PRINCIPAL_AND_FEE_NO_UNIQUE_ERR);
            }
            /**
             * 全部还款标识，提前结清时使用
             * 当前判断逻辑：
             * 提前结清场景下，存在`资方扣资方应收`类扣款单，则记录为true（后续可能交由repayengine传递）
             *
             * 背景：客账资账成分解耦后，由于试算尾差问题，两边提前结清本息金额可能会存在差异
             * 若：数禾试算本息 > 资方试算本息
             * 且：资方扣成功我方扣失败
             * 业务诉求：此时资账已结清，故客账需要按提前结清固定金额并入账；
             * 问题：扣款金额不能覆盖数禾本息，若继续使用当前配置：earlySettleJudgeTypeEnum中`本息结清按提前结清处理`，客账会将此次还款判断为部分还款，按提前还多期全收入账
             *
             * 后续全量场景改造后，earlySettleJudgeTypeEnum配置可废弃
             *
             */
            repayTrialOrderConfigs.setSettle(true);
            /**
             * 灰度外订单继续区分`资方扣资方应收`分支，灰度内改走纵向入账
             */
            boolean flag = orderInfoService.isGray(orderBo,contextV4.getTrialDeducts());
            if (!flag) {
                // 资方扣资方应收金额场景处理，以资方扣款成功金额回灌客账本息
                fundDeductFundAmt(contextV4, orderBo, fundPriAndFeeDeducts, repayTrialOrderConfigs);
            }
            earlySettleJudgeTypeEnum = EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE;
        }
        // 资方扣本息保1
        List<TrialDeductBo> customerInDeducts = getTrialDeductBos(contextV4.getTrialDeducts(), incomeTypeByDeductMap, CustomerIncomeConfig.IncomeType.CUSTOMER_PRINCIPAL_AND_FEE_WARRANTY_IN);
        if (CollectionUtils.isNotEmpty(customerInDeducts)) {
            customerInDeducts.forEach(e -> {
                e.setTrialComponents(Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE, ComponentsEnum.WARRANTY_FEE));
                e.setTrialSubComponents(Lists.newArrayList(SubComponentsEnum.WARRANTY_FEE_IN));
            });
            earlySettleJudgeTypeEnum = EarlySettleJudgeTypeEnum.PRINCIPAL_AND_FEE_AND_WARRANTY_IN_SETTLE;
        }
        if (earlySettleJudgeTypeEnum != null && earlySettleJudgeTypeEnum != repayTrialOrderConfigs.getEarlySettleJudgeTypeEnum()) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_SETTLE_JUDGE_TYPE_CHANGE, LogMonitorBo.builder()
                    .bank(orderBo.getBank()).productCd(orderBo.getProductCd()).assetId(orderBo.getAssetId())
                    .ext(String.format("结清规则判断不一致，旧：%s,新：%s", repayTrialOrderConfigs.getEarlySettleJudgeTypeEnum(), earlySettleJudgeTypeEnum))
                    .build());
        }
        repayTrialOrderConfigs.setEarlySettleJudgeTypeEnum(earlySettleJudgeTypeEnum);
    }

    /**
     * 两笔扣且资方扣资方金额场景
     *
     * @param contextV4
     * @param orderBo
     * @param fundPriAndFeeDeducts
     * @param repayTrialOrderConfigs
     */
    private static void fundDeductFundAmt(BaseRepayBizFlowContextV4 contextV4, OrderInfoBo orderBo, List<TrialDeductBo> fundPriAndFeeDeducts, OrderConfigsBo repayTrialOrderConfigs) {
        fundPriAndFeeDeducts.forEach(e -> {
            e.setTrialComponents(Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE));
            e.setTrialSubComponents(null);
        });
        // 只有提前结清需要模拟资方试算金额
        if (RepaySceneEnum.EARLY_SETTLE == contextV4.getThisRepaySceneEnum()) {
            // 模拟/repayTrial响应
            BankEarlySettleInfo bankEarlySettleInfo = buildBankEarlySettleInfo(orderBo, fundPriAndFeeDeducts);
            repayTrialOrderConfigs.setBankEarlySettleInfo(bankEarlySettleInfo);
        }
    }

    /**
     * 筛选指定扣款单
     * @param trialDeducts  本次扣款单
     * @param incomeTypeByDeductMap 扣款类型配置
     * @param fundPrincipalAndFee   筛选的入账方式
     * @return  指定扣款单
     */
    public static List<TrialDeductBo> getTrialDeductBos(List<TrialDeductBo> trialDeducts, Map<String, String> incomeTypeByDeductMap, CustomerIncomeConfig.IncomeType fundPrincipalAndFee) {
        return trialDeducts.stream()
                .filter(trialDeductBo -> incomeTypeByDeductMap.containsKey(trialDeductBo.getDeductType()))
                .filter(e -> fundPrincipalAndFee.name().equals(incomeTypeByDeductMap.get(e.getDeductType())))
                .collect(Collectors.toList());
    }

    /**
     * 模拟稠州、浙商等资方
     * @param orderInfoBo
     * @param fundPriAndFeeDeducts
     * @return
     */
    private static BankEarlySettleInfo buildBankEarlySettleInfo(OrderInfoBo orderInfoBo, List<TrialDeductBo> fundPriAndFeeDeducts) {
        // 后续拆扣场景若支持多订单同时提前结清入账，需重构，现状无法拿到每个订单资方实际应扣金额
        int allRepayAmt = fundPriAndFeeDeducts.stream().mapToInt(TrialDeductBo::getTrialAmount).sum();
        int allLeftPrincipal = orderInfoBo.getRepayStagePlanList().stream().mapToInt(plan -> plan.getComponentAmountMap().get(ComponentsEnum.PRINCIPAL).getLeftAmount()).sum();
        return BankEarlySettleInfo.builder().bankEarlySettle(true).bankAdjustedComponents(ImmutableMap.of(
                ComponentsEnum.FEE, allRepayAmt - allLeftPrincipal,
                ComponentsEnum.AMOUNT, allRepayAmt)
        ).build();
    }

    public void checkParam(TrialTypeEnum trialType, List<TrialDeduct> trialDeducts, Integer repayAmount, String trialScene, List<RepaymentOrderV3> orderList) {
        if (trialType == TrialTypeEnum.BY_AMOUNT && repayAmount == null) {
            throw new IllegalArgumentException("根据还款金额试算需传入还款金额或还款单");
        }
        if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
            if (TrialTypeEnum.BY_AMOUNT != trialType) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_INCOME_ONLY_BY_AMOUNT);
            }
            if (CollectionUtils.isEmpty(trialDeducts)) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_INCOME_DEDUCT_BILL_DROP);
            } else {
                int allAmt = trialDeducts.stream().mapToInt(TrialDeduct::getTrialAmount).sum();
                if (allAmt != repayAmount) {
                    logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_DEDUCT_AMT_ERR);
                }
            }
        }
        if (CollectionUtils.isNotEmpty(orderList)) {
            // 增加还款分期不连续校验
            orderList.forEach(orderInfo->{
                if (CollectionUtils.isNotEmpty(orderInfo.getRepayStagePlanList())) {
                    List<Integer> repayStageNos = orderInfo.getRepayStagePlanList().stream().map(RepaymentStagePlanV3::getStageNo).collect(Collectors.toList());
                    int minStage = repayStageNos.stream().min(Integer::compareTo).orElseThrow(CjjClientException::new);
                    int maxStage = repayStageNos.stream().max(Integer::compareTo).orElseThrow(CjjClientException::new);
                    if (maxStage - minStage + 1 != repayStageNos.size()) {
                        logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_PLAN_NO_CONTINUOUS, String.format("order:%s，本次还款分期不连续，还款分期号:%s", orderInfo.getOrderNo(), repayStageNos));
                    }
                }
            });
        }
    }
}
