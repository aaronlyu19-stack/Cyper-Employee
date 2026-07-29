package cn.caijiajia.repayengine.service.repaytrial.service;

import cn.caijiajia.feecalculator.common.bo.DiscountCoupon;
import cn.caijiajia.feecalculator.common.bo.RepaySplitDetail;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialOrderResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialPlanResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v2.bo.RepayTrialConfigsV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.AssetOrderResps;
import cn.caijiajia.feecalculator.common.v2.resp.repay.AssetPlanResps;
import cn.caijiajia.feecalculator.common.v2.resp.repay.AssetSplitDetails;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.repayengine.client.feign.FeecalculatorClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialPlanListComponentVo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.trial.RepayTrialResult;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.AssetBankConfig;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialTool;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV2Tool;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/26
 */
@Slf4j
@Service
public class RepayFeeCalculatorTrialService {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private FeecalculatorClient feecalculatorClient;

    @Autowired
    private RepayTrialTool repayTrialTool;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private FundConfig fundConfig;

    @Autowired
    private LoanClient loanClient;

    @Autowired
    private RepayFeeCalculatorTrialService repayFeeCalculatorTrialService;

    @Autowired
    private IGrayRouteService grayRouteService;

    @Autowired
    private RepayTrialV2Tool repayTrialV2Tool;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private Configs configs;

    public List<StageOrderWrapper> getStageOrderWrapperIsEarlySettle(RepayTrialBo repayTrialBo) {
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        // 获取订单是否提前结清
        RepaymentTrialResp repaymentTrialResp = fcRepayTrialForEarlySettleTag(repayTrialBo);

        List<RepaySplitDetail> repaySplitDetailList = repaymentTrialResp.getRepaySplitDetails();
        repaySplitDetailList.forEach(repaySplitDetail -> {
            List<RepayTrialOrderResp> repayTrialOrderResps = repaySplitDetail.getRepayTrialOrderResps();
            Map<String, RepayTrialOrderResp> repayTrialOrderRespMap = repayTrialOrderResps.stream().collect(Collectors.toMap(RepayTrialOrderResp::getStageOrderNo, Function.identity()));
            if (!repayTrialOrderRespMap.isEmpty()) {
                stageOrderWrapperList.forEach(stageOrderWrapper -> {
                    RepayTrialOrderResp repayTrialOrder = repayTrialOrderRespMap.get(stageOrderWrapper.getOrderNo());
                    if (repayTrialOrder != null) {
                        stageOrderWrapper.setIsEarlySettle(repayTrialOrder.getIsEarlySettle());
                    }
                });
            }
        });
        return stageOrderWrapperList;
    }

    /**
     * 调用feeCalculator-是否提前结清-判断行为
     * 如果是判断行为，则还款试算时 repayAmount 用待还分期的应还款金额总和（尹佳琪，侯俊）
     */
    private RepaymentTrialResp fcRepayTrialForEarlySettleTag(RepayTrialBo repayTrialBo) {
        RepaymentTrialReq repaymentTrialReq = repayTrialTool.buildRepaymentTrialReq(repayTrialBo);
        long bgRepayTrial = repayTrialBo.getStageOrderWrapperList().stream()
                .filter(stageOrderWrapper -> configFunctions.fcRepayTrialActAndResultDiscriminated(stageOrderWrapper.getBank()))
                .count();
        if (bgRepayTrial > 0) {
            AtomicInteger repayAmount = new AtomicInteger(0);
            repaymentTrialReq.getRepayTrialOrders().forEach(repayTrialOrder -> {
                repayAmount.addAndGet(repayTrialOrder.getRepayStagePlans().stream().mapToInt(RepayTrialPlan::getLeftAmount).sum());
            });
            repaymentTrialReq.setRepayAmount(repayAmount.get());
        }
        return repayFeeCalculatorTrialService.repayAllocateTrial(repayTrialBo, repaymentTrialReq);
    }

    /**
     * 还款试算统一出口，兼容新试算接口灰度
     *
     * @param repayTrialBo
     * @param repaymentTrialReq
     * @return
     */
    public RepaymentTrialResp repayAllocateTrial(RepayTrialBo repayTrialBo, RepaymentTrialReq repaymentTrialReq) {
        Boolean inLoanProxyV2Gray = Boolean.FALSE;
        String uid = repayTrialBo.getUid();
        RepayCategory repayCategory = repayTrialBo.getRepayCategory();
        List<StageOrderWrapper> stageOrderWrapperList = repayTrialBo.getStageOrderWrapperList();
        if (ObjectUtils.isNotEmpty(repayCategory)) {
            inLoanProxyV2Gray = grayRouteService.switchForGrayRepayTrial(uid, RepayCategory.isBill(repayCategory) ? "BILL" : "ORDER");
        }
        //分期制，uid不在V2灰度内且资方支持试算3.0
        boolean repaymentTrialV3Supported = stageOrderWrapperList.stream().allMatch(stageOrderWrapper -> AssetBankConfig.repaymentTrialV3Supported(stageOrderWrapper.getBank(), stageOrderWrapper.getAssetId(), configs));
        if (RepayCategory.isStage(repayCategory) && BooleanUtils.isFalse(inLoanProxyV2Gray) && repaymentTrialV3Supported) {
            RepayApplyBo repayApplyBo = RepayApplyBo.builder().uid(uid).repayWay(repayTrialBo.getRepayWay()).repayApplyDate(repayTrialBo.getRepayDate()).build();
            BaseRepaymentBill repaymentBill = repayTrialBo.getCurrentRepaymentBill();
            if (repaymentBill == null) {
                repaymentBill = new ByStagePlanRepaymentBill();
                repaymentBill.setRepaymentBillNo(repayTrialBo.getBizSerial());
                repaymentBill.setRepayAmount(ObjectUtils.defaultIfNull(repayTrialBo.getRepayAmount(), 0));
            }
            List<StageOrderItem> stageOrderItemList = stageOrderWrapperList.stream()
                    .map(stageOrderWrapper -> StageOrderItem.builder()
                            .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                            .stagePlanItemList(ConvertUtils.convertByMapper(stageOrderWrapper.getStagePlanList(), StagePlanItem.class, modelMapper)).build())
                    .collect(Collectors.toList());
            repaymentBill.setStageOrderItemList(stageOrderItemList);
            RepayTrialV3Resp repayTrialV3Resp = repayTrialService.repayTrialV3(repaymentBill, repayApplyBo,repayTrialBo.getSceneCode());
            repayTrialBo.setRepayTrialV3Result(repayTrialV3Resp);
            repayTrialBo.setRepayTrialV3StrategyUsedFlag(true);
            return buildRepaymentTrialResp(repayTrialV3Resp);
        }
        //将老试算接口转换成新试算接口调用新核心
        RepaymentTrialReqV2 repaymentTrialReqV2 = repayTrialV2Tool.buildRepaymentTrialReqV2(uid, stageOrderWrapperList, repaymentTrialReq);
        repaymentTrialReqV2.setUid(uid);
        repaymentTrialReqV2.setBizSerialNo(repayTrialBo.getBizSerial());
        repaymentTrialReqV2.setFlowScene(repayTrialBo.getSceneCode());
        //兼容还享花优惠券的问题
        repaymentTrialReqV2.setCoupon(ConvertUtils.convertByMapper(repaymentTrialReq.getCoupon(), cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon.class, modelMapper));
        RepaymentTrialRespV2 repaymentTrialRespV2 = feecalculatorClient.repayTrialV2(repaymentTrialReqV2);
        //将V2接口试算结果转换成和V1一致后返回
        return buildRepaymentTrialResp(repaymentTrialRespV2);

    }

    /**
     * 还款试算结果转换，解决 feecalculator 新老版本接口参数对象不同的问题
     */
    public RepaymentTrialResp buildRepaymentTrialResp(RepaymentTrialRespV2 repaymentTrialRespV2) {
        List<RepaySplitDetail> repaySplitDetailList = Lists.newArrayList();
        Map<String, RepayTrialConfigsV2> repayTrialConfig = Maps.newHashMap();
        AtomicInteger refundAmt = new AtomicInteger(0);
        repaymentTrialRespV2.getRepaySplitDetails().forEach(item -> {
            RepaySplitDetail repaySplitDetail =
                    RepaySplitDetail.builder().coupon(buildDiscountCoupon(item.getCoupon()))
                            .couponDownAmount(item.getCouponDownAmount()).overRepayAmount(item.getOverRepayAmount())
                            .realRepayAmount(item.getRealRepayAmount()).repayTrialOrderResps(ConvertUtils
                            .convertByMapper(item.getRepayTrialOrderResps(), RepayTrialOrderResp.class, modelMapper))
                            .build();
            item.getRepayTrialOrderResps().forEach(repayTrialOrderResp -> {
                repayTrialConfig.putIfAbsent(repayTrialOrderResp.getStageOrderNo(), repayTrialOrderResp.getRepayTrialConfig());
                refundAmt.addAndGet(repayTrialOrderResp.getRefundAmount());
            });
            repaySplitDetailList.add(repaySplitDetail);
        });
        RepayTrialResult repayTrialResult = new RepayTrialResult();
        repayTrialResult.setRepayTrialConfig(repayTrialConfig);
        repayTrialResult.setRealTotalAmount(repaymentTrialRespV2.getRealTotalAmount());
        repayTrialResult.setRepayAmount(repaymentTrialRespV2.getRepayAmount());
        repayTrialResult.setRebateAmount(repaymentTrialRespV2.getRebateValue());
        repayTrialResult.setRefundAmount(refundAmt.get());
        repayTrialResult.setTotalAmount(repaymentTrialRespV2.getTotalAmount());
        repayTrialResult.setRepaySplitDetails(repaySplitDetailList);
        repayTrialResult.setRepayTrialPlanListComponentMap(buildRepayTrialRespByAssetId(repaymentTrialRespV2.getRepaySplitDetails()));
        return repayTrialResult;

    }

    public RepaymentTrialResp buildRepaymentTrialResp(RepayTrialV3Resp repayTrialV3Resp) {
        List<RepaySplitDetail> repaySplitDetailList = Lists.newArrayList();
        Map<String, RepayTrialConfigsV2> repayTrialConfig = Maps.newHashMap();
        Map<String, Integer> realTotEarlySettleFeeMap = Maps.newHashMap();
        Map<String, Integer> realTotCouponDownAmtMap = Maps.newHashMap();

        List<RepayTrialOrderResp> repayTrialOrderRespList = repayTrialV3Resp.getStageOrderRepayComponentList().stream().map(item -> {
            realTotEarlySettleFeeMap.put(item.getStageOrderNo(),item.getRealTotEarlySettleFee());
            realTotCouponDownAmtMap.put(item.getStageOrderNo(),item.getRealTotCouponDownAmt());
            Map<String, List<RepayTrialV3Resp.StagePlanRepayComponent>> stagePlanRepayComponentByStageNoMap = item.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getStagePlanNo));
            //分期计划还款成分
            List<RepayTrialPlanResp> repayTrialPlanRespList = item.getStagePlanRepayComponentList().stream()
                    .map(stagePlanItem -> calcStagePlanTrial(stagePlanItem, stagePlanRepayComponentByStageNoMap.get(stagePlanItem.getStagePlanNo())))
                    .collect(Collectors.toList());

            //还款试算结果
            RepayTrialOrderResp repayTrialOrderResp = RepayTrialOrderResp.builder()
                    .stageOrderNo(item.getStageOrderNo())
                    .totalAmount(item.getRepayAmount())
                    .repayAmount(item.getRepayAmount())
                    .isAllPlanPayOff(item.getStagePlanRepayComponentList().stream().allMatch(component -> BooleanUtils.isTrue(component.getPlanAllPayOff())))
                    .isEarlySettle(item.getEarlySettleType().isEarlySettle())
                    .repayTrialPlanRespList(repayTrialPlanRespList)
                    .build();
            //还款试算规则
            if (repayTrialV3Resp.getRepayTrialOrderConfigs() != null) {
                JSONObject orderConfigsJSON = (JSONObject) repayTrialV3Resp.getRepayTrialOrderConfigs().get(repayTrialOrderResp.getStageOrderNo());
                if (orderConfigsJSON != null) {
                    RepayTrialConfigsV2 trialConfigsV2 = JSON.parseObject(orderConfigsJSON.toJSONString(), RepayTrialConfigsV2.class);
                    trialConfigsV2.setEarlySettleFeeRule(orderConfigsJSON.getString("earlySettleFeeRule"));
                    repayTrialConfig.putIfAbsent(repayTrialOrderResp.getStageOrderNo(), trialConfigsV2);
                }
            }
            return repayTrialOrderResp;
        }).collect(Collectors.toList());

        RepaySplitDetail repaySplitDetail = RepaySplitDetail.builder()
                .realRepayAmount(repayTrialV3Resp.getRepayAmount())
                .repayTrialOrderResps(repayTrialOrderRespList)
                .build();
        repaySplitDetailList.add(repaySplitDetail);

        RepayTrialResult repayTrialResult = new RepayTrialResult();
        repayTrialResult.setRepayTrialConfig(repayTrialConfig);
        repayTrialResult.setRealTotalAmount(repaySplitDetail.getRealRepayAmount());
        repayTrialResult.setRepayAmount(repaySplitDetail.getRealRepayAmount());
        repayTrialResult.setRebateAmount(repayTrialV3Resp.getRebateAmount());
        repayTrialResult.setRefundAmount(repayTrialV3Resp.getRefundAmount());
        repayTrialResult.setTotalAmount(repaySplitDetail.getRealRepayAmount());
        repayTrialResult.setRepaySplitDetails(repaySplitDetailList);
        repayTrialResult.setRepayTrialPlanListComponentMap(Maps.newHashMap());
        repayTrialResult.setRealTotCouponDownAmtMap(realTotCouponDownAmtMap);
        repayTrialResult.setRealTotEarlySettleFeeMap(realTotEarlySettleFeeMap);
        return repayTrialResult;
    }

    private RepayTrialPlanResp calcStagePlanTrial(RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent, List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList) {
        Map<ComponentsEnum, RepayComponentInfo> componentMap = stagePlanRepayComponentList.stream()
                .map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(RepayComponentInfo::getComponentsEnum, Function.identity()));
        RepayTrialPlanResp planInfo = RepayTrialPlanResp.builder()
                .stageNo(stagePlanRepayComponent.getStageNo())
                .stagePlanNo(stagePlanRepayComponent.getStagePlanNo())
                .build();
        planInfo.setPrincipal(calcPlanComponent(ComponentsEnum.PRINCIPAL, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setFee(calcPlanComponent(ComponentsEnum.FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setWarrantyFee(calcPlanComponent(ComponentsEnum.WARRANTY_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setLateFee(calcPlanComponent(ComponentsEnum.LATE_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setInterest(calcPlanComponent(ComponentsEnum.INTEREST, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setEarlySettleFee(calcPlanComponent(ComponentsEnum.EARLY_SETTLE_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setMerchantFee(calcPlanComponent(ComponentsEnum.MERCHANT_FEE, RepayComponentInfo::getRepayAmount, componentMap));
        planInfo.setCalcEarlySettlePrincipal(planInfo.getPrincipal() + planInfo.getFee());

        planInfo.setTotalAmount(componentMap.values().stream()
                .mapToInt(RepayComponentInfo::getRepayAmount)
                .sum());
        planInfo.setAmount(planInfo.getTotalAmount());
        return planInfo;
    }

    private int calcPlanComponent(ComponentsEnum componentsEnum, Function<RepayComponentInfo, Integer> function, Map<ComponentsEnum, RepayComponentInfo> componentMap) {
        RepayComponentInfo componentInfo = componentMap.get(componentsEnum);
        if (componentInfo == null) {
            return 0;
        }
        return intValue(function.apply(componentInfo));
    }

    private int intValue(Integer value) {
        return NumberUtils.intValue(value);
    }

    private Map<String, Map<String, RepayTrialPlanListComponentVo>> buildRepayTrialRespByAssetId(List<cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail> repaySplitDetails) {
        Map<String, Map<String, RepayTrialPlanListComponentVo>> map = Maps.newHashMap();
        for (cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail repaySplitDetail : repaySplitDetails) {
            cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon coupon = repaySplitDetail.getCoupon();
            if (coupon == null) {
                map.put("", buildVoMapByAssetId(repaySplitDetail));
                continue;
            }
            map.put(coupon.getCouponId(), buildVoMapByAssetId(repaySplitDetail));
        }
        return map;
    }

    private Map<String, RepayTrialPlanListComponentVo> buildVoMapByAssetId(cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail repaySplitDetail) {
        if (repaySplitDetail.getRepayTrialAssetDetails() == null) {
            return Maps.newHashMap();
        }
        return repaySplitDetail.getRepayTrialAssetDetails().entrySet().stream()
                .map(item -> buildRepayTrialPlanListComponentVo(item.getKey(), repaySplitDetail, item.getValue()))
                .collect(Collectors.toMap(item -> item.getAssetBank() + "-" + item.getAssetId(), Function.identity()));
    }

    private RepayTrialPlanListComponentVo buildRepayTrialPlanListComponentVo(String bankAssetId, cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail repaySplitDetail, AssetSplitDetails assetSplitDetails) {
        RepayTrialPlanListComponentVo vo = new RepayTrialPlanListComponentVo();
        List<RepayTrialResp.PaymentType> paymentTypeList = buildPaymentTypeList(repaySplitDetail, assetSplitDetails);
        String[] arr = StringUtils.split(bankAssetId, "-");
        vo.setPaymentTypeList(paymentTypeList);
        vo.setAssetBank(Enums.getIfPresent(BankEnum.class, arr[0]).toJavaUtil().orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.ENUM_CAST_EXCEPTION)));
        vo.setAssetId(joinAssetId(arr));
        vo.setStagePlanRepayComponentList(buildStagePlanRepayComponentList(assetSplitDetails));
        vo.setRepayAmount(paymentTypeList.stream().mapToInt(RepayTrialResp.PaymentType::getPayemntAmount).sum());
        return vo;
    }

    private static String joinAssetId(String[] arr) {
        if (arr.length == 2) {
            return arr[1];
        }
        String[] arr2 = new String[arr.length - 1];
        System.arraycopy(arr, 1, arr2, 0, arr.length - 1);
        return StringUtils.join(arr2, "-");
    }

    private List<StagePlanRepayComponent> buildStagePlanRepayComponentList(AssetSplitDetails assetSplitDetails) {
        List<StagePlanRepayComponent> res = Lists.newArrayList();
        for (AssetOrderResps assetOrderResp : assetSplitDetails.getAssetOrderResps()) {
            for (AssetPlanResps assetPlanResp : assetOrderResp.getAssetPlanResps()) {
                res.add(StagePlanRepayComponent.builder()
                        .stageOrderNo(assetOrderResp.getStageOrderNo())
                        .stagePlanNo(assetPlanResp.getStagePlanNo())
                        .stageNo(assetPlanResp.getStageNo())
                        .build());
            }
        }
        return res;
    }

    private List<RepayTrialResp.PaymentType> buildPaymentTypeList(cn.caijiajia.feecalculator.common.v2.bo.RepaySplitDetail repaySplitDetail, AssetSplitDetails assetSplitDetails) {
        List<RepayTrialResp.PaymentType> paymentTypeList = Lists.newArrayList();
        if (assetSplitDetails.getCouponDownAmount() != null && assetSplitDetails.getCouponDownAmount() > 0) {
            RepayTrialResp.PaymentType paymentType = new RepayTrialResp.PaymentType();
            paymentType.setPaymentId(repaySplitDetail.getCoupon().getCouponId());
            paymentType.setPayType(calcCouponPayType(repaySplitDetail.getCoupon().getCouponTypeEnum()));
            paymentType.setPayemntAmount(assetSplitDetails.getCouponDownAmount());
            paymentTypeList.add(paymentType);
        }
        if (assetSplitDetails.getOverRepayAmount() != null && assetSplitDetails.getOverRepayAmount() > 0) {
            RepayTrialResp.PaymentType paymentType = new RepayTrialResp.PaymentType();
            paymentType.setPayType(PayType.OVER_PAY);
            paymentType.setPayemntAmount(assetSplitDetails.getOverRepayAmount());
            paymentTypeList.add(paymentType);
        }
        if (assetSplitDetails.getCardRepayAmount() != null && assetSplitDetails.getCardRepayAmount() > 0) {
            RepayTrialResp.PaymentType paymentType = new RepayTrialResp.PaymentType();
            paymentType.setPayType(PayType.DEBIT_CARD);
            paymentType.setPayemntAmount(assetSplitDetails.getCardRepayAmount());
            paymentTypeList.add(paymentType);
        }
        return paymentTypeList;
    }

    private PayType calcCouponPayType(CouponTypeEnum couponTypeEnum) {
        switch (couponTypeEnum) {
            case REPAY_INTEREST:
                return PayType.COUPON_PAY;
            case REPAY_INTEREST_DISCOUNT:
                return PayType.DEDUCT_PAY;
            default:
                RE_LOG.warn(null, "优惠券类型有误，请检查：" + couponTypeEnum);
                return PayType.COUPON_PAY;
        }
    }

    private DiscountCoupon buildDiscountCoupon(cn.caijiajia.feecalculator.common.v2.bo.DiscountCoupon coupon) {
        if (coupon == null) {
            return null;
        }
        DiscountCoupon disCountCoupon = new DiscountCoupon();
        BeanUtils.copyProperties(coupon, disCountCoupon);
        return disCountCoupon;
    }


    /**
     * 兼容逻辑，航母上线结束后可以删除 http://jira.caijj.net/browse/JYLC-1144
     * 资方无保费时，试算入参资金成本字段(capitalIrr)传`null`，否则维持现有逻辑不变
     */
    public void refreshCapitalIrrIfWarrantyFeeExist(String uid, RepayTrialOrder repayTrialOrder) {
        List<StageOrderWrapper> orderWrappers =
                loanClient.getOrderDetailByConditions(uid, null, Lists.newArrayList(repayTrialOrder.getOrderNo()), null);

        if (CollectionUtils.isNotEmpty(orderWrappers) && orderWrappers.get(0) != null) {
            String assetKey = new StringBuilder(orderWrappers.get(0).getBank().name())
                    .append(Constant.MIDDLE_LINE_SPLIT_CHAR).append(orderWrappers.get(0).getAssetId()).toString();
            if (!fundConfig.isWarrantyFeeContained(assetKey)) {
                repayTrialOrder.setCapitalIrr(null);
            }
        }
    }

    /**
     * 兼容逻辑：入账试算V2接口需要通过 repayengine 透传其还款试算相关结果
     * http://jira.caijj.net/browse/JYLC-1113
     */
    public HashMap<String, RepayTrialConfigsV2> refreshRepayTrialConfigs(RepayApplyContext repayContext) {
        HashMap<String, Object> jsonObjectMap = Maps.newHashMap();
        HashMap<String, RepayTrialConfigsV2> repayTrialConfigs = Maps.newHashMap();
        repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> {
            if (repaymentBill.getDeductBillExtInfo() != null && repaymentBill.getDeductBillExtInfo().getRepayTrialConfigs() != null) {
                JSONObject jsonObject = JSONObject.parseObject(repaymentBill.getDeductBillExtInfo().getRepayTrialConfigs());
                jsonObjectMap.putAll(jsonObject);
            }
        });
        jsonObjectMap.forEach((k, v) -> {
            if (v instanceof JSON) {
                RepayTrialConfigsV2 repayTrialConfig = JSON.toJavaObject((JSON) v, RepayTrialConfigsV2.class);
                repayTrialConfigs.putIfAbsent(k, (RepayTrialConfigsV2) repayTrialConfig);
            }
        });
        return repayTrialConfigs;
    }
}
