package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.feecalculator.common.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import cn.caijiajia.lendengine.bo.StagePlanDom;
import cn.caijiajia.lendengine.client.delegator.CouponRpc;
import cn.caijiajia.lendengine.client.delegator.FeeCalculatorDelegator;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.loantrial.utils.LeLoanTrialAdaptorBuilder;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.NumberArithmeticUtils;
import cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import cn.caijiajia.productconfig.common.constant.RateType;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.feecalculator.common.util.IntegerUtil.nullToZeroInt;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 11:50
 * @Description:
 */
@Component
@Slf4j
public abstract class TrialResolverBase {
    @Autowired
    protected LendengineFunctions functions;
    @Autowired
    protected Configs configs;
    @Autowired
    protected SafetyRpc safetyRpc;
    @Autowired
    protected LendengineFunctions lendengineFunctions;
    @Autowired
    protected LoanMapService loanMapService;
    @Autowired
    private CouponRpc couponRpc;
    @Autowired
    private FeeCalculatorDelegator feeCalculatorDelegator;
    @Autowired
    private LoanCorePricingProxyService pricingProxyService;

    @Autowired
    protected LendFunctionService lendFunctionService;

    /**
     * 新版计息方式
     *
     * @param loanTrialResp
     * @param input
     * @return
     */
    protected static void assignFeeRate(LoanTrialResp loanTrialResp, TrialInput input, TrialOutput output) {
        BigDecimal feeRate;
        String feeType;

        // 上海银行按照日利率
        if (BankEnum.BOSC.name().equals(input.getAssetBank()) || BankEnum.BOSC_V2.name().equals(input.getAssetBank())) {
            BigDecimal annualFeeRate = loanTrialResp.getCalculationIRR().setScale(10, RoundingMode.HALF_UP);
            feeRate = annualFeeRate.divide(new BigDecimal(36000), RoundingMode.HALF_UP);
            feeType = RateType.DayRate.name();
        } else {
            feeRate = loanTrialResp.getFeeRate();
            feeType = RateType.MonthRate.name();
        }

        if (feeRate != null) {
            output.setFeeRate(feeRate.setScale(10, RoundingMode.HALF_UP).toString());
            output.setFeeType(feeType);
        }
    }

    protected Coupon getCouponLoanReq(TrialInput input) {
        Coupon couponLoanReq = null;
        if (StringUtils.isNotBlank(input.getCouponId())) {
            CouponVo couponVo = couponRpc.getCouponDetails(input.getCouponId());
            if (couponVo != null) {
                couponLoanReq = new Coupon();
                couponLoanReq.setCouponId(couponVo.getCouponId());
                couponLoanReq.setUseConditions(couponVo.getUseConditions());
                couponLoanReq.setCouponTypeEnum(CouponTypeEnum.valueOf(couponVo.getType()));
                couponLoanReq.setValue(couponVo.getValue());
            }
        }
        return couponLoanReq;
    }

    /**
     * 设置风险定价
     *
     * @param input     试算输入
     * @param output    试算输出
     * @param productCd 产品CD
     */
    protected void setRiskPricing(TrialInput input, TrialOutput output, String productCd) {
        if (StringUtils.isNotBlank(input.getProductCd())) {
            productCd = input.getProductCd();
        }
        if (StringUtils.isBlank(productCd)) {
            productCd = BizTypeToProductCdConverter.calcProductCd(input.getProductCd(), input.getBizType(), input.getProduct(),
                    input.getBizTypeTag(), LendSourceService.transferToAlias(input.getLendSource()));
        }
        String riskIrr = pricingProxyService.safetyFetchRiskPricing(input.getUid(), productCd, input.getStage(), input.getLendSource());
        output.setRiskIrr(StringUtils.isBlank(riskIrr) ? null : calIRRPreposition(new BigDecimal(riskIrr)));
    }

    protected boolean skipOriginRate(BizTypeCode bizType) {
        return bizType == BizTypeCode.ECOM_PAY ||
                bizType == BizTypeCode.API_ASSET;
    }

    /**
     * 计算 综合年化 实际年化
     *
     * @param list   分期集合
     * @param output 返回参数
     * @param input  试算入参
     */
    protected void setAnnualYearRate(List<StagePlanDom> list, TrialOutput output, TrialInput input) {
        if (CollectionUtils.isNotEmpty(list)) {
            try {
                List<StagePlanBo> stagePlanBos = list.stream().map(t -> {
                    StagePlanBo stagePlanBo = new StagePlanBo();
                    stagePlanBo.setFee(t.getFee());
                    stagePlanBo.setPrincipal(t.getLendAmount());
                    // 反算灰度判断
                    if (input.isTwentyFourTrialGray()) {
                        // 24利率灰度内，只设置保费
                        stagePlanBo.setWarrantyFee(t.getWarrantyFee());
                    } else {
                        // 24利率灰度外，设置切线内保费+切线外保费，和 AMC
                        stagePlanBo.setWarrantyFee(t.getWarrantyFee());
                        stagePlanBo.setAmcFee(t.getAmcFee());
                    }
                    return stagePlanBo;
                }).collect(Collectors.toList());
                CalcPlanIrrResp calcPlanIrrResp = feeCalculatorDelegator.calcPlanIRR(stagePlanBos);
                output.setNameAnnualFeeRate(calcPlanIrrResp.getNameAnnualFeeRate());
                BigDecimal realAnnualFeeRate = calcPlanIrrResp.getRealAnnualFeeRate();
                output.setRealAnnualFeeRate(realAnnualFeeRate);
                BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(input.getUid(), input.getAssetBank(), input.getAssetProductId());
                if (input.isTwentyFourTrialGray() && realAnnualFeeRate != null && twentyFourFeeRate.compareTo(realAnnualFeeRate) < 0) {
                    output.setRealAnnualFeeRate(twentyFourFeeRate);
                }
            } catch (Exception e) {
                log.warn("准备调用feeCalculator获取年化利率失败", e);
                output.setNameAnnualFeeRate(new BigDecimal(0));
                output.setRealAnnualFeeRate(new BigDecimal(0));
            }

        }
    }

    /**
     * 统一小数，大于1/100
     *
     * @param irrBigDecimal
     * @return˚
     */
    public BigDecimal calIRRPreposition(BigDecimal irrBigDecimal) {
        if (irrBigDecimal == null) {
            return null;
        }
        BigDecimal irrBigDecimalPreposition;
        if (irrBigDecimal.compareTo(BigDecimal.ONE) > 0) {
            irrBigDecimalPreposition = LEUtils.divide100(irrBigDecimal).setScale(10, BigDecimal.ROUND_HALF_UP);
        } else {
            irrBigDecimalPreposition = irrBigDecimal.setScale(10, BigDecimal.ROUND_HALF_UP);
        }
        return irrBigDecimalPreposition;
    }


    /**
     * 构建试算请求输出
     * <p>
     * 核心价值：在不改变实际总费用的前提下，将利率展示调整为符合监管要求的23.99%，
     * 超出部分以"额外费用"的形式体现，实现合规化处理。
     * <p>
     * 主要职责：
     * 1. 转换数据格式 (LeLoanTrialResp → TrialOutput)
     * 2. 处理24利率限制 (修改展示利率为23.99%)
     * 3. 组装权益息差信息
     * 4. 计算各种IRR指标
     * 5. 保持费用结构的透明性和可追溯性
     *
     * @param input            试算请求输入参数
     * @param loanTrialResp    借款试算返回
     * @param feeDiffTrialResp 息差试算返回
     * @return 试算输出
     */
    protected TrialOutput buildTrialOutput(TrialInput input, LeLoanTrialResp loanTrialResp, LeLoanTrialResp feeDiffTrialResp) {
        TrialOutput output = new TrialOutput();
        BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(input.getUid(), input.getAssetBank(), input.getAssetProductId());
        // 判断是否需要使用24%利率限制
        boolean shouldUse24Rate = shouldUseTwentyFourRate(input);

        // 1. 组装权益息差信息
        assembleFeeDiffTrial(loanTrialResp, feeDiffTrialResp, output);

        // 2. 设置还款计划和基础金额
        setupStagePlansAndBasicAmounts(input, loanTrialResp, output, shouldUse24Rate);

        // 3. 设置年化利率相关字段
        setupAnnualFeeRates(input, loanTrialResp, output, shouldUse24Rate, twentyFourFeeRate);

        // 4. 设置IRR相关字段
        setupIRRFields(loanTrialResp, output, shouldUse24Rate);

        // 5. 设置客户展示利率
        setupCustomerRates(input, loanTrialResp, output, shouldUse24Rate, twentyFourFeeRate);

        // 6. 设置费用汇总信息
        setupFeeSummary(loanTrialResp, output);

        // 7. 设置24利率试算标识和风险定价
        setupTrialFlags(input, output, loanTrialResp.getProductCd(), twentyFourFeeRate);

        return output;
    }

    /**
     * 判断是否需要使用24%利率限制
     *
     * @param input 试算输入参数
     * @return true-使用24%限制, false-使用原始利率
     */
    private boolean shouldUseTwentyFourRate(TrialInput input) {
        return input.isTwentyFourTrialGray() && !BooleanUtils.isTrue(input.getHasUsedEquity());
    }

    /**
     * 设置还款计划和基础金额
     *
     * @param input           试算输入参数
     * @param loanTrialResp   借款试算返回
     * @param output          试算输出
     * @param shouldUse24Rate 是否使用24%限制
     */
    private void setupStagePlansAndBasicAmounts(TrialInput input, LeLoanTrialResp loanTrialResp,
                                                TrialOutput output, boolean shouldUse24Rate) {
        List<TrialStagePlanForTrialResp> trialStagePlanList = loanTrialResp.getTrialStagePlanForTrialRespList();
        List<StagePlanDom> stagePlans = convertStagePlanDoms(trialStagePlanList, input.isTwentyFourTrialGray());

        output.setStagePlans(stagePlans);
        output.setRewardAmount(input.getRewardAmount());
        output.setApplyPrincipal(loanTrialResp.getApplyPrincipal());
        output.setReducePrincipal(loanTrialResp.getReducePrincipal());
        output.setDiscountAmount(loanTrialResp.getDiscountAmount());
    }

    /**
     * 设置年化利率相关字段
     *
     * @param input             试算输入参数
     * @param loanTrialResp     借款试算返回
     * @param output            试算输出
     * @param shouldUse24Rate   是否使用24试算利率限制
     * @param twentyFourFeeRate 24试算利率
     */
    private void setupAnnualFeeRates(TrialInput input, LeLoanTrialResp loanTrialResp,
                                     TrialOutput output, boolean shouldUse24Rate, BigDecimal twentyFourFeeRate) {
        // 设置实际年化利率：24%限制下使用23.99%，否则使用原始利率
        BigDecimal actualAnnualFeeRate = shouldUse24Rate ? twentyFourFeeRate : loanTrialResp.getActualAnnualFeeRate();
        output.setActualAnnualFeeRate(actualAnnualFeeRate);

        // 保存原始利率，用于追溯和审计
        output.setTsOriginalRealAnnualFeeRate(loanTrialResp.getActualAnnualFeeRate());

        // 设置优惠利息金额
        output.setTotalCutInterestAmount(loanTrialResp.getTotalCutInterestRates());

        // 计算年化利率
        setAnnualYearRate(output.getStagePlans(), output, input);
    }

    /**
     * 设置IRR相关字段
     *
     * @param loanTrialResp   借款试算返回
     * @param output          试算输出
     * @param shouldUse24Rate 是否使用24试算利率限制
     */
    private void setupIRRFields(LeLoanTrialResp loanTrialResp, TrialOutput output, boolean shouldUse24Rate) {
        // 设置借款利率IRR
        output.setLendRateIRR(NumberArithmeticUtils.safeMultiply(output.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED));
        output.setLendRateIRRPreposition(output.getActualAnnualFeeRate());

        // 设置资金成本IRR
        output.setCapitalIRRPreposition(calIRRPreposition(loanTrialResp.getCapitalIRR()));

        // 设置日IRR
        output.setIrrByDay(calIRRPreposition(loanTrialResp.getIrrByDay()));
        output.setLendDays(loanTrialResp.getLendDays());
    }

    /**
     * 设置客户展示利率
     *
     * @param input             试算输入参数
     * @param loanTrialResp     借款试算返回
     * @param output            试算输出
     * @param shouldUse24Rate   是否使用24试算利率限制
     * @param twentyFourFeeRate 24试算具体利率
     */
    private void setupCustomerRates(TrialInput input, LeLoanTrialResp loanTrialResp,
                                    TrialOutput output, boolean shouldUse24Rate, BigDecimal twentyFourFeeRate) {
        // 确定展示给客户的利率：24%限制下使用23.99%，否则使用原始利率
        BigDecimal displayRate = shouldUse24Rate ? twentyFourFeeRate : loanTrialResp.getAnnualFeeRate();

        // 设置客户IRR（百分比形式，如23.99）
        output.setCustomerIRR(NumberArithmeticUtils.safeMultiply(displayRate, NumberArithmeticUtils.ONE_HUNDRED));
        output.setCustomerIRRPreposition(displayRate);

        // 分配费率（处理各种费率的分配逻辑）
        assignFeeRate(LeLoanTrialAdaptorBuilder.buildLoanTrialResp(loanTrialResp), input, output);

        // 设置原始利率（某些业务类型需要跳过）
        if (!skipOriginRate(input.getBizType())) {
            output.setOriginRate(displayRate);
        }
    }

    /**
     * 设置费用汇总信息
     *
     * @param loanTrialResp 借款试算返回
     * @param output        试算输出
     */
    private void setupFeeSummary(LeLoanTrialResp loanTrialResp, TrialOutput output) {
        output.setTotalWarrantyFee(loanTrialResp.getTotalWarrantyFee());
        output.setTotalAmc(nullToZeroInt(loanTrialResp.getTotalAmcFee()));
        output.setTotalInterest(loanTrialResp.getTotalInterest());
        output.setTotalExtraFee(loanTrialResp.getTotalExtraFee()); // 超过24%部分的额外费用

        // 聚合总金额
        output.aggTotal();
    }

    /**
     * 设置24利率试算标识和风险定价
     *
     * @param input             试算输入参数
     * @param output            试算输出
     * @param productCd         产品代码
     * @param twentyFourFeeRate 24试算利率
     */
    private void setupTrialFlags(TrialInput input, TrialOutput output, String productCd, BigDecimal twentyFourFeeRate) {
        output.setTwentyFourTrialGray(input.isTwentyFourTrialGray());
        output.setTwentyFourTrialRate(twentyFourFeeRate);
        setRiskPricing(input, output, productCd);
    }

    /**
     * 组装处理试算息差相关信息
     *
     * @param loanTrialResp    当前试算返回
     * @param feeDiffTrialResp 差异试算返回
     * @param output           试算输出
     */
    private void assembleFeeDiffTrial(LeLoanTrialResp loanTrialResp, LeLoanTrialResp feeDiffTrialResp, TrialOutput output) {

        try {
            // 两次试算结果校验
            boolean notAvailableParam = Objects.isNull(loanTrialResp) || Objects.isNull(feeDiffTrialResp) || CollectionUtils.isEmpty(loanTrialResp.getTrialStagePlanForTrialRespList()) || CollectionUtils.isEmpty(feeDiffTrialResp.getTrialStagePlanForTrialRespList());
            if (notAvailableParam) {
                return;
            }

            // 权益息差
            Integer totalCutEquityInterestFee = getCutEquityInterestFee(loanTrialResp, feeDiffTrialResp);
            output.setTotalCutEquityInterestFee(totalCutEquityInterestFee);

            // 获取首期应还
            TrialStagePlanForTrialResp firstStagePlan = feeDiffTrialResp.getTrialStagePlanForTrialRespList().stream().filter(t -> t.getStageNo().equals(1)).findFirst().orElse(null);
            output.setOriginalFirstStageRepayAmt(Objects.nonNull(firstStagePlan) ? firstStagePlan.getTotalAmount() : null);

            // 正算年化
            output.setOriginalActualAnnualFeeRate(feeDiffTrialResp.getActualAnnualFeeRate());

            // 反算年化
            output.setOriginalRealAnnualFeeRate(feeDiffTrialResp.getFeeRealAnnualFeeRate());

        } catch (Exception e) {
            LELog.warn(log, e, ErrorRspCode.FEE_DIFF_ASSEM_EXCEPTION::getMsg);
        }
    }

    /**
     * 计算权益息差金额
     *
     * @param loanTrialResp    借款试算返回
     * @param feeDiffTrialResp 息差试算返回
     * @return 权益息差金额
     */
    private Integer getCutEquityInterestFee(LeLoanTrialResp loanTrialResp, LeLoanTrialResp feeDiffTrialResp) {
        try {
            // 计算息差：息差试算返回的原始总应还-正常试算的原始总应还 取绝对值
            Integer originalTotalRepayAmt = loanTrialResp.getTrialStagePlanForTrialRespList().stream()
                    .map(TrialStagePlanForTrialResp::getOriginalTotalAmount)
                    .map(value -> value != null ? value : 0)
                    .reduce(0, Integer::sum);

            Integer diffOriginalTotalRepayAmt =
                    feeDiffTrialResp.getTrialStagePlanForTrialRespList().stream()
                            .map(TrialStagePlanForTrialResp::getOriginalTotalAmount)
                            .map(value -> value != null ? value : 0)
                            .reduce(0, Integer::sum);


            // 息差相减取绝对值
            return Math.abs(originalTotalRepayAmt - diffOriginalTotalRepayAmt) > 0 ? Math.abs(originalTotalRepayAmt - diffOriginalTotalRepayAmt) : null;
        } catch (Exception e) {
            log.warn("计算权益息差金额异常", e);
            return null;
        }
    }

    /**
     * 分期计划对象转换
     *
     * @param trialStagePlanList  试算返回分期计划列表
     * @param twentyFourTrialGray 24利率试算灰度
     * @return 分期计划对象
     */
    private List<StagePlanDom> convertStagePlanDoms(List<TrialStagePlanForTrialResp> trialStagePlanList, boolean twentyFourTrialGray) {
        List<StagePlanDom> stagePlans = Lists.newArrayList();
        for (TrialStagePlanForTrialResp plan : trialStagePlanList) {
            Integer preferential2 = plan.getOriginalInterest() - plan.getInterest();
            if (plan.getCouponInterest() != null) {
                preferential2 = plan.getCouponInterest() + Optional.ofNullable(plan.getCouponWarrantyFee()).orElse(0)
                        + Optional.ofNullable(plan.getCouponAmcFee()).orElse(0);
                if (twentyFourTrialGray) {
                    // 24利率灰度内，优惠券优惠金额包含其他费用优惠金额，但需要减去AMC优惠金额，因为其他费用包含了AMC费用
                    preferential2 = preferential2 + Optional.ofNullable(plan.getCouponExtraFee()).orElse(0)
                            - Optional.ofNullable(plan.getCouponAmcFee()).orElse(0);
                }
            }
            StagePlanDom.StagePlanDomBuilder stagePlanDomBuilder = StagePlanDom.builder()
                    .lendAmount(plan.getPrincipal())
                    .fee(plan.getInterest())
                    .repayAmount(plan.getTotalAmount())
                    .repayDate(plan.getRepaymentDate())
                    .repayDateStr(LendengineCommonUtils.getDateStr(plan.getRepaymentDate(), "yyyy.MM.dd"))
                    .preferential(preferential2)
                    .amcFee(plan.getAmcFee() == null ? 0 : plan.getAmcFee())
                    .originalAmcFee(plan.getOriginalAmcFee() == null ? 0 : plan.getOriginalAmcFee())
                    .adjustAmcFee(plan.getAdjustAmcFee() == null ? 0 : plan.getAdjustAmcFee())
                    .couponAmcFee(plan.getCouponAmcFee() == null ? 0 : plan.getCouponAmcFee())
                    .schdTotRebateAmcFee(plan.getSchdTotRebateAmcFee() == null ? 0 : plan.getSchdTotRebateAmcFee())
                    .couponWarrantyFee(plan.getCouponWarrantyFee())
                    .couponFee(plan.getCouponInterest())
                    .schdTotRebateInterest(plan.getSchdTotRebateInterest())
                    .schdTotRebateWarrantyFee(plan.getSchdTotRebateWarrantyFee())
                    .origSchdGuarFeeIn(plan.getOrigSchdGuarFeeIn())
                    .schdTotalGuarFeeIn(plan.getSchdTotalGuarFeeIn())
                    .coupGuarFeeIn(plan.getCoupGuarFeeIn())
                    .adjGuarFeeIn(plan.getAdjGuarFeeIn())
                    .origSchdGuarFeeOut(plan.getOrigSchdGuarFeeOut())
                    .schdTotalGuarFeeOut(plan.getSchdTotalGuarFeeOut())
                    .coupGuarFeeOut(plan.getCoupGuarFeeOut())
                    .adjGuarFeeOut(plan.getAdjGuarFeeOut())
                    .cutInterestAmount(plan.getCutInterestRates())
                    .extraFee(plan.getExtraFee())
                    .couponExtraFee(plan.getCouponExtraFee())
                    .originalExtraFee(plan.getOriginalExtraFee());
            stagePlanDomBuilder.warrantyFee(plan.getWarrantyFee() == null ? 0 : plan.getWarrantyFee());
            stagePlans.add(stagePlanDomBuilder.build());
        }
        return stagePlans;
    }

}
