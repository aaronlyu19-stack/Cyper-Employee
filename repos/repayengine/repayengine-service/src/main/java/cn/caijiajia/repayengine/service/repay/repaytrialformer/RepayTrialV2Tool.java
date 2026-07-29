package cn.caijiajia.repayengine.service.repay.repaytrialformer;

import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepayTrialOrderResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepayTrialPlanResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.StageTrialBo;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RepayTrialV2Tool {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private IGrayRouteService grayRouteService;

    @Autowired
    private ProductMappingService productMappingService;


    /**
     * 构建还款试算入参,此处还款分配试算未考虑优惠券，因优惠券类型取值不确定，后续有还款优惠券需求重点优化
     *
     * @param uid
     * @param repayTrialReqV1
     * @return repaymentTrialReqV2
     */
    public RepaymentTrialReqV2 buildRepaymentTrialReqV2(String uid, List<StageOrderWrapper> stageOrderWrapperList, RepaymentTrialReq repayTrialReqV1) {
        RepaymentTrialReqV2 repaymentTrialReqV2 = new RepaymentTrialReqV2();
        repaymentTrialReqV2.setOverPayAmount(ObjectUtils.defaultIfNull(repayTrialReqV1.getOverPayAmount(), 0));
        //TODO 配合航母测试需要，生产不能做修改
        repaymentTrialReqV2.setRepayDate(configs.getRepayDateMockConfig().get(uid) == null ? DateUtil.toDate(LocalDateTime.now()) : DateUtil.localDate2Date(DateUtil.toLocalDate(configs.getRepayDateMockConfig().get(uid))));
        repaymentTrialReqV2.setRepayAmount(repayTrialReqV1.getRepayAmount());
        repaymentTrialReqV2.setIsBill(repayTrialReqV1.getIsBill());
        List<RepayTrialOrderV2> orders = buildRepayTrialOrders(stageOrderWrapperList);
        repaymentTrialReqV2.setRepayTrialOrders(orders);
        return repaymentTrialReqV2;
    }

    public List<RepayTrialOrderV2> buildRepayTrialOrders(List<StageOrderWrapper> stageOrderWrapperList) {
        List<RepayTrialOrderV2> orders = Lists.newArrayList();
        stageOrderWrapperList.forEach(item -> {

            RepayTrialOrderV2 repayTrialOrder = new RepayTrialOrderV2();
            repayTrialOrder.setOrderNo(item.getOrderNo());
            repayTrialOrder.setTotalStage(item.getTotalStage());
            ProductMapping productMapping = productMappingService.mapByBusinessTypeAndProduct(item.getBusinessType(), item.getProduct() == null ? null : item.getProduct().name());
            //ProductSubMapping productSubMapping = productMappingService.mapByStage(productMapping, stageOrder.getTotalStage());
            repayTrialOrder.setProductCd(productMapping.getProductCd());
            repayTrialOrder.setBank(item.getBank().name());
            repayTrialOrder.setAssetId(item.getAssetId());
            repayTrialOrder.setBillCycle(item.getBillCycle());
            repayTrialOrder.setCapitalIrr(item.getCapitalIRR());
            //repayTrialOrder.setHighestIrr(item.getFundFeeLimit());
            //repayTrialOrder.setEarlySettleFeeRule(item.getEarlySettleFeeRule() == null ? AccountingProcessConst.EARLY_SETTLE_BY_FULL : item.getEarlySettleFeeRule());
            repayTrialOrder.setPrincipal(item.getPrincipal());
            repayTrialOrder.setAnnualFeeRate(NumberUtils.divide100(item.getAnnualFeeRate()));
            repayTrialOrder.setFirstInterestDate(item.getFirstInterestDate());
            repayTrialOrder.setOriginalStagePlans(ConvertUtils.convertByMapper(item.getPlanInfoList(), RepayStagePlanBo.class, modelMapper));
            repayTrialOrder.setRepayStagePlans(ConvertUtils.convertByMapper(item.getStagePlanList(), RepayTrialPlan.class, modelMapper));
            //RepayTrialConfigsV2 repayTrialConfigs = buildRepayTrialConfigs(item);
            //repayTrialOrder.setRepayTrialConfig(repayTrialConfigs);
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
            repayTrialOrder.setSettleConfigs(item.getSettleConfigs());
            repayTrialOrder.setCalculatorVersion(item.getCalculatorVersion());
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/
            orders.add(repayTrialOrder);
        });
        return orders;
    }

    private List<RepayTrialResp.StageRepayTrial> getPlanRepayTrialList(RepayTrialBo repayTrialBo, RepaymentTrialRespV2 repaymentTrialResp) {
        List<RepayTrialResp.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();
        repaymentTrialResp.getRepaySplitDetails().forEach(repaySplitDetail -> {
            repaySplitDetail.getRepayTrialOrderResps().forEach(orderResp -> {
                orderResp.getRepayTrialPlanRespList().forEach(planResp -> {

                    OrdersInfo.PlanInfo plan = getLoanPlan(repayTrialBo, orderResp, planResp);
                    RepayTrialResp.StageRepayTrial stageRepayTrial = RepayTrialResp.StageRepayTrial.builder()
                            .stageOrderNo(orderResp.getStageOrderNo())
                            .stagePlanNo(planResp.getStagePlanNo())
                            .stageNo(planResp.getStageNo())
                            .totalAmount(planResp.getTotalAmount())
                            .planRepayAmount(planResp.getAmount())
                            .principal(planResp.getPrincipal())
                            .fee(IntegerUtil.valueof(planResp.getFee()))
                            .interest(IntegerUtil.valueof(planResp.getInterest()))
                            .lateFee(IntegerUtil.valueof(planResp.getLateFee()))
                            .warrantyFee(IntegerUtil.valueof(planResp.getWarrantyFee()))
                            .earlySettleFee(IntegerUtil.valueof(planResp.getEarlySettleFee()))
                            .originPrincipal(IntegerUtil.valueof(plan.getLeftPrincipal()))
                            .originFee(IntegerUtil.valueof(plan.getLeftFee()))
                            .originWarrantyFee(IntegerUtil.valueof(plan.getLeftWarrantyFee()))
                            .originInterest(IntegerUtil.valueof(plan.getLeftInterest()))
                            .originLateFee(IntegerUtil.valueof(plan.getLeftLateFee()))
                            .originEarlySettleFee(planResp.getEarlySettleFee())
                            .build();

                    stageRepayTrialList.add(stageRepayTrial);
                });
            });
        });

        return stageRepayTrialList;
    }

    List<List<RepayTrialResp.PaymentType>> getPaymentTypeList(RepayTrialBo repayTrialBo, RepaymentTrialRespV2 repaymentTrialResp) {
        List<RepaySplitDetail> repaySplitDetailList = repaymentTrialResp.getRepaySplitDetails();

        List<List<RepayTrialResp.PaymentType>> types = Lists.newArrayList();
        repaySplitDetailList.forEach(item -> {
            List<RepayTrialResp.PaymentType> paymentTypeList = Lists.newArrayList();
            if (item.getRealRepayAmount() != null && item.getRealRepayAmount() > 0) {
                RepayTrialResp.PaymentType paymentType = RepayTrialResp.PaymentType.builder()
                        .payemntAmount(item.getRealRepayAmount())
                        .payType(PayType.DEBIT_CARD)
                        .build();
                paymentTypeList.add(paymentType);
            }
            if (item.getOverRepayAmount() != null && item.getOverRepayAmount() > 0) {
                RepayTrialResp.PaymentType paymentType = RepayTrialResp.PaymentType.builder()
                        .payemntAmount(item.getOverRepayAmount())
                        .paymentId(repayTrialBo.getOverPayAccount())
                        .payType(PayType.OVER_PAY)
                        .build();
                paymentTypeList.add(paymentType);
            }
            if (item.getCoupon() != null && item.getCouponDownAmount() > 0) {
                RepayTrialResp.PaymentType paymentType = RepayTrialResp.PaymentType.builder()
                        .payemntAmount(item.getCouponDownAmount())
                        .paymentId(item.getCoupon().getCouponId())
                        .payType(PayType.COUPON_PAY)
                        .build();
                paymentTypeList.add(paymentType);
            }
            types.add(paymentTypeList);
        });
        return types;
    }

    private List<RepayTrialResp.OrderRepayTrial> getOrderRepayTrialList(RepayTrialBo repayTrialBo, RepaymentTrialRespV2 repaymentTrialResp) {

        Map<String, StageTrialBo> stageTrialBoMap = new HashMap<>();
        repaymentTrialResp.getRepaySplitDetails().forEach(repaySplitDetail -> {
            repaySplitDetail.getRepayTrialOrderResps().forEach(repayTrialOrder -> {
                StageTrialBo stageTrialBo = StageTrialBo
                        .builder()
                        //.bankEarlySettleInfo(repayTrialOrder.getBankEarlySettleInfo())
                        .earlySettleFeeRule(repayTrialOrder.getRepayTrialConfig() == null ? null : repayTrialOrder.getRepayTrialConfig().getEarlySettleFeeRule())
                        .earlySettle(repayTrialOrder.getIsEarlySettle())
                        .repayTrialConfig(repayTrialOrder.getRepayTrialConfig())
                        .build();
                stageTrialBoMap.put(repayTrialOrder.getStageOrderNo(), stageTrialBo);
            });
        });

        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            StageTrialBo stageTrialBo = stageTrialBoMap.get(stageOrderWrapper.getOrderNo());
            RepayTrialResp.OrderRepayTrial orderRepayTrial = RepayTrialResp.OrderRepayTrial.builder()
                    .stageOrderNo(stageOrderWrapper.getOrderNo())
                    .bankEarlySettleAmount(stageOrderWrapper.getBankEarlySettleTotalAmount())
                    .earlySettle(stageTrialBo.getEarlySettle())
                    .bankEarlySettleInfo(stageTrialBo.getBankEarlySettleInfo())
                    .earlySettleFeeRule(stageTrialBo.getEarlySettleFeeRule())
                    .repayTrialConfig(stageTrialBo.getRepayTrialConfig())
                    .build();
            orderRepayTrialList.add(orderRepayTrial);

        });
        return orderRepayTrialList;
    }

    /**
     * 获取原始分期信息
     */
    private OrdersInfo.PlanInfo getLoanPlan(RepayTrialBo repayTrialBo, RepayTrialOrderResp orderResp, RepayTrialPlanResp planResp) {
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        List<StageOrderWrapper> StageOrderWrappers = stageOrderWrapperList.stream().filter(stageOrderWrapper -> stageOrderWrapper.getOrderNo().equals(orderResp.getStageOrderNo())).collect(Collectors.toList());
        List<OrdersInfo.PlanInfo> planInfoList = StageOrderWrappers.get(0).getPlanInfoList();
        return planInfoList.stream().filter(planInfo -> planInfo.getStagePlanNo().equals(planResp.getStagePlanNo())).findFirst().get();
    }


}
