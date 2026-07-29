package cn.caijiajia.repayengine.service.repay.repaytrialformer;

import cn.caijiajia.feecalculator.common.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.bo.RepayTrialConfigs;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialOrderResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialPlanResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.fundconfig.common.constant.AccountingProcessConst;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bill.trial.RepayTrialResult;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayTrialContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.StageTrialBo;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRepayBizFlowRouteService;
import cn.caijiajia.repayengine.service.route.grayroute.GrayRouteOrderInfo;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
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
public class RepayTrialTool {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private IGrayRouteService grayRouteService;

    @Autowired
    private GrayRepayBizFlowRouteService grayRepayBizFlowRouteService;


    /**
     * 构建还款试算入参,此处还款分配试算未考虑优惠券，因优惠券类型取值不确定，后续有还款优惠券需求重点优化
     *
     * @param repayTrialBo
     *            repayTrialBo
     * @return RepaymentTrialReq
     */
    public RepaymentTrialReq buildRepaymentTrialReq(RepayTrialBo repayTrialBo) {
        RepaymentTrialReq repaymentTrialReq = new RepaymentTrialReq();
        repaymentTrialReq.setOverPayAmount(ObjectUtils.defaultIfNull(repayTrialBo.getOverPayAmount(), 0));
        repaymentTrialReq
            .setRepayDate(configs.getRepayDateMockConfig().get(repayTrialBo.getUid()) == null ? DateUtil.toDate(LocalDateTime.now()) : DateUtil
                .localDate2Date(DateUtil.toLocalDate(configs.getRepayDateMockConfig().get(repayTrialBo.getUid()))));
        repaymentTrialReq.setRepayAmount(repayTrialBo.getRepayAmount());
        repaymentTrialReq.setIsBill(RepayCategory.BILL == repayTrialBo.getRepayCategory());

        List<RepayTrialOrder> orders = buildRepayTrialOrders(repayTrialBo);
        repaymentTrialReq.setRepayTrialOrders(orders);

        return repaymentTrialReq;
    }

    private List<RepayTrialOrder> buildRepayTrialOrders(RepayTrialBo repayTrialBo) {
        List<RepayTrialOrder> orders = Lists.newArrayList();
        List<StageOrderWrapper> stageOrders = repayTrialBo.getStageOrderWrapperList();
        stageOrders.forEach(item -> {

            RepayTrialOrder repayTrialOrder = new RepayTrialOrder();
            repayTrialOrder.setOrderNo(item.getOrderNo());
            repayTrialOrder.setTotalStage(item.getTotalStage());
            repayTrialOrder.setBillCycle(item.getBillCycle());
            repayTrialOrder.setCapitalIrr(item.getCapitalIRR());
            repayTrialOrder.setHighestIrr(item.getFundFeeLimit());
            repayTrialOrder.setPrincipal(item.getPrincipal());
            repayTrialOrder.setAnnualFeeRate(NumberUtils.divide100(item.getAnnualFeeRate()));
            repayTrialOrder.setOriginalStagePlans(item.getPlanInfoList());
            // 灰度阶段内，取不到提前结清配置默认对客不减免，佳琪大佬已确认
            repayTrialOrder.setEarlySettleFeeRule(item.getEarlySettleFeeRule() == null
                ? AccountingProcessConst.EARLY_SETTLE_BY_FULL : item.getEarlySettleFeeRule());
            repayTrialOrder.setFirstInterestDate(item.getFirstInterestDate());
            repayTrialOrder.setBankEarlySettleInfo(getBankEarlySettleInfo(item));
            repayTrialOrder.setRepayStagePlans(
                ConvertUtils.convertByMapper(item.getStagePlanList(), RepayTrialPlan.class, modelMapper));

            RepayTrialConfigs repayTrialConfigs = buildRepayTrialConfigs(item);
            repayTrialOrder.setRepayTrialConfigs(repayTrialConfigs);
            orders.add(repayTrialOrder);
        });
        return orders;
    }

    private RepayTrialConfigs buildRepayTrialConfigs(StageOrderWrapper stageOrderWrapper) {
        RepayTrialConfigs repayTrialConfigs = new RepayTrialConfigs();
//        ProductConfigWrapper productConfigWrapper = stageOrderWrapper.getProductConfigWrapper();
//        if (productConfigWrapper != null) {
//            repayTrialConfigs.setIncomeOrder(productConfigWrapper.getIncomeOrderList());
//            repayTrialConfigs.setAllowCouponComponents(productConfigWrapper.getAllowCouponComponentList());
//            repayTrialConfigs.setAllowedCouponType(productConfigWrapper.getAllowedCouponTypeList());
//        }
        return repayTrialConfigs;
    }

    /**
     * 需要资方试算的资方，需要将该订单提前结清总金额 传给算费
     */
    private RepayTrialOrder.BankEarlySettleInfo getBankEarlySettleInfo(StageOrderWrapper stageOrderWrapper) {
        Integer bankTotalAmount = stageOrderWrapper.getBankEarlySettleTotalAmount();
        if (bankTotalAmount == null || bankTotalAmount <= 0) {
            return null;
        }

        RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = new RepayTrialOrder.BankEarlySettleInfo();
        Integer orderPrincipal =
            stageOrderWrapper.getStagePlanList().stream().mapToInt(StageOrderWrapper.StagePlan::getPrincipal).sum();

        Map<ComponentsEnum, Integer> bankAdjustedComponentMap = new HashMap<>();
        bankAdjustedComponentMap.put(ComponentsEnum.AMOUNT, bankTotalAmount);
        bankAdjustedComponentMap.put(ComponentsEnum.PRINCIPAL, orderPrincipal);
        bankAdjustedComponentMap.put(ComponentsEnum.FEE, bankTotalAmount - orderPrincipal);

        bankEarlySettleInfo.setBankAdjustedComponents(bankAdjustedComponentMap);
        bankEarlySettleInfo.setBankEarlySettle(Boolean.TRUE);

        return bankEarlySettleInfo;
    }

    /**
     * 构建返回
     */
    public RepayTrialResp buildRepayTrialResp(RepayTrialBo repayTrialBo, RepaymentTrialResp repaymentTrialResp) {
        List<RepayTrialResp.StageRepayTrial> stageRepayTrialList =
            getPlanRepayTrialList(repayTrialBo, repaymentTrialResp);
        return RepayTrialResp.builder().paymentTypeList(getPaymentTypeList(repayTrialBo, repaymentTrialResp))
            .repayAmount(repaymentTrialResp.getRealTotalAmount()).totalAmount(repaymentTrialResp.getRepayAmount())
                .rebateAmount(repaymentTrialResp.getRebateAmount())
            .uid(repayTrialBo.getUid()).bizSerial(repayTrialBo.getBizSerial()).planRepayTrialList(stageRepayTrialList)
            .originTotalPrincipal(
                stageRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial::getOriginPrincipal).sum())
            .originTotalInterest(
                stageRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial::getOriginInterest).sum())
            .originTotalFee(stageRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial::getOriginFee).sum())
            .originTotalLateFee(
                stageRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial::getOriginLateFee).sum())
            .originTotalWarrantyFee(
                stageRepayTrialList.stream().mapToInt(RepayTrialResp.StageRepayTrial::getOriginWarrantyFee).sum())
            .orderRepayTrialList(getOrderRepayTrialList(repayTrialBo, repaymentTrialResp)).build();
    }

    private List<RepayTrialResp.StageRepayTrial> getPlanRepayTrialList(RepayTrialBo repayTrialBo,
        RepaymentTrialResp repaymentTrialResp) {
        List<RepayTrialResp.StageRepayTrial> stageRepayTrialList = Lists.newArrayList();
        repaymentTrialResp.getRepaySplitDetails().forEach(repaySplitDetail -> {
            repaySplitDetail.getRepayTrialOrderResps().forEach(orderResp -> {
                orderResp.getRepayTrialPlanRespList().forEach(planResp -> {

                    OrdersInfo.PlanInfo plan = getLoanPlan(repayTrialBo, orderResp, planResp);
                    RepayTrialResp.StageRepayTrial stageRepayTrial =
                        RepayTrialResp.StageRepayTrial.builder().stageOrderNo(orderResp.getStageOrderNo())
                            .stagePlanNo(planResp.getStagePlanNo()).stageNo(planResp.getStageNo())
                            .totalAmount(planResp.getTotalAmount()).planRepayAmount(planResp.getAmount())
                            .principal(planResp.getPrincipal()).fee(IntegerUtil.valueof(planResp.getFee()))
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
                            // .welfareDetailList(getWelfareDetail(planResp)) // 目前没有减免，需要是在加，逻辑需重写
                            .build();

                    stageRepayTrialList.add(stageRepayTrial);
                });
            });
        });

        return stageRepayTrialList;
    }

    List<List<RepayTrialResp.PaymentType>> getPaymentTypeList(RepayTrialBo repayTrialBo,
        RepaymentTrialResp repaymentTrialResp) {
        List<RepaySplitDetail> repaySplitDetailList = repaymentTrialResp.getRepaySplitDetails();

        List<List<RepayTrialResp.PaymentType>> types = Lists.newArrayList();
        repaySplitDetailList.forEach(item -> {
            List<RepayTrialResp.PaymentType> paymentTypeList = Lists.newArrayList();
            if (item.getRealRepayAmount() != null && item.getRealRepayAmount() > 0) {
                RepayTrialResp.PaymentType paymentType = RepayTrialResp.PaymentType.builder()
                    .payemntAmount(item.getRealRepayAmount()).payType(PayType.DEBIT_CARD).build();
                paymentTypeList.add(paymentType);
            }
            if (item.getOverRepayAmount() != null && item.getOverRepayAmount() > 0) {
                RepayTrialResp.PaymentType paymentType =
                    RepayTrialResp.PaymentType.builder().payemntAmount(item.getOverRepayAmount())
                        .paymentId(repayTrialBo.getOverPayAccount()).payType(PayType.OVER_PAY).build();
                paymentTypeList.add(paymentType);
            }
            if (item.getCoupon() != null && item.getCouponDownAmount() > 0) {
                RepayTrialResp.PaymentType paymentType =
                    RepayTrialResp.PaymentType.builder().payemntAmount(item.getCouponDownAmount())
                        .paymentId(item.getCoupon().getCouponId()).payType(PayType.COUPON_PAY).build();
                paymentTypeList.add(paymentType);
            }
            types.add(paymentTypeList);
        });
        return types;
    }

    private List<RepayTrialResp.OrderRepayTrial> getOrderRepayTrialList(RepayTrialBo repayTrialBo,
        RepaymentTrialResp repaymentTrialResp) {

        Map<String, StageTrialBo> stageTrialBoMap = new HashMap<>();

        repaymentTrialResp.getRepaySplitDetails().forEach(repaySplitDetail -> {
            repaySplitDetail.getRepayTrialOrderResps().forEach(repayTrialOrder -> {
                StageTrialBo stageTrialBo =
                    StageTrialBo.builder().bankEarlySettleInfo(repayTrialOrder.getBankEarlySettleInfo())
                        .earlySettleFeeRule(repayTrialOrder.getEarlySettleFeeRule())
                        .earlySettle(repayTrialOrder.getIsEarlySettle()).build();
                stageTrialBoMap.put(repayTrialOrder.getStageOrderNo(), stageTrialBo);
            });
        });

        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = Lists.newArrayList();
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            StageTrialBo stageTrialBo = stageTrialBoMap.get(stageOrderWrapper.getOrderNo());
            RepayTrialResp.OrderRepayTrial orderRepayTrial = RepayTrialResp.OrderRepayTrial.builder()
                    .stageOrderNo(stageOrderWrapper.getOrderNo())
                    .totalStage(stageOrderWrapper.getTotalStage())
                    .bankEarlySettleAmount(stageOrderWrapper.getBankEarlySettleTotalAmount())
                    .earlySettle(stageTrialBo.getEarlySettle())
                    .bankEarlySettleInfo(stageTrialBo.getBankEarlySettleInfo())
                    .earlySettleFeeRule(stageTrialBo.getEarlySettleFeeRule())
                    .build();
            orderRepayTrialList.add(orderRepayTrial);

        });

        if (repaymentTrialResp instanceof RepayTrialResult) {
            Map<String, RepayTrialConfigsV2>  repayTrialConfig=((RepayTrialResult)repaymentTrialResp).getRepayTrialConfig();
            orderRepayTrialList.forEach(orderRepayTrial -> {
                orderRepayTrial.setRepayTrialConfig(repayTrialConfig.get(orderRepayTrial.getStageOrderNo()));
            });
        }
        return orderRepayTrialList;
    }

    /**
     * 获取原始分期信息
     */
    private OrdersInfo.PlanInfo getLoanPlan(RepayTrialBo repayTrialBo, RepayTrialOrderResp orderResp,
        RepayTrialPlanResp planResp) {
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        List<StageOrderWrapper> StageOrderWrappers = stageOrderWrapperList.stream()
            .filter(stageOrderWrapper -> stageOrderWrapper.getOrderNo().equals(orderResp.getStageOrderNo()))
            .collect(Collectors.toList());
        List<OrdersInfo.PlanInfo> planInfoList = StageOrderWrappers.get(0).getPlanInfoList();
        return planInfoList.stream().filter(planInfo -> planInfo.getStagePlanNo().equals(planResp.getStagePlanNo()))
            .findFirst().get();
    }

    public Boolean needRepayTrial(RepayTrialContext repayContext) {
        List<GrayRouteOrderInfo> orderInfos = Lists.newArrayList();
        List<String> stageOrderNoList = Lists.newArrayList();
        repayContext.getBo().getStageOrderWrapperList().forEach(stageOrderWrapper -> {
            GrayRouteOrderInfo grayRouteOrderInfo =
                GrayRouteOrderInfo.builder().firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                    .bankAssertIdList(Lists.newArrayList(new StringBuffer(stageOrderWrapper.getBank().name())
                        .append("-").append(stageOrderWrapper.getAssetId()).toString()))
                    .repaymentBankList(Lists.newArrayList(stageOrderWrapper.getBank().name())).build();
            stageOrderNoList.add(stageOrderWrapper.getOrderNo());
            orderInfos.add(grayRouteOrderInfo);
        });
        Boolean needRepayTrial = grayRepayBizFlowRouteService.repayUseBizFlow(configs, repayContext.getUid(),
            repayContext.getRepayWay().name(), repayContext.getRepayType().name(), orderInfos);

        Boolean isAnyRepayTrail = grayRouteService.switchForRepayAny(repayContext.getUid(), stageOrderNoList);
        return BooleanUtils.isTrue(needRepayTrial || isAnyRepayTrail);
    }

}
