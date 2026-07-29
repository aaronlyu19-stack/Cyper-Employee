package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.common.bo.config.RepayTrialRechargeBank;
import cn.caijiajia.feecalculator.common.constant.*;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderVirtuallyV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanVirtuallyV3;
import cn.caijiajia.feecalculator.domain.bo.configs.AccountingConfigBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.FundWorkShopService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.fundconfig.common.constant.accountprocess.AlgorithmConfigurationEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.def.OmnibusFeeDetails;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import cn.sunline.common.enums.Indicator;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-01-28 10:57
 */
@Service
public class OrderInfoVirtuallyService {

    @Autowired
    private FundConfigsService fundConfigsService;
    @Autowired
    private FundWorkShopService fundWorkShopService;
    @Autowired
    private Configs configs;
    @Autowired
    private ProductConfigService productConfigService;
    @Autowired
    private OrderInfoService orderInfoService;

    /**
     * 查询订单信息
     *
     * @param orderBos order
     * @return 构造后的订单信息
     */
    public List<OrderInfoBo> queryOrderInfo(List<RepaymentOrderVirtuallyV3> orderBos, Map<String, OrderConfigsBo> repayTrialConfigsMap) {
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(orderBos.size());
        orderBos.forEach(orderBo -> {
            if(validateCallBankTrial(orderBo.getBank(), orderBo.getAssetId())) {
                throw new CjjClientException(ErrorCode.ERR_VIRTUALLY_REPAYMENT_TRAIL.getCode(), String.format("bank:%s,assetId:%s，依赖资方，不支持提前试算",orderBo.getBank(),orderBo.getAssetId()));
            }

            OrderInfoBo orderInfo = new OrderInfoBo();
            orderInfo.setOrderNo(orderBo.getOrderNo());
            orderInfo.setAnnualFeeRate(orderBo.getAnnualFeeRate());
            orderInfo.setFirstInterestDate(orderBo.getFirstInterestDate());
            orderInfo.setTotalStage(orderBo.getTotalStage());
            orderInfo.setPrincipal(orderBo.getPrincipal());
            orderInfo.setBank(orderBo.getBank());
            orderInfo.setRiskFeeRate(orderBo.getRiskIntRate());
            //退款试算添加字段
            orderInfo.setAssetId(orderBo.getAssetId());
            orderInfo.setProductCd(orderBo.getProductCd());
            orderInfo.setCalculatorVersion(CalculatorVersionEnum.ALL_IRR);
            //orderInfo.setSettleConfigs(orderBo.getSettleConfigs());

            List<StagePlanInfoBo> originalStagePlanList = getStagePlanBos(orderBo.getRepayStagePlanList());
            orderInfo.setOriginalStagePlanList(originalStagePlanList);

            orderInfo.setRepayStagePlanNos(originalStagePlanList.stream()
                    .map(StagePlanInfoBo::getStagePlanNo).collect(Collectors.toList()));

            //计息开始日期-灵活还款
            orderInfo.setLastSettleDate(null);
            orderInfo.setLastSettlePaidInt(0);
            orderInfo.setLastSettlePaidGuarFee(0);
            //双保费
            LendRule lendRule = fundConfigsService.getLendRule(orderBo.getBank(), orderBo.getAssetId(), orderBo.getUid());
            orderInfo.setSubComponentType(this.getSubComponents(lendRule));
            orderInfo.setWarrantyPointcut(this.getWarrantyPointcut(lendRule));
            // AMC费用
            AccountingConfigBo accountingConfigBo = fundWorkShopService.getAccountingConfig(orderBo.getBank(), orderBo.getAssetId());
            orderInfo.setWhetherAmc(accountingConfigBo.isAmcFeeMode());
            orderInfo.setAmcFeePointCut(accountingConfigBo.getAmcFeePointCut());
            //根据couponId获取优惠券类型
            orderInfo.setCouponType(orderBo.getCouponType());
            //orderInfo.setLoanStatus();
            //获取优惠调整标识
            orderInfo.setCoupNoRecovery(false);
            //免息标识 员工贷需求
            ProductSub productSub = productConfigService.mapProductSubByCode(orderBo.getProductCd(), orderBo.getProductSubCd());
            orderInfo.setRepayFreeIntInd(productSub.getRepayFreeIntInd().name());
            orderInfo.setRetrieveAfterAdvSettle(productSub.getRetrieveAfterAdvSettle());
            orderInfo.setRepFreePeriodType(productSub.getRepFreePeriodType());
            orderInfo.setRepFreePeriodValue(productSub.getRepFreePeriodValue());

            //构建订单还款相关配置
            if(repayTrialConfigsMap == null || repayTrialConfigsMap.get(orderBo.getOrderNo()) == null) {
                OrderConfigsBo orderConfig = getOrderConfigsBo(orderBo, orderBo.getUid(), lendRule);
                orderInfo.setRepayTrialOrderConfigs(orderConfig);
            } else {
                orderInfo.setRepayTrialOrderConfigs(repayTrialConfigsMap.get(orderBo.getOrderNo()));
            }

            EarlySettleFeeRuleEnum earlySettleFeeRule = orderInfo.getRepayTrialOrderConfigs().getEarlySettleFeeRule();
            orderInfo.setRechargeTypeEnum(RechargeTypeEnum.NORMAL);
            //sparkling执行策略
            SparklingTrailStrategyEnum strategyEnum = this.getAlgorithmType(orderBo.getBank(), orderBo.getAssetId(), earlySettleFeeRule);
            orderInfo.setStrategyEnum(strategyEnum);
            //灵活还款分期号特殊处理
            if(earlySettleFeeRule.equals(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY)) {
                List<String> stagePlanNos = orderInfo.getOriginalStagePlanList().stream().map(StagePlanInfoBo::getStagePlanNo).collect(Collectors.toList());
                orderInfo.setRepayStagePlanNos(stagePlanNos);
            }

            orderInfoBos.add(orderInfo);

        });
        return orderInfoBos;
    }

    private OrderConfigsBo getOrderConfigsBo(RepaymentOrderVirtuallyV3 orderInfo, String uid, LendRule lendRule) {
        OrderConfigsBo orderConfig = new OrderConfigsBo();
        //资金成本
        BigDecimal capitalIrr = orderInfoService.getOrderCapitalIrr(lendRule, orderInfo.getFundCostIntRate(), orderInfo.getAnnualFeeRate());
        if (capitalIrr == null) {
            capitalIrr = orderInfo.getAnnualFeeRate();
        }
        if (lendRule != null && lendRule.getRepayPlanConfig() != null && BooleanUtils.isTrue(lendRule.getRepayPlanConfig().getContainWarrantyFee())) {
            orderConfig.setContainWarranty(true);
        }
        orderConfig.setCapitalIrr(capitalIrr);
        AccountingProcess accountingProcess = fundConfigsService.getAccountingProcess(orderInfo.getBank(), orderInfo.getAssetId());
        orderConfig.setEarlySettleFeeRule(getEarlySettleRule(orderInfo.getProductCd(), orderInfo.getProductSubCd(), accountingProcess.getEarlySettleFeeConfig(), orderInfo.getFirstInterestDate(), uid));
        orderConfig.setHighestIrr(FundCoreService.getHighestIrr(accountingProcess, orderInfo.getFirstInterestDate()));
        orderConfig.setEarlySettleJudgeTypeEnum(orderInfoService.getEarlySettleJudgeType(accountingProcess));
        orderConfig.setAllowCouponComponents(orderInfoService.getAllowCouponComponents(lendRule));
        orderConfig.setIncomeOrder(orderInfoService.getDefaultIncomeOrder());

        return orderConfig;
    }

    /**
     * 获取子成分对应的主成分
     * @param lendRule
     * @return
     */
    private List<String> getSubComponents(LendRule lendRule) {
        if (lendRule != null && lendRule.getUseDoubleGuarantee() != null && lendRule.getUseDoubleGuarantee()) {
            return Lists.newArrayList(ComponentsEnum.WARRANTY_FEE.name());
        }
        return null;
    }

    /**
     * 获取双保费切点
     * @param lendRule
     * @return
     */
    private BigDecimal getWarrantyPointcut(LendRule lendRule) {
        if(lendRule !=null && lendRule.getDoubleGuaranteeFeePointcut() != null) {
            return lendRule.getDoubleGuaranteeFeePointcut().divide(new BigDecimal(100));
        }
        return null;
    }

    private boolean validateCallBankTrial(String bank, String assetId) {
        List<RepayTrialRechargeBank> bankConfigs = configs.getRepayTrialRechargeBankConfig();
        for (RepayTrialRechargeBank bankConfig : bankConfigs) {
            //根据bank+assetId维度判断
            if (bankConfig.getBank().equals(bank)) {
                //assetId没配置表示全部资金包都支持，配置则只支持指定资金包
                if(CollectionUtils.isEmpty(bankConfig.getAssetIds()) || bankConfig.getAssetIds().contains(assetId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * sparkling试算策略
     *
     * 常规资方 - 非回灌&常规算法
     * 小贷灵活还款 - 非回灌&灵活还款小贷算法
     * 南京灵活还款 - 非回灌/本息回灌&灵活还款南京算法
     * 分润资方/海尔助贷提前结清场景/新网回购前 - 全回灌
     *
     * @param bank
     * @param assetId
     * @return
     */
    private SparklingTrailStrategyEnum getAlgorithmType(String bank, String assetId, EarlySettleFeeRuleEnum earlySettleFeeRule) {
        SparklingTrailStrategyEnum strategyEnum = SparklingTrailStrategyEnum.SH_NORMAL;
        if (earlySettleFeeRule.equals(EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY)) {
            AccountingProcess accountingProcess = fundConfigsService.getAccountingProcess(bank, assetId);
            if (accountingProcess != null && accountingProcess.getRepayAdvanceConfig() != null) {
                AlgorithmConfigurationEnum algorithmConfig = accountingProcess.getRepayAdvanceConfig().getAlgorithmConfiguration();
                if (algorithmConfig != null) {
                    switch (algorithmConfig) {
                        case REPAY_PRINCIPAL_GREATER_THAN_REMAIN_RECALCULATE:
                            strategyEnum = SparklingTrailStrategyEnum.FREE_PAY_ONE;
                            break;
                        case EACH_REPAY_RECALCULATE:
                            strategyEnum = SparklingTrailStrategyEnum.FREE_PAY_TOW;
                            break;
                    }
                } else {
                    throw new CjjClientException(ErrorCode.ERR_LEND_TRIAL_ACCOUNT_CONFIG.getCode(), "灵活还款产品未配置算法异常");
                }
            }
        }
        return strategyEnum;
    }

    /**
     * 查询提前结清计算规则
     */
    public EarlySettleFeeRuleEnum getEarlySettleRule(String productCd, String productSubCd, AccountingProcess.EarlySettleFeeConfig earlySettleFeeConfig, Date firstInterestDate, String uid) {
        EarlySettleFeeRuleEnum earlySettleFeeRuleEnum = orderInfoService.getEarlySettleRule(productCd, earlySettleFeeConfig, firstInterestDate, uid);
        //灵活还款判断
        Product product = productConfigService.mapProductByCode(productCd);
        if (product !=null && StringUtils.equals(Indicator.Y.name(), product.getSupportAnyRepayInd())) {
            OmnibusFeeDetails omnibusFeeDetails = productConfigService.retrieveOmnibusFeeDetails(productCd, productSubCd, OmnibusFeeType.ADV);
            if (omnibusFeeDetails != null && SettlementCalculationMethod.DAY.name().equals(omnibusFeeDetails.getSettlementCalculationMethod().name())) {
                earlySettleFeeRuleEnum = EarlySettleFeeRuleEnum.EARLY_SETTLE_BY_FREE_PAY;
            }
        }
        return earlySettleFeeRuleEnum;
    }

    /**
     * 构造分期计划
     *
     * @param repayStagePlanList
     * @return
     */
    private List<StagePlanInfoBo> getStagePlanBos(List<RepaymentStagePlanVirtuallyV3> repayStagePlanList) {
        List<StagePlanInfoBo> originalStagePlanList = new ArrayList<>(repayStagePlanList.size());

        repayStagePlanList.forEach(term -> {
            StagePlanInfoBo planBo = new StagePlanInfoBo();
            planBo.setStagePlanNo(term.getStagePlanNo());
            //planBo.setRepaidAt(term.getPaidOutTime());
            planBo.setStageNo(term.getStageNo());
            planBo.setRepaymentDate(term.getRepaymentDate());
            //planBo.setStmtNo();
            planBo.setCouponFee(term.getCouponFee());
            planBo.setCouponGuarFee(term.getCouponWarrantyFee());
            //用于辅助判断获取repayTrial资方试算金额的有效性
            //planBo.setPayFlag();

            Map<ComponentsEnum, ComponentAmount> componentAmountMap = Maps.newHashMap();
            componentAmountMap.put(ComponentsEnum.PRINCIPAL, bulidComponent(term.getPrincipal(), 0));
            componentAmountMap.put(ComponentsEnum.FEE, bulidComponent(term.getFee(), term.getRebateFee()));
            componentAmountMap.put(ComponentsEnum.WARRANTY_FEE, bulidComponent(term.getWarrantyFee(), term.getRebateWarrantyFee()));
            componentAmountMap.put(ComponentsEnum.AMC_FEE, bulidComponent(term.getAmcFee(), term.getRebateAmcFee()));
            componentAmountMap.put(ComponentsEnum.EARLY_SETTLE_FEE, bulidComponent(0, 0));
            planBo.setComponentAmountMap(componentAmountMap);

            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBoMap = Maps.newHashMap();
            adjustAmountInfoBoMap.put(ComponentsEnum.PRINCIPAL, bulidAdjustAmountInfoBo(term.getPrincipal(), 0));
            adjustAmountInfoBoMap.put(ComponentsEnum.FEE, bulidAdjustAmountInfoBo(term.getFee(), term.getRebateFee()));
            adjustAmountInfoBoMap.put(ComponentsEnum.WARRANTY_FEE, bulidAdjustAmountInfoBo(term.getWarrantyFee(), term.getRebateWarrantyFee()));
            adjustAmountInfoBoMap.put(ComponentsEnum.AMC_FEE, bulidAdjustAmountInfoBo(term.getAmcFee(), term.getRebateAmcFee()));
            planBo.setAdjustAmountInfoBo(adjustAmountInfoBoMap);

            //子成分组装
            if(term.getWarrantyFeeIn().compareTo(0) > 0 || term.getWarrantyFeeIn().compareTo(0) > 0) {
                Map<SubComponentsEnum, AdjustAmountInfoBo> subAdjustAmountInfoBoMap = Maps.newHashMap();
                subAdjustAmountInfoBoMap.put(SubComponentsEnum.WARRANTY_FEE_IN, bulidAdjustAmountInfoBo(term.getWarrantyFeeIn(), 0));
                subAdjustAmountInfoBoMap.put(SubComponentsEnum.WARRANTY_FEE_OUT, bulidAdjustAmountInfoBo(term.getWarrantyFeeOut(), 0));
                planBo.setSubAdjustAmountInfoBo(subAdjustAmountInfoBoMap);
            }
            //双保费优惠赋值
            planBo.setCouponGuarFeeIn(term.getCouponWarrantyFeeIn());
            planBo.setCouponGuarFeeOut(term.getCouponWarrantyFeeOut());

            originalStagePlanList.add(planBo);
        });

        return originalStagePlanList.stream()
                .sorted(Comparator.comparing(StagePlanInfoBo::getStageNo))
                .collect(Collectors.toList());
    }

    private ComponentAmount bulidComponent(Integer amount, Integer rebateAmt) {
        amount = amount == null ? 0 : amount;
        rebateAmt = rebateAmt == null ? 0 : rebateAmt;
        return ComponentAmount.builder()
                .amount(amount)
                .leftAmount(amount)
                .schdTotRebateAmt(rebateAmt)
                .leftRebateAmt(rebateAmt)
                .build();
    }

    private AdjustAmountInfoBo bulidAdjustAmountInfoBo(Integer amount, Integer rebateAmt) {
        amount = amount == null ? 0 : amount;
        rebateAmt = rebateAmt == null ? 0 : rebateAmt;
        AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
        adjustAmountInfoBo.setPreValue(amount);
        adjustAmountInfoBo.setPostValue(amount);
        adjustAmountInfoBo.setPreLeftValue(amount);
        adjustAmountInfoBo.setPostLeftValue(amount);
        //新增返现成分金额
        adjustAmountInfoBo.setPreRebateValue(rebateAmt);
        adjustAmountInfoBo.setPostRebateValue(rebateAmt);
        return adjustAmountInfoBo;
    }

}
