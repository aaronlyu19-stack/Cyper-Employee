package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.bo.trail.TrailCommonReq;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.service.ProductConfigService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV2;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-06 19:53
 **/

@Service
@Slf4j
public class ManualDeductTrailService {

    private static final List<String> FOCUS_WARRANTY_ASSET_IDS = Lists.newArrayList(
            "FOCUS_LOAN_JDJQ_ZHX_FDB","FOCUS_LOAN_ZHX_FDB","FOCUS_LOAN_ZHX","FOCUS_LOAN_ZHX_LHHK"
    );

    @Autowired
    private cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3  repayTrialFeignClientV3;

    @Autowired
    private RepayTrialFeignClientV2 repayTrialFeignClientV2;
    @Autowired
    private EnjoyTrialService enjoyTrialService;
    @Autowired
    private ProductConfigService productConfigService;

    public RepaymentTrialRespV3 repayTrialFeignClientV3(TrailCommonReq trailCommonReq, List<TrailOrderInfo> orderInfoList, Integer submitRepayAmount){

        Map<String, OrdersInfo> ordersInfoMap = trailCommonReq.getOrdersInfoMap();
        List<TrailOrderInfo> normalOrderInfo = orderInfoList.stream()
                .filter(it -> !BankEnum.CCICBANK.name().equals(ordersInfoMap.get(it.getOrderNo()).getBank())).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(normalOrderInfo)){
            return null;
        }
        Map<String, OrdersInfo.PlanInfo> planInfoMap = trailCommonReq.getPlanInfoMap();
        Map<String, List<TrailOrderInfo>> mapTrailOrderInfo = normalOrderInfo.stream().collect(Collectors.groupingBy(TrailOrderInfo::getOrderNo));
        List<RepaymentOrderV3> orderList = new ArrayList<>();
        mapTrailOrderInfo.forEach((k,v) ->{
            RepaymentOrderV3 repaymentOrderV3 = new RepaymentOrderV3();
            repaymentOrderV3.setOrderNo(k);
            repaymentOrderV3.setUid(trailCommonReq.getUid());

            List<RepaymentStagePlanV3> repayStagePlanList = new ArrayList<>();
            v.forEach(item->{
                RepaymentStagePlanV3 stagePlanV3 = new RepaymentStagePlanV3();
                stagePlanV3.setStagePlanNo(item.getStagePlanNo());
                stagePlanV3.setStageNo(planInfoMap.get(item.getStagePlanNo()).getStageNo());
                repayStagePlanList.add(stagePlanV3);

            });
            repaymentOrderV3.setRepayStagePlanList(repayStagePlanList);
            orderList.add(repaymentOrderV3);

        });
        RepaymentTrialReqV3 repaymentTrialReqV3 = new RepaymentTrialReqV3();
        repaymentTrialReqV3.setUid(trailCommonReq.getUid());
        repaymentTrialReqV3.setRepayDate(trailCommonReq.getTrailDate());
        repaymentTrialReqV3.setTrialType(TrialTypeEnum.BY_ORDER);
        repaymentTrialReqV3.setRepayAmount(0);
        if(submitRepayAmount != null && submitRepayAmount >0){
            repaymentTrialReqV3.setRepayAmount(submitRepayAmount);
            repaymentTrialReqV3.setTrialType(TrialTypeEnum.BY_AMOUNT);
        }
        repaymentTrialReqV3.setOrderList(orderList);
        JSONObject extraInfo = getExtraInfo(trailCommonReq);
        repaymentTrialReqV3.setExtraInfo(extraInfo);
        return repayTrialFeignClientV3.repayTrial(repaymentTrialReqV3);

    }

    private JSONObject getExtraInfo(TrailCommonReq trailCommonReq) {
        JSONObject extraInfo = trailCommonReq.getExtraInfo();

/*******************************************还款试算灰度临时代码，全开后废弃*************************************************/
        boolean containFreeRepay = trailCommonReq.getOrdersInfoMap().values().stream().map(OrdersInfo::getProductCd).anyMatch(productCds -> productConfigService.isFreeRepayProduct(productCds));
        boolean containFocusWarranty = trailCommonReq.getOrdersInfoMap().values().stream().map(OrdersInfo::getAssetId).anyMatch(FOCUS_WARRANTY_ASSET_IDS::contains);
        log.info("uid:{},试算V4版本灰度：containFreeRepay:{},containFocusWarranty:{}", trailCommonReq.getUid(), containFreeRepay, containFocusWarranty);
        if (!containFreeRepay && !containFocusWarranty) {
            JSONObject trialV4Ext = enjoyTrialService.getRepayTrialGrayV4(trailCommonReq.getUid(), false);
            if (trialV4Ext != null ) {
                if (extraInfo != null) {
                    extraInfo.putAll(trialV4Ext);
                } else {
                    extraInfo = trialV4Ext;
                }
            }
        }
/*******************************************还款试算灰度临时代码，全开后废弃*************************************************/
        return extraInfo;
    }

    public RepaymentTrialRespV2 repaymentTrialV2(TrailCommonReq trailCommonReq, List<TrailOrderInfo> orderInfoList, Integer submitRepayAmount){
        Map<String, OrdersInfo> ordersInfoMap = trailCommonReq.getOrdersInfoMap();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = trailCommonReq.getPlanInfoMap();
        //大地订单

        List<TrailOrderInfo> dadiOrderInfo = orderInfoList.stream()
                .filter(it -> BankEnum.CCICBANK.name().equals(ordersInfoMap.get(it.getOrderNo()).getBank())).collect(Collectors.toList());

        if(CollectionUtils.isEmpty(dadiOrderInfo)){
            return null;
        }
        Integer repayAmount = 0;
        List<RepayTrialOrderV2> repayTrialOrders = new ArrayList<>();
        Map<String, List<TrailOrderInfo>> dadiTrailOrderInfo = dadiOrderInfo.stream().collect(Collectors.groupingBy(TrailOrderInfo::getOrderNo));
        dadiTrailOrderInfo.forEach((k,v) ->{
            OrdersInfo ordersInfo = ordersInfoMap.get(k);
            RepayTrialOrderV2 trialOrderV2 = new RepayTrialOrderV2();
            trialOrderV2.setOrderNo(k);
            trialOrderV2.setProductCd(ordersInfo.getProductCd());
            trialOrderV2.setProductSubCd(ordersInfo.getProductCd());
            trialOrderV2.setBank(ordersInfo.getBank());
            trialOrderV2.setAssetId(ordersInfo.getAssetId());
            trialOrderV2.setAnnualFeeRate(ordersInfo.getAnnualFeeRate());
            trialOrderV2.setCapitalIrr(ordersInfo.getCapitalIRR());
            trialOrderV2.setFirstInterestDate(ordersInfo.getFirstInterestDate());

            List<RepayTrialPlan> repayStagePlans = new ArrayList<>();
            v.forEach(item ->{
                OrdersInfo.PlanInfo planInfo = planInfoMap.get(item.getStagePlanNo());
                RepayTrialPlan trialPlan = new RepayTrialPlan();
                trialPlan.setStagePlanNo(item.getStagePlanNo());
                trialPlan.setStageNo(planInfo.getStageNo());
                trialPlan.setRepaymentDate(planInfo.getRepaymentDate());
                trialPlan.setPrincipal(planInfo.getPrincipal());
                trialPlan.setLeftPrincipal(planInfo.getLeftPrincipal());
                trialPlan.setFee(planInfo.getFee());
                trialPlan.setLeftFee(planInfo.getLeftFee());
                trialPlan.setLateFee(planInfo.getLateFee());
                trialPlan.setLeftLateFee(planInfo.getLeftLateFee());
                trialPlan.setInterest(planInfo.getInterest());
                trialPlan.setLeftInterest(planInfo.getLeftInterest());
                trialPlan.setEarlySettleFee(planInfo.getPrepaymentFee());
                trialPlan.setLeftEarlySettleFee(planInfo.getLeftPrepaymentFee());
                trialPlan.setWarrantyFee(planInfo.getWarrantyFee());
                trialPlan.setLeftWarrantyFee(planInfo.getLeftWarrantyFee());
                trialPlan.setAmount(planInfo.getAmount());
                trialPlan.setLeftAmount(planInfo.getLeftAmount());
                repayStagePlans.add(trialPlan);

            });

            trialOrderV2.setRepayStagePlans(repayStagePlans);
            trialOrderV2.setTotalStage(ordersInfo.getStage());
            trialOrderV2.setPrincipal(ordersInfo.getPrincipal());
            //原始分期
            List<RepayStagePlanBo> originalStagePlans = new ArrayList<>();
            ordersInfo.getPlanInfoList().forEach(item ->{
                RepayStagePlanBo repayStagePlanBo = new RepayStagePlanBo();
                repayStagePlanBo.setStagePlanNo(item.getStagePlanNo());
                repayStagePlanBo.setFee(item.getFee());
                repayStagePlanBo.setInterest(item.getInterest());
                repayStagePlanBo.setLateFee(item.getLateFee());
                repayStagePlanBo.setPrincipal(item.getPrincipal());
                repayStagePlanBo.setRepaidAt(item.getRepaidAt());
                repayStagePlanBo.setRepaymentDate(item.getRepaymentDate());
                repayStagePlanBo.setAmount(item.getAmount());
                repayStagePlanBo.setStageNo(item.getStageNo());
                repayStagePlanBo.setLeftPrincipal(item.getLeftPrincipal());
                repayStagePlanBo.setLeftFee(item.getLeftFee());
                repayStagePlanBo.setLeftInterest(item.getLeftInterest());
                repayStagePlanBo.setLeftLateFee(item.getLeftLateFee());
                repayStagePlanBo.setLeftAmount(item.getLeftAmount());
                repayStagePlanBo.setPrepaymentFee(item.getPrepaymentFee());
                repayStagePlanBo.setLeftPrepaymentFee(item.getLeftPrepaymentFee());
                repayStagePlanBo.setWarrantyFee(item.getWarrantyFee());
                repayStagePlanBo.setLeftWarrantyFee(item.getLeftWarrantyFee());
                repayStagePlanBo.setCompoundInterest(item.getCompoundInterest());
                repayStagePlanBo.setLeftCompoundInterest(item.getLeftCompoundInterest());
                originalStagePlans.add(repayStagePlanBo);

            });

            trialOrderV2.setOriginalStagePlans(originalStagePlans);
            trialOrderV2.setCalculatorVersion(ordersInfo.getCalculatorVersion());
            trialOrderV2.setSettleConfigs(ordersInfo.getSettleConfigs());

            repayTrialOrders.add(trialOrderV2);
        });

        for (TrailOrderInfo it : dadiOrderInfo) {
            repayAmount = repayAmount + planInfoMap.get(it.getStagePlanNo()).getLeftAmount();
        }

        RepaymentTrialReqV2 repaymentTrialReqV2 = new RepaymentTrialReqV2();
        repaymentTrialReqV2.setRepayTrialOrders(repayTrialOrders);
        repaymentTrialReqV2.setRepayDate(trailCommonReq.getTrailDate());
        repaymentTrialReqV2.setRepayAmount(repayAmount);
        if(submitRepayAmount != null){
            repaymentTrialReqV2.setRepayAmount(submitRepayAmount);
        }
        repaymentTrialReqV2.setOverPayAmount(0);
        repaymentTrialReqV2.setIsBill(false);
        repaymentTrialReqV2.setIncomeTypeEnum(IncomeTypeEnum.SYNC_WITH_BANK);
        return repayTrialFeignClientV2.repaymentTrial(repaymentTrialReqV2);

    }

    public List<TrailPlanInfoBo> callFeecalculatorTrail(TrailCommonReq trailCommonReq, List<TrailOrderInfo> orderInfoList, Integer submitRepayAmount){
        /*
         TODO 不能每次试算都用submitRepayAmount，每次试算金融应为【剩余金额-上一次试算使用金额】，但因现有场景不存在输金额试算且需要拆分试算的情况，可先不改；
         大地订单不支持打包还款
         */
        RepaymentTrialRespV3 repaymentTrialRespV3 = this.repayTrialFeignClientV3(trailCommonReq, orderInfoList,submitRepayAmount);
        RepaymentTrialRespV2 repaymentTrialRespV2 = this.repaymentTrialV2(trailCommonReq, orderInfoList, submitRepayAmount);

        List<TrailPlanInfoBo> trailPlanInfoBos = new ArrayList<>();
        if(Objects.nonNull(repaymentTrialRespV3)){
            for (RepaymentDetailByDeduct item : repaymentTrialRespV3.getRepaymentDetailByDeducts()) {
                for (IncomeOrderTrialFeign incomeOrderTrialFeign : item.getRepaymentOrderInfos()) {
                    for (IncomePlanTrialFeign incomePlanTrialFeign : incomeOrderTrialFeign.getIncomePlanTrialList()) {
                        TrailPlanInfoBo trailPlanInfoBo = new TrailPlanInfoBo();
                        Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap = incomePlanTrialFeign.getAdjustAmountInfoMap();
                        // 余额子成分，如双保费
                        Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap = incomePlanTrialFeign.getSubAdjustAmountInfoMap();
                        // 还款本金
                        trailPlanInfoBo.setLeftPrincipal(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.PRINCIPAL.name()));
                        // 本次入账后成分剩余应还金额
                        trailPlanInfoBo.setLeftPrincipalAfterRepay(bnpValueV3ByPostLeftValue(adjustAmountInfoMap, ComponentsEnum.PRINCIPAL.name()));

                        trailPlanInfoBo.setLeftFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.FEE.name()));
                        trailPlanInfoBo.setLeftWarrantyFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.WARRANTY_FEE.name()));
                        trailPlanInfoBo.setLeftEarlySettleFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.EARLY_SETTLE_FEE.name()));
                        trailPlanInfoBo.setLeftLateFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.LATE_FEE.name()));
                        trailPlanInfoBo.setLeftPentyFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.INTEREST.name()));
                        trailPlanInfoBo.setLeftCompFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.COMPOUND_INTEREST.name()));
                        trailPlanInfoBo.setLeftAmcFee(bnpValueV3(adjustAmountInfoMap, ComponentsEnum.AMC_FEE.name()));

                        // 内部担保费
                        trailPlanInfoBo.setInLeftWarrantyFee(subNnpValueV3(subAdjustAmountInfoMap, SubComponentsEnum.WARRANTY_FEE_IN));
                        // 外部担保费
                        trailPlanInfoBo.setOutLeftWarrantyFee(subNnpValueV3(subAdjustAmountInfoMap, SubComponentsEnum.WARRANTY_FEE_OUT));

                        trailPlanInfoBo.setOrderNo(incomeOrderTrialFeign.getBillNo());
                        trailPlanInfoBo.setStagePlanNo(incomePlanTrialFeign.getTermId());
                        trailPlanInfoBo.setTermNo(incomePlanTrialFeign.getTermNo());
                        trailPlanInfoBo.setTotalLeftAmount(AmountUtil.null2ZeroAdd(incomePlanTrialFeign.getLeftAmount(), incomePlanTrialFeign.getRepayAmount()));
                        trailPlanInfoBo.setTrailLeftAmount(incomePlanTrialFeign.getRepayAmount());
                        trailPlanInfoBos.add(trailPlanInfoBo);
                    }
                }
            }
        }

        if(Objects.nonNull(repaymentTrialRespV2)){
            repaymentTrialRespV2.getRepaySplitDetails().forEach(item ->{
                item.getRepayTrialOrderResps().forEach(repayTrialOrderResp -> {
                    repayTrialOrderResp.getRepayTrialPlanRespList().forEach(plan ->{
                        TrailPlanInfoBo trailPlanInfoBo = new TrailPlanInfoBo();
                        Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = plan.getAdjustAmountInfoBo();

                        trailPlanInfoBo.setLeftPrincipal(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.PRINCIPAL));
                        trailPlanInfoBo.setLeftFee(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.FEE));
                        trailPlanInfoBo.setLeftWarrantyFee(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.WARRANTY_FEE));
                        trailPlanInfoBo.setLeftEarlySettleFee(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.EARLY_SETTLE_FEE));
                        trailPlanInfoBo.setLeftLateFee(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.LATE_FEE));
                        trailPlanInfoBo.setLeftPentyFee(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.INTEREST));
                        trailPlanInfoBo.setLeftCompFee(bnpValueV2(adjustAmountInfoBo, ComponentsEnum.COMPOUND_INTEREST));


                        trailPlanInfoBo.setOrderNo(repayTrialOrderResp.getStageOrderNo());
                        trailPlanInfoBo.setStagePlanNo(plan.getStagePlanNo());
                        trailPlanInfoBo.setTermNo(plan.getStageNo().toString());
                        trailPlanInfoBo.setTotalLeftAmount(plan.getTotalAmount());
                        trailPlanInfoBo.setTrailLeftAmount(plan.getAmount());
                        trailPlanInfoBos.add(trailPlanInfoBo);
                    });

                });
            });

        }
        return trailPlanInfoBos;
    }

    private Integer bnpValueV3(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBoFeignMap,String bnp){
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = adjustAmountInfoBoFeignMap.get(bnp);
        return adjustAmountInfoBoFeign == null?null:adjustAmountInfoBoFeign.getRepayValue();
    }

    /**
     * 取postLeftValue
     * @param adjustAmountInfoBoFeignMap
     * @param bnp
     * @return
     */
    private Integer bnpValueV3ByPostLeftValue(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBoFeignMap,String bnp){
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = adjustAmountInfoBoFeignMap.get(bnp);
        return adjustAmountInfoBoFeign == null?null:adjustAmountInfoBoFeign.getPostLeftValue();
    }

    /**
     * 双保费成分
     * @param adjustAmountInfoBoFeignMap
     * @param bnp
     * @return
     */
    private Integer subNnpValueV3(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoBoFeignMap, SubComponentsEnum bnp){
        if(adjustAmountInfoBoFeignMap == null){
            return null;
        }
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = adjustAmountInfoBoFeignMap.get(bnp.name());
        return adjustAmountInfoBoFeign == null?null:adjustAmountInfoBoFeign.getRepayValue();
    }

    private Integer bnpValueV2( Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo,ComponentsEnum bnp){
        AdjustAmountInfoBo amountInfoBo = adjustAmountInfoBo.get(bnp);
        return amountInfoBo == null?null:amountInfoBo.getRepayValue();

    }


}
