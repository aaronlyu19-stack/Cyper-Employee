package cn.caijiajia.feecalculator.service.v3.repaytrial;

import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bo.*;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleFactory;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.DeductDistributionService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialFactory;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2020-12-01 14:46
 */
@Slf4j
@Service
@Deprecated
public class RepayTrialV3Service {

    @Autowired
    private OrderService orderService;

    @Autowired
    private RepayCouponService repayCouponService;

    @Autowired
    private EarlySettleFactory earlySettleFactory;

    @Autowired
    private RepayTrialFactory repayTrialFactory;


    /**
     * 订单制试算
     *
     * @param repaymentTrialReqV3
     * @return
     */
    public RepaymentTrialRespV3 orderRepaymentTrial(RepaymentTrialReqV3 repaymentTrialReqV3) {
        RepaymentTrialBo repaymentTrialBo = BeanCopyUtil.depthCopy(repaymentTrialReqV3, RepaymentTrialBo.class);
        //还款时间转换为日期
        Date repayDay = new DateTime(repaymentTrialBo.getRepayDate()).withTimeAtStartOfDay().toDate();
        repaymentTrialBo.setRepayDate(repayDay);
        //查询订单信息
        List<OrderBo> orderList = orderService.queryOrderInfoByOrder(repaymentTrialBo.getOrderList(), repaymentTrialBo.getRepayDate(), repaymentTrialBo.getRepayTrialConfigsMap());
        repaymentTrialBo.setOrderList(orderList);
        //未传入试算单时，内部构造试算单
        buildTrialDeduct(repaymentTrialBo);
        return repayTrial(repaymentTrialBo, false, null);
    }

    /**
     * 账单制试算
     *
     * @param billRepaymentTrialReq
     * @return
     */
    @Deprecated
    public BillRepaymentTrialResp billRepaymentTrial(BillRepaymentTrialReq billRepaymentTrialReq) {
        RepaymentTrialBo repaymentTrialBo = BeanCopyUtil.depthCopy(billRepaymentTrialReq, RepaymentTrialBo.class);
        //还款时间转换为日期
        Date repayDay = new DateTime(repaymentTrialBo.getRepayDate()).withTimeAtStartOfDay().toDate();
        repaymentTrialBo.setRepayDate(repayDay);
        //根据合同号和账期号查询分期计划
        List<OrderBo> orderBos = orderService.queryOrderByStmtNo(billRepaymentTrialReq);
        repaymentTrialBo.setOrderList(orderBos);
        //未传入试算单时，内部构造试算单
        buildTrialDeduct(repaymentTrialBo);

        return repaymentTrialByCoupon(repaymentTrialBo);
    }

    private BillRepaymentTrialResp repaymentTrialByCoupon(RepaymentTrialBo repaymentTrialBo) {
        List<CouponRepaymentTrialResp> couponRepaymentTrialResps = Lists.newArrayList();

        List<RepayCoupon> coupons = repaymentTrialBo.getCoupons();
        if (CollectionUtils.isEmpty(coupons)) {
            RepaymentTrialRespV3 resp = repayTrial(repaymentTrialBo, true, null);
            CouponRepaymentTrialResp couponRepaymentTrialResp = buildCouponTrialResp(resp, null);
            couponRepaymentTrialResps.add(couponRepaymentTrialResp);
        } else {
            coupons.forEach(coupon -> {
                RepaymentTrialRespV3 resp = repayTrial(repaymentTrialBo, true, coupon);
                CouponRepaymentTrialResp couponRepaymentTrialResp = buildCouponTrialResp(resp, coupon);
                couponRepaymentTrialResps.add(couponRepaymentTrialResp);
            });
        }

        return BillRepaymentTrialResp.builder()
                .couponRepaymentTrialResps(couponRepaymentTrialResps)
                .build();
    }

    public RepaymentTrialRespV3 repayTrial(RepaymentTrialBo repaymentTrialBo, boolean isBill, RepayCoupon coupon) {
        log.info("repaymentTrialBo -> {}, isBill -> {}, coupon -> {}", JSONObject.toJSONString(repaymentTrialBo), isBill, JSONObject.toJSONString(coupon));
        //原始订单
        Map<String, OrderBo> originalOrderMap = repaymentTrialBo.getOrderList().stream().collect(Collectors.toMap(OrderBo::getOrderNo, Function.identity()));
        //根据分期拆分订单
        List<OrderBo> splitOrderList = orderService.splitOrderByRepayPlan(repaymentTrialBo.getOrderList());
        //优惠券逻辑
        repayCouponService.couponTrial(splitOrderList, coupon);
        //试算单总金额
        int totalRepayAmount = repaymentTrialBo.getTrialDeducts()
                .stream()
                .mapToInt(TrialDeductBo::getTrialAmount)
                .sum();
        //提前结清逻辑
        splitOrderList = earlySettleFactory.earlySettleTrial(splitOrderList, repaymentTrialBo.getRepayDate(), totalRepayAmount, isBill);
        //分配还款金额
        List<RepaymentDetailByDeduct> repaymentDetails = deductDistribution(repaymentTrialBo.getTrialDeducts(), splitOrderList, originalOrderMap);

        Map<String, RepaymentOrderResult> orderResultMap = buildOrderResult(repaymentDetails, splitOrderList);

        //构造订单还款配置
        JSONObject repayConfig = buildRepayConfigResp(repaymentTrialBo.getOrderList());

        return RepaymentTrialRespV3.builder()
                .repaymentDetailByDeducts(repaymentDetails)
                .orderResultMap(orderResultMap)
                .repayTrialConfigsMap(repayConfig)
                .build();
    }


    public List<RepaymentDetailByDeduct> deductDistribution(List<TrialDeductBo> trialDeducts, List<OrderBo> repayOrders
            , Map<String, OrderBo> originalOrderMap) {
        List<RepaymentDetailByDeduct> repayDetails = Lists.newArrayList();
        //本次还款未还的成分
        List<ComponentsEnum> notRepayComponents = getNotRepayComponents(trialDeducts);

        trialDeducts.forEach(trialDeductBo -> {
            RepaymentDetailByDeduct detail = repayAmountDistribution(trialDeductBo, repayOrders, notRepayComponents, originalOrderMap);
            repayDetails.add(detail);
        });

        return repayDetails;
    }

    private RepaymentDetailByDeduct repayAmountDistribution(TrialDeductBo trialDeductBo, List<OrderBo> repayOrders
            , List<ComponentsEnum> notRepayComponents, Map<String, OrderBo> originalOrderMap) {
        int repayAmount = trialDeductBo.getTrialAmount();
        //还款成分
        List<ComponentsEnum> repayComponents = trialDeductBo.getTrialComponents();

        List<IncomeOrderTrialFeign> incomeOrderInfos = Lists.newArrayList();

        for (OrderBo orderBo : repayOrders) {
            if (repayAmount == 0) {
                break;
            }
            //构建对象，记录试算单内订单的还款金额变动
            TrialDeductBo trialDeduct = new TrialDeductBo();
            trialDeduct.setTrialAmount(repayAmount);
            DeductDistributionService deductDistributionService = repayTrialFactory.getDeductDistributionMethod(orderBo);
            IncomeOrderTrialFeign incomeOrderTrialFeign = deductDistributionService.getIncomeAdjustAmountInfoMap(orderBo,trialDeduct,repayComponents,notRepayComponents);

            if(incomeOrderTrialFeign == null){
                continue;
            }
            repayAmount = trialDeduct.getTrialAmount();
            incomeOrderInfos.add(incomeOrderTrialFeign);
        }
        //按订单号聚合
        List<IncomeOrderTrialFeign> integrateOrderInfos = integrateOrderInfo(incomeOrderInfos, originalOrderMap);
        return buildRepaymentDetailByDeduct(trialDeductBo, integrateOrderInfos);
    }

    private List<IncomeOrderTrialFeign> integrateOrderInfo(List<IncomeOrderTrialFeign> incomeOrderInfos, Map<String, OrderBo> originalOrderMap) {
        List<IncomeOrderTrialFeign> orderTrialFeignList = Lists.newArrayList();

        Map<String, IncomeOrderTrialFeign> existOrderInfo = Maps.newHashMap();

        incomeOrderInfos.forEach(orderInfo -> {
            IncomeOrderTrialFeign orderTrialFeign = existOrderInfo.get(orderInfo.getBillNo());
            if (orderTrialFeign == null) {
                orderTrialFeignList.add(orderInfo);
                existOrderInfo.put(orderInfo.getBillNo(), orderInfo);
            } else {
                orderTrialFeign.getIncomePlanTrialList().addAll(orderInfo.getIncomePlanTrialList());
            }
        });

        return orderTrialFeignList.stream()
                .map(order -> buildIncomeOrderTrialFeign(order.getBillNo(), order.getIncomePlanTrialList(), originalOrderMap.get(order.getBillNo())))
                .collect(Collectors.toList());
    }

    /**
     * 未还的余额成分
     */
    private List<ComponentsEnum> getNotRepayComponents(List<TrialDeductBo> trialDeducts) {
        List<ComponentsEnum> allComponents = Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE
                , ComponentsEnum.EARLY_SETTLE_FEE, ComponentsEnum.WARRANTY_FEE, ComponentsEnum.LATE_FEE
                , ComponentsEnum.INTEREST, ComponentsEnum.COMPOUND_INTEREST);
        trialDeducts.forEach(trialDeductBo -> allComponents.removeAll(trialDeductBo.getTrialComponents()));
        return allComponents;
    }


    /**
     * 未传入试算单时，内部构造试算单
     *
     * @param repaymentTrialBo
     */
    private void buildTrialDeduct(RepaymentTrialBo repaymentTrialBo) {
        if (repaymentTrialBo.getTrialType() == TrialTypeEnum.BY_ORDER || repaymentTrialBo.getTrialType() == TrialTypeEnum.BY_BILL) {
            List<TrialDeductBo> trialDeducts = Lists.newArrayList();
            //溢缴款单
            int overPayAmount = getOverPayAmount(repaymentTrialBo);
            if(overPayAmount > 0) {
                TrialDeductBo overPayDeduct = buildTrialDeduct(repaymentTrialBo.getOverPay().getAvailableAmount(), TrialDeductTypeEnum.OVER_PAY, 0);
                trialDeducts.add(overPayDeduct);
            }

            int orderTotalLeftAmount = orderTotalLeftAmount(repaymentTrialBo.getOrderList());
            if(orderTotalLeftAmount - overPayAmount > 0) {
                TrialDeductBo trialDeduct = buildTrialDeduct(orderTotalLeftAmount - overPayAmount, TrialDeductTypeEnum.CASH_PAY, 1);
                trialDeducts.add(trialDeduct);
            }


            repaymentTrialBo.setTrialDeducts(trialDeducts);
        } else if (repaymentTrialBo.getTrialType() == TrialTypeEnum.BY_AMOUNT) {
            if(repaymentTrialBo.getRepayAmount() == null) {
                throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), "还款金额不能为空");
            }
            //未传入试算单时，内部构造试算单
            if (CollectionUtils.isEmpty(repaymentTrialBo.getTrialDeducts())) {
                List<TrialDeductBo> trialDeducts = Lists.newArrayList();
                //溢缴款单
                int overPayAmount = getOverPayAmount(repaymentTrialBo);
                if(overPayAmount > 0) {
                    TrialDeductBo overPayDeduct = buildTrialDeduct(repaymentTrialBo.getOverPay().getAvailableAmount(), TrialDeductTypeEnum.OVER_PAY, 0);
                    trialDeducts.add(overPayDeduct);
                }

                if(repaymentTrialBo.getRepayAmount() - overPayAmount > 0) {
                    TrialDeductBo trialDeduct = buildTrialDeduct(repaymentTrialBo.getRepayAmount() - overPayAmount, TrialDeductTypeEnum.CASH_PAY, 1);
                    trialDeducts.add(trialDeduct);
                }

                repaymentTrialBo.setTrialDeducts(trialDeducts);
            }
        }
    }

    private int getOverPayAmount(RepaymentTrialBo repaymentTrialBo) {
        if (repaymentTrialBo.getOverPay() != null && repaymentTrialBo.getOverPay().getAvailableAmount() > 0) {
            return repaymentTrialBo.getOverPay().getAvailableAmount();
        }
        return 0;
    }

    private TrialDeductBo buildTrialDeduct(int trialAmount, TrialDeductTypeEnum trialDeductType, int order) {
        TrialDeductBo trialDeduct = new TrialDeductBo();
        trialDeduct.setBizSerial(UUID.randomUUID().toString());
        trialDeduct.setTrialAmount(trialAmount);
        trialDeduct.setType(trialDeductType);
        trialDeduct.setTrialComponents(Lists.newArrayList(ComponentsEnum.PRINCIPAL, ComponentsEnum.FEE
                , ComponentsEnum.WARRANTY_FEE, ComponentsEnum.INTEREST, ComponentsEnum.LATE_FEE
                , ComponentsEnum.EARLY_SETTLE_FEE, ComponentsEnum.COMPOUND_INTEREST));
        trialDeduct.setOrder(order);

        return trialDeduct;
    }

    private int orderTotalLeftAmount(List<OrderBo> orderList) {
        Integer totalLeftAmount = 0;
        for (OrderBo orderBo : orderList) {
            List<Integer> repayPlanNos = orderBo.getRepayStagePlanList()
                    .stream()
                    .map(StagePlanBo::getStageNo)
                    .collect(Collectors.toList());
            List<StagePlanBo> repayPlans = orderBo.getOriginalStagePlanList()
                    .stream()
                    .filter(stagePlanBo -> repayPlanNos.contains(stagePlanBo.getStageNo()))
                    .collect(Collectors.toList());

            for (StagePlanBo stagePlanBo : repayPlans) {
                int leftAmount = stagePlanBo.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getLeftAmount)
                        .sum();
                if (leftAmount <= 0) {
                    throw new CjjClientException(ErrorCode.ERR_PARAM_INVALID.getCode(), String.format("还款分期:%s,已结清,无需还款试算", stagePlanBo.getStagePlanNo()));
                }
                totalLeftAmount += leftAmount;
            }
        }
        return totalLeftAmount;
    }

    private IncomePlanTrialFeign buildIncomePlanTrialFeign(StagePlanBo stagePlanBo, Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap) {
        IncomePlanTrialFeign incomePlanTrialFeign = new IncomePlanTrialFeign();
        incomePlanTrialFeign.setTermId(stagePlanBo.getStagePlanNo());
        incomePlanTrialFeign.setTermNo(stagePlanBo.getStageNo().toString());
        incomePlanTrialFeign.setStmtNo(stagePlanBo.getStmtNo());

        List<String> repayComponents = new ArrayList<>(incomeAdjustAmountInfoMap.keySet());
        //未还的成分
        List<ComponentsEnum> notRepayComponents = stagePlanBo.getNotRepayComponents()
                .stream()
                .filter(componentsEnum -> !repayComponents.contains(componentsEnum.toString()))
                .collect(Collectors.toList());
        stagePlanBo.setNotRepayComponents(notRepayComponents);

        List<AdjustAmountInfoBo> notRepayComponentAdjustInfo = Lists.newArrayList();
        notRepayComponents.forEach(componentsEnum -> {
            if (stagePlanBo.getAdjustAmountInfoBo().containsKey(componentsEnum)) {
                notRepayComponentAdjustInfo.add(stagePlanBo.getAdjustAmountInfoBo().get(componentsEnum));
            }
        });

        AdjustAmountInfoBoFeign amountComponentAdjustInfo = buildAmountComponentFeign(incomeAdjustAmountInfoMap, notRepayComponentAdjustInfo);

        incomeAdjustAmountInfoMap.put(ComponentsEnum.AMOUNT.toString(), amountComponentAdjustInfo);
        incomePlanTrialFeign.setAdjustAmountInfoMap(incomeAdjustAmountInfoMap);

        incomePlanTrialFeign.setAmount(amountComponentAdjustInfo.getPostValue());
        incomePlanTrialFeign.setLeftAmount(amountComponentAdjustInfo.getPostLeftValue());
        incomePlanTrialFeign.setRepayAmount(amountComponentAdjustInfo.getRepayValue());
        return incomePlanTrialFeign;
    }

    private AdjustAmountInfoBoFeign buildAmountComponentFeign(Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap, List<AdjustAmountInfoBo> notRepayComponentAdjustInfo) {
        Integer preValue = 0, postValue = 0, changeValue = 0, preLeftValue = 0, postLeftValue = 0, changeLeftValue = 0, repayCouponDownValue = 0, repayCouponReverseValue = 0, reduceValue = 0, repayValue = 0;

        for (AdjustAmountInfoBoFeign amountInfoBoFeign : incomeAdjustAmountInfoMap.values()) {
            preValue += amountInfoBoFeign.getPreValue();
            postValue += amountInfoBoFeign.getPostValue();
            changeValue += amountInfoBoFeign.getChangeValue();
            preLeftValue += amountInfoBoFeign.getPreLeftValue();
            postLeftValue += amountInfoBoFeign.getPostLeftValue();
            changeLeftValue += amountInfoBoFeign.getChangeLeftValue();
            repayCouponDownValue += amountInfoBoFeign.getRepayCouponDownValue();
            repayCouponReverseValue += amountInfoBoFeign.getRepayCouponReverseValue();
            reduceValue += amountInfoBoFeign.getReduceValue();
            repayValue += amountInfoBoFeign.getRepayValue();
        }

        for (AdjustAmountInfoBo amountInfoBo : notRepayComponentAdjustInfo) {
            preValue += amountInfoBo.getPreValue();
            postValue += amountInfoBo.getPostValue();
            changeValue += amountInfoBo.getChangeValue();
            preLeftValue += amountInfoBo.getPreLeftValue();
            postLeftValue += amountInfoBo.getPostLeftValue();
            changeLeftValue += amountInfoBo.getChangeLeftValue();
        }

        AdjustAmountInfoBoFeign amountComponentAdjustInfo = new AdjustAmountInfoBoFeign();
        amountComponentAdjustInfo.setPreValue(preValue);
        amountComponentAdjustInfo.setPostValue(postValue);
        amountComponentAdjustInfo.setChangeValue(changeValue);
        amountComponentAdjustInfo.setPreLeftValue(preLeftValue);
        amountComponentAdjustInfo.setPostLeftValue(postLeftValue);
        amountComponentAdjustInfo.setChangeLeftValue(changeLeftValue);
        amountComponentAdjustInfo.setRepayCouponDownValue(repayCouponDownValue);
        amountComponentAdjustInfo.setRepayCouponReverseValue(repayCouponReverseValue);
        amountComponentAdjustInfo.setReduceValue(reduceValue);
        amountComponentAdjustInfo.setRepayValue(repayValue);
        return amountComponentAdjustInfo;
    }


    private IncomeOrderTrialFeign buildIncomeOrderTrialFeign(String orderNo, List<IncomePlanTrialFeign> incomePlanTrialList) {
        return buildIncomeOrderTrialFeign(orderNo, incomePlanTrialList, null);
    }

    private IncomeOrderTrialFeign buildIncomeOrderTrialFeign(String orderNo, List<IncomePlanTrialFeign> incomePlanTrialList, OrderBo orderBo) {
        IncomeOrderTrialFeign incomeOrderTrialFeign = new IncomeOrderTrialFeign();
        incomeOrderTrialFeign.setBillNo(orderNo);
        incomeOrderTrialFeign.setLoanTerm(orderBo.getTotalStage());
        incomeOrderTrialFeign.setStmtNo(incomePlanTrialList.get(0).getStmtNo());
        incomeOrderTrialFeign.setIncomePlanTrialList(incomePlanTrialList);

        int orderAmount = 0, orderLeftAmount = 0, orderRepayAmount = 0, orderReduceAmount = 0;

        for (IncomePlanTrialFeign incomePlanTrialFeign : incomePlanTrialList) {
            orderAmount += incomePlanTrialFeign.getAmount();
            orderLeftAmount += incomePlanTrialFeign.getLeftAmount();
            orderRepayAmount += incomePlanTrialFeign.getRepayAmount();
            orderReduceAmount += incomePlanTrialFeign.getAdjustAmountInfoMap()
                    .get(ComponentsEnum.AMOUNT.toString())
                    .getReduceValue();
        }

        if (orderBo != null) {
            List<Integer> repayPlanNos = orderBo.getRepayStagePlanList()
                    .stream()
                    .map(StagePlanBo::getStageNo)
                    .collect(Collectors.toList());
            List<StagePlanBo> notRepayPlans = orderBo.getOriginalStagePlanList()
                    .stream()
                    .filter(stagePlanBo -> !repayPlanNos.contains(stagePlanBo.getStageNo()))
                    .collect(Collectors.toList());
            for (StagePlanBo stagePlanBo : notRepayPlans) {
                orderAmount += stagePlanBo.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getAmount)
                        .sum();
                orderLeftAmount += stagePlanBo.getComponentAmountMap()
                        .values()
                        .stream()
                        .mapToInt(ComponentAmount::getLeftAmount)
                        .sum();
            }
        }

        incomeOrderTrialFeign.setAmount(orderAmount);
        incomeOrderTrialFeign.setLeftAmount(orderLeftAmount);
        incomeOrderTrialFeign.setRepayAmount(orderRepayAmount);
        incomeOrderTrialFeign.setEarlySettleAmount(orderReduceAmount);
        return incomeOrderTrialFeign;
    }

    private RepaymentDetailByDeduct buildRepaymentDetailByDeduct(TrialDeductBo trialDeductBo, List<IncomeOrderTrialFeign> incomeOrderInfos) {
        int couponUseAmount = 0;
        for (IncomeOrderTrialFeign orderTrialFeign : incomeOrderInfos) {
            for (IncomePlanTrialFeign planTrialFeign : orderTrialFeign.getIncomePlanTrialList()) {
                couponUseAmount += planTrialFeign.getAdjustAmountInfoMap().get(ComponentsEnum.AMOUNT.toString()).getRepayCouponDownValue();
            }
        }

        return RepaymentDetailByDeduct.builder()
                .bizSerial(trialDeductBo.getBizSerial())
                .type(trialDeductBo.getType())
                .couponUseAmount(couponUseAmount)
                .repaymentOrderInfos(incomeOrderInfos)
                .incomeOrder(trialDeductBo.getOrder())
                .build();
    }

    /**
     * 构造订单终态结果
     */
    public Map<String, RepaymentOrderResult> buildOrderResult(List<RepaymentDetailByDeduct> repaymentDetails, List<OrderBo> repayOrder) {
        Map<String, RepaymentOrderResult> orderResultMap = Maps.newHashMap();

        Map<String, OrderBo> orderBoMap = repayOrder.stream()
                .collect(Collectors.toMap(OrderBo::getOrderNo, Function.identity(), (oldValue, newValue) -> newValue));

        repaymentDetails.forEach(deductDetail -> {
            List<IncomeOrderTrialFeign> repaymentOrderInfos = deductDetail.getRepaymentOrderInfos();

            if (CollectionUtils.isNotEmpty(repaymentOrderInfos)) {
                repaymentOrderInfos.forEach(orderTrialInfo -> {
                    OrderBo orderBo = orderBoMap.get(orderTrialInfo.getBillNo());
                    if (!orderResultMap.containsKey(orderTrialInfo.getBillNo())) {
                        Map<String, StagePlanBo> planBoMap = orderBo.getOriginalStagePlanList()
                                .stream()
                                .collect(Collectors.toMap(StagePlanBo::getStagePlanNo, Function.identity()));

                        List<RepaymentPlanResult> repaymentPlanResults = getRepaymentPlanResults(orderTrialInfo, planBoMap);

                        RepaymentOrderResult orderResult = new RepaymentOrderResult();
                        orderResult.setOrderNo(orderBo.getOrderNo());
                        orderResult.setTotalStage(orderBo.getTotalStage());
                        orderResult.setEarlySettleType(orderBo.getEarlySettleType());
                        orderResult.setRepaymentPlanResults(repaymentPlanResults);
                        orderResultMap.put(orderResult.getOrderNo(), orderResult);
                    } else {
                        RepaymentOrderResult orderResult = orderResultMap.get(orderTrialInfo.getBillNo());

                        List<RepaymentPlanResult> planResultList = orderResult.getRepaymentPlanResults();

                        Map<String, StagePlanBo> originalPlanMap = orderBo.getOriginalStagePlanList()
                                .stream()
                                .collect(Collectors.toMap(StagePlanBo::getStagePlanNo, Function.identity()));

                        integratePlanResult(planResultList, orderTrialInfo.getIncomePlanTrialList(), originalPlanMap);
                    }
                });
            }
        });

        orderResultMap.values().forEach(orderResult -> {
            int repayAmount = 0, couponReduceAmount = 0;
            for (RepaymentPlanResult planResult : orderResult.getRepaymentPlanResults()) {
                AdjustAmountInfoBo amountInfoBo = planResult.getAdjustAmountInfoBo().get(ComponentsEnum.AMOUNT);
                repayAmount += planResult.getRepayAmount();
                couponReduceAmount += amountInfoBo.getRepayCouponDownValue();

                if (amountInfoBo.getPostLeftValue() != 0) {
                    planResult.setPlanStatus(PlanStatusEnum.LENDING);
                } else if (amountInfoBo.getPreValue() == amountInfoBo.getPreLeftValue()) {
                    //一次性结清
                    planResult.setPlanStatus(PlanStatusEnum.ONCE_PAY_OFF);
                } else {
                    planResult.setPlanStatus(PlanStatusEnum.PAY_OFF);
                }
            }
            orderResult.setRepayAmount(repayAmount);
            orderResult.setCouponReduceValue(couponReduceAmount);
        });

        return orderResultMap;
    }

    private void integratePlanResult(List<RepaymentPlanResult> planResultList
            , List<IncomePlanTrialFeign> newPlanResultList, Map<String, StagePlanBo> originalPlanMap) {
        Map<String, RepaymentPlanResult> planResultMap = planResultList.stream()
                .collect(Collectors.toMap(RepaymentPlanResult::getStagePlanNo, Function.identity()));

        newPlanResultList.forEach(planResult -> {
            if (planResultMap.containsKey(planResult.getTermId())) {
                RepaymentPlanResult existPlanResult = planResultMap.get(planResult.getTermId());
                planResult.getAdjustAmountInfoMap().forEach(((component, adjustAmountInfoBo) -> {
                    if (!ComponentsEnum.AMOUNT.toString().equals(component)) {
                        AdjustAmountInfoBo existAdjustAmountInfoBo = existPlanResult.getAdjustAmountInfoBo().get(ComponentsEnum.valueOf(component));
                        if (existAdjustAmountInfoBo != null) {
                            OrderService.updateAdjustAmountInfo(existAdjustAmountInfoBo, adjustAmountInfoBo.getRepayCouponDownValue()
                                    , adjustAmountInfoBo.getReduceValue(), adjustAmountInfoBo.getRepayValue());
                        } else {
                            existAdjustAmountInfoBo = BeanCopyUtil.depthCopy(adjustAmountInfoBo, AdjustAmountInfoBo.class);
                            existPlanResult.getAdjustAmountInfoBo().put(ComponentsEnum.valueOf(component), existAdjustAmountInfoBo);
                        }
                    }
                }));

                existPlanResult.getAdjustAmountInfoBo().remove(ComponentsEnum.AMOUNT);
                AdjustAmountInfoBo amountInfoBo = buildAmountComponent(existPlanResult.getAdjustAmountInfoBo());
                existPlanResult.getAdjustAmountInfoBo().put(ComponentsEnum.AMOUNT, amountInfoBo);
                existPlanResult.setAmount(amountInfoBo.getPostValue());
                existPlanResult.setLeftAmount(amountInfoBo.getPostLeftValue());
                existPlanResult.setRepayAmount(amountInfoBo.getRepayValue());
            } else {
                StagePlanBo planBo = originalPlanMap.get(planResult.getTermId());
                RepaymentPlanResult result = getRepaymentPlanResult(planResult, planBo);
                planResultList.add(result);
            }
        });
    }

    private AdjustAmountInfoBo buildAmountComponent(Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap) {
        Integer preValue = 0, postValue = 0, changeValue = 0, preLeftValue = 0, postLeftValue = 0, changeLeftValue = 0, repayCouponDownValue = 0, repayCouponReverseValue = 0, reduceValue = 0, repayValue = 0;

        for (AdjustAmountInfoBo amountInfoBo : adjustAmountInfoBoMap.values()) {
            preValue += amountInfoBo.getPreValue();
            postValue += amountInfoBo.getPostValue();
            changeValue += amountInfoBo.getChangeValue();
            preLeftValue += amountInfoBo.getPreLeftValue();
            postLeftValue += amountInfoBo.getPostLeftValue();
            changeLeftValue += amountInfoBo.getChangeLeftValue();
            repayCouponDownValue += amountInfoBo.getRepayCouponDownValue();
            repayCouponReverseValue += amountInfoBo.getRepayCouponReverseValue();
            reduceValue += amountInfoBo.getReduceValue();
            repayValue += amountInfoBo.getRepayValue();
        }

        AdjustAmountInfoBo amountInfoBo = new AdjustAmountInfoBo();
        amountInfoBo.setPreValue(preValue);
        amountInfoBo.setPostValue(postValue);
        amountInfoBo.setChangeValue(changeValue);
        amountInfoBo.setPreLeftValue(preLeftValue);
        amountInfoBo.setPostLeftValue(postLeftValue);
        amountInfoBo.setChangeLeftValue(changeLeftValue);
        amountInfoBo.setRepayCouponDownValue(repayCouponDownValue);
        amountInfoBo.setRepayCouponReverseValue(repayCouponReverseValue);
        amountInfoBo.setReduceValue(reduceValue);
        amountInfoBo.setRepayValue(repayValue);
        return amountInfoBo;
    }

    private List<RepaymentPlanResult> getRepaymentPlanResults(IncomeOrderTrialFeign orderTrialInfo, Map<String, StagePlanBo> planBoMap) {
        List<RepaymentPlanResult> repaymentPlanResults = Lists.newArrayList();

        orderTrialInfo.getIncomePlanTrialList().forEach(incomePlanTrial -> {
            StagePlanBo stagePlanBo = planBoMap.get(incomePlanTrial.getTermId());

            RepaymentPlanResult planResult = getRepaymentPlanResult(incomePlanTrial, stagePlanBo);

            repaymentPlanResults.add(planResult);
        });
        return repaymentPlanResults;
    }

    private RepaymentPlanResult getRepaymentPlanResult(IncomePlanTrialFeign incomePlanTrial, StagePlanBo stagePlanBo) {
        RepaymentPlanResult planResult = new RepaymentPlanResult();
        planResult.setStagePlanNo(incomePlanTrial.getTermId());
        planResult.setStageNo(stagePlanBo.getStageNo());
        planResult.setStmtNo(stagePlanBo.getStmtNo());
        planResult.setAmount(incomePlanTrial.getAmount());
        planResult.setLeftAmount(incomePlanTrial.getLeftAmount());
        planResult.setRepayAmount(incomePlanTrial.getRepayAmount());

        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = Maps.newHashMap();
        incomePlanTrial.getAdjustAmountInfoMap().forEach((key, value) -> {
            AdjustAmountInfoBo amountInfoBo = BeanCopyUtil.depthCopy(value, AdjustAmountInfoBo.class);
            adjustAmountInfoBo.put(ComponentsEnum.valueOf(key), amountInfoBo);
        });
        planResult.setAdjustAmountInfoBo(adjustAmountInfoBo);
        return planResult;
    }

    public JSONObject buildRepayConfigResp(List<OrderBo> orderBoList) {
        JSONObject repayTrialConfigs = new JSONObject();
        orderBoList.forEach(orderBo -> {
            repayTrialConfigs.put(orderBo.getOrderNo(), orderBo.getRepayTrialOrderConfigs());
        });
        return repayTrialConfigs;
    }



    private CouponRepaymentTrialResp buildCouponTrialResp(RepaymentTrialRespV3 resp, RepayCoupon repayCoupon) {
        return CouponRepaymentTrialResp.builder()
                .coupon(repayCoupon)
                .repaymentTrialRespV3(resp)
                .build();
    }

}
