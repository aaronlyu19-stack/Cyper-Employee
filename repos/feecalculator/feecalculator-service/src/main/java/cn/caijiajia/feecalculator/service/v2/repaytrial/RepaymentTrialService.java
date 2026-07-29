package cn.caijiajia.feecalculator.service.v2.repaytrial;

import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.feecalculator.common.bo.RepayTrialConfigs;
import cn.caijiajia.feecalculator.common.bo.config.SettleConfigs;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialResp;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.*;
import cn.caijiajia.feecalculator.common.v2.req.repay.*;
import cn.caijiajia.feecalculator.common.v2.resp.repay.*;
import cn.caijiajia.feecalculator.domain.bo.configs.BankExtraConfigs;
import cn.caijiajia.feecalculator.domain.bo.repay.BankIncomeTrialConfig;
import cn.caijiajia.feecalculator.service.*;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.constant.BizFlowKeyEnum;
import cn.caijiajia.feecalculator.service.repaytrial.RefundTrialService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundconfig.common.constant.AccountingProcessConst;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 还款试算V2
 * @author zhangxin
 * @date 2020-05-09 11:02
 */
@Service
public class RepaymentTrialService {

    @Autowired
    private FundCoreService fundCoreService;
    @Autowired
    private RefundTrialService refundTrialService;
    @Autowired
    private RepayTrialService repayTrialService;
    @Autowired
    private BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    private OrderInfoService orderInfoService;
    @Autowired
    private FundConfigsService fundConfigsService;
    @Autowired
    private Configs configs;
    @Autowired
    private BizflowGrayService bizflowGrayService;

    @FlowNode(nodeId = Constants.HEAVY_REPAY_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public RepaymentTrialRespV2 repaymentTrialV2(@FlowNodeBizData(type = ContextBizDataType.PROXY) RepaymentTrialReqV2 repaymentTrialReqV2) {
        // 动态视图场景埋点
        CommonService.flowAddData(repaymentTrialReqV2.getFlowScene());
        BizFlowReq<RepaymentTrialContext> executeReq = new BizFlowReq<>();
        RepaymentTrialContext trialContext = RepaymentTrialContext.builder()
                .repaymentTrialReqV2(repaymentTrialReqV2)
                .repayTrialOrderV2s(repaymentTrialReqV2.getRepayTrialOrders())
                .incomeTypeEnum(repaymentTrialReqV2.getIncomeTypeEnum())
                .isRepayTrial(Boolean.TRUE)
                .build();

        String bizSerial = UUID.randomUUID().toString();
        BizflowResp bizflowResp;
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.REPAY_TRIAL_V2;
        if(bizflowGrayService.isGrayUid(repaymentTrialReqV2.getUid(), bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->trialContext);
        } else {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.REPAYMENT_TRIAL);
            executeReq.setBizKey(bizFlowConfig.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(trialContext);
            bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
        }

        //提交还款申请提交状态进行进一步处理
        if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            return trialContext.getRepaymentTrialRespV2();
        }else {
            throw new CjjClientException(ErrorCode.ERR_REPAYMENT_TRAIL.getCode(), bizflowResp.getMessage());
        }
    }

    /**
     *
     * @param repayTrialOrders
     * @return
     */
    private String queryV2TrialAssetId(List<RepayTrialOrderV2> repayTrialOrders) {
        if(CollectionUtils.isNotEmpty(repayTrialOrders)) {
            return repayTrialOrders.get(0).getAssetId();
        }
        return "";
    }

    @FlowNode(nodeId = Constants.HEAVY_REPAY_TRIAL, contextSourceType = ContextSourceType.METHOD_PARAM)
    public IncomeTrialRespV2 incomeTrialV2(@FlowNodeBizData(type = ContextBizDataType.PROXY) IncomeTrialReqV2 incomeTrialReqV2) {
        // 动态视图场景埋点
        CommonService.flowAddData(incomeTrialReqV2.getFlowScene());
        BizFlowReq<RepaymentTrialContext> executeReq = new BizFlowReq<>();
        RepaymentTrialContext incomeTrialContext = RepaymentTrialContext.builder()
                .incomeTrialReqV2(incomeTrialReqV2)
                .repayTrialOrderV2s(incomeTrialReqV2.getRepayStageOrders())
                .isRepayTrial(Boolean.FALSE)
                .build();

        String bizSerial = UUID.randomUUID().toString();
        String uid = ParameterThreadLocal.getUid();
        BizflowResp bizflowResp;
        BizFlowKeyEnum bizFlowKeyEnum = BizFlowKeyEnum.INCOME_TRIAL_V2;
        if(bizflowGrayService.isGrayUid(uid, bizFlowKeyEnum)) {
            bizflowResp = bizflowGrayService.runBizflowV15(bizFlowKeyEnum.getV15(), bizSerial, ()->incomeTrialContext);
        } else {
            BizFlowConfig bizFlowConfig = configs.getBizFlowConfigs().get(Constants.REPAY_INCOME_TRIAL);
            executeReq.setBizKey(bizFlowConfig.getBizKey());
            executeReq.setBizSerial(bizSerial);
            executeReq.setRequestParam(incomeTrialContext);
            bizflowResp = bizFlowStatelessClient.runBizFlow(executeReq);
        }

        //提交还款申请提交状态进行进一步处理
        if (BizFlowStatus.SUCCESS.equals(bizflowResp.getResult())) {
            return incomeTrialContext.getIncomeTrialRespV2();
        } else {
            throw new CjjClientException(ErrorCode.ERR_INCOME_TRAIL.getCode(), bizflowResp.getMessage());
        }
    }

    /**
     * 退款试算
     */
    public RefundTrialRespV2 refundTrial(RefundTrialReqV2 refundTrialReqV2){

        List<RefundTrialOrderV2> repayStageOrders = refundTrialReqV2.getRepayStageOrders();
        // 订单参数补充
        loanEnhance(refundTrialReqV2.getRepayStageOrders());

        Map<String, RefundConfig> refundConfigMap = getStringRefundConfig(repayStageOrders);

        RefundTrialReq refundTrialReq = getRefundTrialReq(refundTrialReqV2, refundConfigMap);

        RefundTrialResp refundTrialResp = refundTrialService.refundTrial(refundTrialReq);

        RefundTrialRespV2 refundTrialRespV2 = BeanCopyUtil.depthCopy(refundTrialResp, RefundTrialRespV2.class);

        setRefundConfig(refundConfigMap, refundTrialRespV2);

        return refundTrialRespV2;
    }

    // 订单增强
    void loanEnhance(List<RefundTrialOrderV2> repayStageOrders) {
        List<String> orderNos = repayStageOrders.stream().map(RefundTrialOrderV2::getOrderNo).collect(Collectors.toList());

        TnqBillRespFeignV2 tnqBillRespFeignV2 = orderInfoService.tnqBillByBillNos(orderNos,"T");
        Map<String,List<LoanInfoNewItemFeignV2>> loanMapByUid = tnqBillRespFeignV2.getLoanList()
                .stream().collect(Collectors.groupingBy(LoanInfoNewItemFeignV2::getUid));

        // 过滤非直销用户订单
        loanMapByUid.entrySet().removeIf(e-> !orderInfoService.isDsUid(e.getKey()));
        // 直销订单列表
        List<LoanInfoNewItemFeignV2> dsLoanList = transferMapListByList(loanMapByUid);
        // 直销订单列表
        List<String> dsBillNos = dsLoanList.stream()
                .map(LoanInfoNewItemFeignV2::getBillNo)
                .collect(Collectors.toList());

        // 参数补充：试算类型/资金成本/AMC成分
        loanParamBuild(repayStageOrders, tnqBillRespFeignV2, dsBillNos);
    }

    private void loanParamBuild(List<RefundTrialOrderV2> repayStageOrders, TnqBillRespFeignV2 tnqBillRespFeignV2, List<String> dsBillNos) {
        Map<String, LoanInfoNewItemFeignV2> loanMapByBillNo = transferMapByList(tnqBillRespFeignV2.getLoanList());
        // 订单增强
        repayStageOrders.forEach(e -> {
            LoanInfoNewItemFeignV2 clsLoan = loanMapByBillNo.get(e.getOrderNo());
            if (dsBillNos.contains(e.getOrderNo()) || clsLoan.getProductCd().startsWith("DS")) {
                e.setRefundCalcMethod(RefundCalcMethod.DS.name());
            } else {
                e.setRefundCalcMethod(RefundCalcMethod.HB.name());
            }
            BigDecimal fundRate = getFundRate(e, clsLoan);
            // 资金成本赋值
            e.setFundRate(fundRate);
            //风险原始费率
            e.setRiskIntRate(clsLoan.getRiskIntRate());
            // 订单罚息费率
            if (e.getPenRate() == null) {
                e.setPenRate(clsLoan.getPenRate());
            }
            e.getOriginalStagePlans().forEach(plan -> {
                LoanTermNewItemFeignV2 clsTerm = clsLoan.getTermList().stream().filter(term -> term.getTermId().equals(plan.getStagePlanNo())).findAny().orElse(null);
                if (clsTerm != null) {
                    plan.setAmcFee(clsTerm.getSchdTotAmcFeeAmt());
                    plan.setLeftAmcFee(clsTerm.getUnpaidAmcFeeAmt());
                }
            });
        });
    }

    private BigDecimal getFundRate(RefundTrialOrderV2 refundTrialOrderV2, LoanInfoNewItemFeignV2 clsLoan) {
        LendRule lendRule = fundConfigsService.getLendRule(refundTrialOrderV2.getBank(), refundTrialOrderV2.getAssetId(), clsLoan.getUid());
        return orderInfoService.getOrderCapitalIrr(lendRule, clsLoan.getFundCostIntRate(), clsLoan.getInterestRate());
    }

    /**
     * List<LoanInfoNewItemFeignV2> -> Map<String, LoanInfoNewItemFeignV2>,按订单号聚合
     * @param dsLoanList
     * @return
     */
    private static Map<String, LoanInfoNewItemFeignV2> transferMapByList(List<LoanInfoNewItemFeignV2> dsLoanList) {
        return dsLoanList.stream()
                .collect((Supplier<Map<String, LoanInfoNewItemFeignV2>>) HashMap::new, (map, clsLoan) -> map.put(clsLoan.getBillNo(), clsLoan), Map::putAll);
    }

    /**
     * 将map的所有value聚合成一个list
     * Map<String,List<T>> -> List<T>
     * @param stringListMap
     * @param <T>
     * @return
     */
    public static <T> List<T> transferMapListByList(Map<String, List<T>> stringListMap) {
        return stringListMap.entrySet().stream()
                    .collect((Supplier<List<T>>) Lists::newArrayList, (strings, stringListEntry) -> strings.addAll(stringListEntry.getValue()), List::addAll);
    }

    private Map<String, RefundConfig> getStringRefundConfig(List<RefundTrialOrderV2> repayStageOrders) {
        Map<String, RefundConfig> refundConfigMap = Maps.newHashMap();

        repayStageOrders.forEach(refundTrialOrderV2 -> {
            RefundConfig refundConfig;
            if(refundTrialOrderV2.getCalculatorVersion() != null && CalculatorVersionEnum.IRR_AND_APR == refundTrialOrderV2.getCalculatorVersion()){
                //参数校验
                checkParam(refundTrialOrderV2);

                refundConfig = buildRefundConfigByOrderConfig(refundTrialOrderV2);
            }else {
                refundConfig = getRefundConfig(refundTrialOrderV2);
            }
            configExtraDeal(refundTrialOrderV2, refundConfig);
            refundConfigMap.put(refundTrialOrderV2.getOrderNo(), refundConfig);
        });
        return refundConfigMap;
    }

    private void configExtraDeal(RefundTrialOrderV2 refundTrialOrderV2, RefundConfig refundConfig) {
        Date lastRepaymentDate = refundTrialOrderV2.getOriginalStagePlans().stream()
                .max(Comparator.comparing(RepayStagePlanBo::getRepaymentDate))
                .orElseThrow(CjjClientException::new).getRepaymentDate();
        // 非提前结清场景，by资方特殊处理
        if (!refundTrialOrderV2.getRepayDate().before(lastRepaymentDate)) {
            Map<String, BankExtraConfigs> bankExtraConfigsMap = configs.getExtraDealByBank();
            BankExtraConfigs bankExtraConfigs = bankExtraConfigsMap.get(refundTrialOrderV2.getBank());
            if (bankExtraConfigs != null && bankExtraConfigs.getSettleUpperLimitByAssetId() != null
                    && bankExtraConfigs.getSettleUpperLimitByAssetId().get(refundTrialOrderV2.getAssetId()) != null) {
                BankExtraConfigs.SettleUpperLimit settleUpperLimit = bankExtraConfigs.getSettleUpperLimitByAssetId().get(refundTrialOrderV2.getAssetId());
                if (settleUpperLimit.getStartDate().compareTo(refundTrialOrderV2.getFirstInterestDate()) <= 0) {
                    refundConfig.setFundFeeRateLimit(bankExtraConfigs.getSettleUpperLimitByAssetId().get(refundTrialOrderV2.getAssetId()).getValue());
                }
            }
        }
    }

    private RefundConfig getRefundConfig(RefundTrialOrderV2 refundTrialOrderV2) {
        RefundConfig refundConfig = fundCoreService.getRefundLimit(refundTrialOrderV2.getBank()
                , refundTrialOrderV2.getAssetId(), refundTrialOrderV2.getFirstInterestDate());
        Map<String, RefundConfig> refundConfigByProductMap = configs.getRefundConfigByProductMap();
        RefundConfig refundConfigByProduct;
        if (anyRepay(refundTrialOrderV2.getProductCd())) {
            if (refundConfigByProductMap != null) {
                refundConfigByProduct = refundConfigByProductMap.get("ANY_REPAY");
                if (refundConfigByProduct != null) {
                    refundConfig.setMinRefundLimit(refundConfigByProduct.getMinRefundLimit());
                    refundConfig.setRefundRule(refundConfigByProduct.getRefundRule());
                    refundConfig.setRefundFlag(refundConfigByProduct.getRefundFlag());
                }
            }
        }
        if (RefundCalcMethod.DS.name().equals(refundTrialOrderV2.getRefundCalcMethod())) {
            refundConfig.setRefundRule(Constants.DS_REFUND_RULE);
            //直销挡板取借款时风险费率
            refundConfig.setFundFeeRateLimit(refundTrialOrderV2.getRiskIntRate());
        }
        return refundConfig;
    }

    private RefundConfig buildRefundConfigByOrderConfig(RefundTrialOrderV2 refundTrialOrderV2){
        SettleConfigs settleConfigs = refundTrialOrderV2.getSettleConfigs();

        RefundConfig refundConfig = new RefundConfig();
        refundConfig.setRefundFlag(settleConfigs.getOverchargeRefund());
        refundConfig.setRefundRule(AccountingProcessConst.REFUND_RULE_NO_THROUGH_INTEREST);
        refundConfig.setFundFeeRateLimit(settleConfigs.getConfigCostBaffleRate());
        BigDecimal minRefundAmount = ObjectUtils.defaultIfNull(settleConfigs.getMinRefundAmount(), new BigDecimal(0));
        refundConfig.setMinRefundLimit(minRefundAmount.multiply(new BigDecimal(100)).intValue());
        refundConfig.setLoanCalcType(settleConfigs.getCostBaffleType());
        if (RefundCalcMethod.DS.name().equals(refundTrialOrderV2.getRefundCalcMethod())) {
            //直销挡板取借款时风险费率
            refundConfig.setFundFeeRateLimit(refundTrialOrderV2.getRiskIntRate());
        }
        return refundConfig;
    }

    private void checkParam(RefundTrialOrderV2 refundTrialOrderV2){
        if(refundTrialOrderV2.getSettleConfigs() == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "settleConfigs不能为空");
        }

    }

    private RefundTrialReq getRefundTrialReq(RefundTrialReqV2 refundTrialReqV2, Map<String, RefundConfig> refundConfigMap) {
        RefundTrialReq refundTrialReq = BeanCopyUtil.depthCopy(refundTrialReqV2, RefundTrialReq.class);

        refundTrialReq.getRepayStageOrders().forEach(refundTrialOrder -> {
            RefundConfig refundConfig = refundConfigMap.get(refundTrialOrder.getOrderNo());
            refundTrialOrder.setFundFeeRateLimit(refundConfig.getFundFeeRateLimit());
            refundTrialOrder.setLoanCalcType(refundConfig.getLoanCalcType());
        });
        return refundTrialReq;
    }

    public static boolean anyRepay(String productCd) {
        return Constants.BT_ANY_REPAY_PRODUCT_CD.equals(productCd) || Constants.CH_ANY_REPAY_PRODUCT_CD.equals(productCd);
    }

    private void setRefundConfig(Map<String, RefundConfig> refundConfigMap, RefundTrialRespV2 refundTrialRespV2) {
        refundTrialRespV2.getOrderRespList().forEach(refundTrialOrderResp -> {
            RefundConfig refundConfig = refundConfigMap.get(refundTrialOrderResp.getOrderNo());

            refundTrialOrderResp.setRefundFlag(refundConfig.getRefundFlag());
            refundTrialOrderResp.setMinRefundLimit(refundConfig.getMinRefundLimit());
            refundTrialOrderResp.setRefundRule(refundConfig.getRefundRule());
            refundTrialOrderResp.setFundFeeRateLimit(refundConfig.getFundFeeRateLimit());

            int refundAmount = 0;
            if(Boolean.TRUE.equals(refundConfig.getRefundFlag())){
                if(AccountingProcessConst.REFUND_RULE_THROUGH_INTEREST.equals(refundConfig.getRefundRule())){
                    refundAmount = refundTrialOrderResp.getThroughInterestRefundAmount();
                }else {
                    refundAmount = refundTrialOrderResp.getNotThroughInterestRefundAmount();
                }

                //判断退款金额是否小于退款下线
                if(refundAmount < refundConfig.getMinRefundLimit()){
                    refundAmount = 0;
                }
            }
            refundTrialOrderResp.setRefundAmount(refundAmount);
        });
    }

    /**
     * 资金入账试算
     * @param bankIncomeTrialReq
     * @return
     */
    public BankIncomeTrialResp bankIncomeTrial(BankIncomeTrialReq bankIncomeTrialReq){
        IncomeTrialReq req = buildIncomeTrialReq(bankIncomeTrialReq);
        IncomeTrialResp incomeTrialResp = repayTrialService.incomeTrial(req);

        return BankIncomeTrialResp.builder()
                .incomeDetailByDeducts(BeanCopyUtil.listDepthCopy(incomeTrialResp.getIncomeDetailByDeducts(), IncomeDetailByDeduct.class))
                .repayDate(incomeTrialResp.getRepayDate())
                .build();
    }


    private IncomeTrialReq buildIncomeTrialReq(BankIncomeTrialReq bankIncomeTrialReq) {
        IncomeTrialReq req = new IncomeTrialReq();
        req.setRepaySerial(bankIncomeTrialReq.getRepaySerial());
        req.setRepayDate(bankIncomeTrialReq.getRepayDate());
        req.setIncomeTrialByDeducts(bankIncomeTrialReq.getIncomeTrialByDeducts());

        List<RepayTrialOrder> repayStageOrders = Lists.newArrayList();

        bankIncomeTrialReq.getIncomeTrialOrders().forEach(bankIncomeTrialOrder -> {
            RepayTrialOrder repayTrialOrder = buildRepayTrialOrder(bankIncomeTrialOrder);
            repayStageOrders.add(repayTrialOrder);

        });

        req.setRepayStageOrders(repayStageOrders);
        req.setIsBill(false);
        req.setIncomeTypeEnum(IncomeTypeEnum.CALCULATE_SELF);

        return req;
    }

    private RepayTrialOrder buildRepayTrialOrder(BankIncomeTrialOrder bankIncomeTrialOrder) {
        String key = bankIncomeTrialOrder.getBank() + "-" + bankIncomeTrialOrder.getAssetId();
        BankIncomeTrialConfig config = configs.getBankIncomeTrialConfigs().get(key);
        if(config == null) {
            throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(),
                    String.format("资方未配置还款规则，bank=%s,assetId=%s", bankIncomeTrialOrder.getBank(), bankIncomeTrialOrder.getAssetId()));
        }

        RepayTrialConfigs repayTrialConfigs = new RepayTrialConfigs();
        repayTrialConfigs.setIncomeOrder(config.getIncomeOrder());

        RepayTrialOrder repayTrialOrder = new RepayTrialOrder();
        repayTrialOrder.setOrderNo(bankIncomeTrialOrder.getOrderNo());
        repayTrialOrder.setAnnualFeeRate(bankIncomeTrialOrder.getAnnualFeeRate());
        repayTrialOrder.setCapitalIrr(config.getCapitalIrr());
        repayTrialOrder.setRepayTrialConfigs(repayTrialConfigs);
        repayTrialOrder.setEarlySettleFeeRule(config.getEarlySettleFeeRule());
        repayTrialOrder.setHighestIrr(config.getHighestIrr());
        repayTrialOrder.setEarlySettleJudgeType(config.getEarlySettleJudgeType());
        repayTrialOrder.setFirstInterestDate(bankIncomeTrialOrder.getFirstInterestDate());
        repayTrialOrder.setTotalStage(bankIncomeTrialOrder.getTotalStage());
        repayTrialOrder.setPrincipal(bankIncomeTrialOrder.getPrincipal());

        Map<Integer, OrderOriginalPlan> orderOriginalPlanMap = bankIncomeTrialOrder.getOriginalPlans()
                .stream().collect(Collectors.toMap(OrderOriginalPlan::getStageNo, plan -> plan, (key1, key2) -> key2));

        List<RepayTrialPlan> repayStagePlans = Lists.newArrayList();
        bankIncomeTrialOrder.getRepayPlans().forEach(repayPlan -> {
            RepayTrialPlan repayTrialPlan = getRepayTrialPlan(orderOriginalPlanMap, repayPlan);
            repayStagePlans.add(repayTrialPlan);
        });

        repayTrialOrder.setRepayStagePlans(repayStagePlans.stream()
                .sorted(Comparator.comparing(RepayTrialPlan::getStageNo))
                .collect(Collectors.toList()));


        List<OrdersInfo.PlanInfo> originalStagePlans = Lists.newArrayList();
        bankIncomeTrialOrder.getOriginalPlans().forEach(originalPlan -> {
            OrdersInfo.PlanInfo planInfo = getOriginalPlanInfo(originalPlan);
            originalStagePlans.add(planInfo);
        });
        repayTrialOrder.setOriginalStagePlans(originalStagePlans);
        return repayTrialOrder;
    }

    private OrdersInfo.PlanInfo getOriginalPlanInfo(OrderOriginalPlan originalPlan) {
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStagePlanNo(originalPlan.getStagePlanNo());
        planInfo.setStageNo(originalPlan.getStageNo());
        planInfo.setRepaymentDate(originalPlan.getRepaymentDate());

        planInfo.setPrincipal(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.PRINCIPAL));
        planInfo.setLeftPrincipal(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.PRINCIPAL));

        planInfo.setFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.FEE));
        planInfo.setLeftFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.FEE));

        planInfo.setWarrantyFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.WARRANTY_FEE));
        planInfo.setLeftWarrantyFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.WARRANTY_FEE));

        planInfo.setInterest(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.INTEREST));
        planInfo.setLeftInterest(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.INTEREST));

        planInfo.setLateFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.LATE_FEE));
        planInfo.setLeftLateFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.LATE_FEE));

        planInfo.setPrepaymentFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.EARLY_SETTLE_FEE));
        planInfo.setLeftPrepaymentFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.EARLY_SETTLE_FEE));

        planInfo.setCompoundInterest(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.COMPOUND_INTEREST));
        planInfo.setLeftCompoundInterest(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.COMPOUND_INTEREST));

        planInfo.setAmount(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.AMOUNT));
        planInfo.setLeftAmount(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.AMOUNT));
        return planInfo;
    }

    private RepayTrialPlan getRepayTrialPlan(Map<Integer, OrderOriginalPlan> orderOriginalPlanMap, RepayPlan repayPlan) {
        RepayTrialPlan repayTrialPlan = new RepayTrialPlan();
        repayTrialPlan.setStagePlanNo(repayPlan.getStagePlanNo());
        repayTrialPlan.setStageNo(repayPlan.getStageNo());

        OrderOriginalPlan originalPlan = orderOriginalPlanMap.get(repayPlan.getStageNo());
        repayTrialPlan.setRepaymentDate(originalPlan.getRepaymentDate());
        repayTrialPlan.setPrincipal(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.PRINCIPAL));
        repayTrialPlan.setLeftPrincipal(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.PRINCIPAL));

        repayTrialPlan.setFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.FEE));
        repayTrialPlan.setLeftFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.FEE));

        repayTrialPlan.setWarrantyFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.WARRANTY_FEE));
        repayTrialPlan.setLeftWarrantyFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.WARRANTY_FEE));

        repayTrialPlan.setInterest(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.INTEREST));
        repayTrialPlan.setLeftInterest(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.INTEREST));

        repayTrialPlan.setLateFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.LATE_FEE));
        repayTrialPlan.setLeftLateFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.LATE_FEE));

        repayTrialPlan.setEarlySettleFee(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.EARLY_SETTLE_FEE));
        repayTrialPlan.setLeftEarlySettleFee(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.EARLY_SETTLE_FEE));

        repayTrialPlan.setCompoundInterest(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.COMPOUND_INTEREST));
        repayTrialPlan.setLeftCompoundInterest(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.COMPOUND_INTEREST));

        repayTrialPlan.setAmount(getComponentAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.AMOUNT));
        repayTrialPlan.setLeftAmount(getComponentLeftAmount(originalPlan.getComponentAmountMap(), ComponentsEnum.AMOUNT));
        return repayTrialPlan;
    }

    private int getComponentAmount(Map<ComponentsEnum, ComponentAmount> componentAmountMap, ComponentsEnum componentsEnum){
        if(componentsEnum == ComponentsEnum.AMOUNT) {
            componentAmountMap.remove(ComponentsEnum.AMOUNT);
            return componentAmountMap.values().stream().mapToInt(ComponentAmount::getAmount).sum();
        }

        ComponentAmount componentAmount = componentAmountMap.get(componentsEnum);
        if(componentAmount == null) {
            return 0;
        }

        return ObjectUtils.defaultIfNull(componentAmount.getAmount(), 0);
    }

    private int getComponentLeftAmount(Map<ComponentsEnum, ComponentAmount> componentAmountMap, ComponentsEnum componentsEnum){
        if(componentsEnum == ComponentsEnum.AMOUNT) {
            componentAmountMap.remove(ComponentsEnum.AMOUNT);
            return componentAmountMap.values().stream().mapToInt(ComponentAmount::getLeftAmount).sum();
        }
        ComponentAmount componentAmount = componentAmountMap.get(componentsEnum);
        if(componentAmount == null) {
            return 0;
        }

        return ObjectUtils.defaultIfNull(componentAmount.getLeftAmount(), 0);
    }


}
