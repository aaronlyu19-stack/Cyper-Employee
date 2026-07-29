package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.trial.adapter.LendSchemeAdaptor;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.ITrialResolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * 重资产试算 v2 只有重资产试算会走当前方法，对比原有的实现，本方法中会存在多次调用算费的场景
 * 用以计算用户不同费率下的息差
 *
 * @author: 黄昊
 * @date: 2025/9/4 10:43 AM
 */
@Service("heavyTrialV2Resolver")
@Slf4j
public class HeavyTrialV2Resolver extends TrialResolverBase implements ITrialResolver {

    @Autowired
    private LendSchemeAdaptor lendSchemeAdaptor;

    @Autowired
    private LoanCoreTrialService loanCoreTrialService;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private LcConfigs configs;


    @Autowired
    @Qualifier("trialSchemeThreadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public TrialOutput trial(TrialInput input) throws CjjServerException {

        // 基础参数校验
        inputParamCheck(input);

        // 构建借款试算请求参数
        LeLoanTrialReq loanTrialReq = lendSchemeAdaptor.getLeLoanTrialReq(input);

        // 创建权益息差试算请求
        CompletableFuture<LeLoanTrialResp> feeDiffTrialFuture = CompletableFuture.supplyAsync(() -> this.equityFeeDiffTrial(loanTrialReq, input), threadPoolTaskExecutor);

        // 创建试算请求
        Supplier<LeLoanTrialResp> loanTrialSupplier = () -> loanCoreTrialService.trial(loanTrialReq);

        // 获取试算结果并组装返回
        return futureGetResult(loanTrialSupplier, feeDiffTrialFuture, input);
    }

    /**
     * 获取试算结果并组装返回
     *
     * @param loanTrialSupplier  借款试算请求
     * @param feeDiffTrialFuture 息差试算请求
     * @param input              试算请求参数
     * @return 试算结果
     */
    public TrialOutput futureGetResult(Supplier<LeLoanTrialResp> loanTrialSupplier, CompletableFuture<LeLoanTrialResp> feeDiffTrialFuture, TrialInput input) {

        // 获取借款试算结果，如果发生异常，则不需要再获取息差试算结果
        LeLoanTrialResp loanTrialResp;
        try {
            loanTrialResp = loanTrialSupplier.get();
        } catch (Exception e) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LOAN_TRIAL_EXCEPTION, e);
        }

        // 获取权益息差试算结果
        LeLoanTrialResp feeDiffTrialResp = null;
        try {
            feeDiffTrialResp = feeDiffTrialFuture.get(configs.getTrialSchemeTimeout(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            if (e instanceof TimeoutException) {
                // 超时异常
                LELog.warn(log, e, ErrorRspCode.FEE_DIFF_TRIAL_TIMEOUT_EXCEPTION::getMsg);
            } else {
                LELog.warn(log, e, ErrorRspCode.FEE_DIFF_TRIAL_EXCEPTION::getMsg);
            }
        }
        loanTrialResp = twentyFourTrialHand(input, loanTrialResp);
        // 组装试算返回结果
        return super.buildTrialOutput(input, loanTrialResp, feeDiffTrialResp);
    }

    /**
     * 24利率试算处理
     *
     * @param input         试算输入项
     * @param loanTrialResp 试算返回结果
     * @return 处理后的试算结果
     */
    public LeLoanTrialResp twentyFourTrialHand(TrialInput input, LeLoanTrialResp loanTrialResp) {
        // 快速退出：不满足24利率试算条件
        if (shouldSkipTwentyFourTrial(input, loanTrialResp)) {
            input.setTwentyFourTrialGray(false);
            return loanTrialResp;
        }
        // 根据AMC费用情况选择处理方式
        return hasAmcFee(loanTrialResp)
                ? handleAmcFeeMapping(loanTrialResp)
                : handleExtraFeeTrial(input, loanTrialResp);
    }

    /**
     * 判断是否需要跳过24利率试算
     *
     * @param input         试算输入项
     * @param loanTrialResp 试算返回结果
     * @return true-跳过, false-继续处理
     */
    private boolean shouldSkipTwentyFourTrial(TrialInput input, LeLoanTrialResp loanTrialResp) {
        // 条件1: 还款计划为空
        if (CollectionUtils.isEmpty(loanTrialResp.getTrialStagePlanForTrialRespList())) {
            return true;
        }

        // 获取并设置24利率试算灰度标识
        boolean trialGray = lendFunctionService.getTwentyFourTrialGray(
                input.getUid(),
                input.getAssetBank(),
                input.getAssetProductId(),
                input.getLendSource()
        );
        input.setTwentyFourTrialGray(trialGray);
        BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(input.getUid(), input.getAssetBank(), input.getAssetProductId());

        // 条件2-4: 已使用权益 或 灰度未开启 或 年化定价已≤23.99%
        return BooleanUtils.isTrue(input.getHasUsedEquity())
                || !trialGray
                || loanTrialResp.getAnnualFeeRate().compareTo(twentyFourFeeRate) <= 0;
    }

    /**
     * 判断是否存在AMC费用
     *
     * @param loanTrialResp 试算返回结果
     * @return true-存在AMC费用, false-不存在
     */
    private boolean hasAmcFee(LeLoanTrialResp loanTrialResp) {
        List<TrialStagePlanForTrialResp> planList = loanTrialResp.getTrialStagePlanForTrialRespList();
        if (CollectionUtils.isEmpty(planList)) {
            return false;
        }
        TrialStagePlanForTrialResp firstPlan = planList.get(0);
        return firstPlan.getOriginalAmcFee() != null && firstPlan.getOriginalAmcFee() > 0;
    }

    /**
     * AMC费用映射处理：直接将AMC费用映射为额外费用
     *
     * @param loanTrialResp 试算返回结果
     * @return 处理后的试算结果
     */
    private LeLoanTrialResp handleAmcFeeMapping(LeLoanTrialResp loanTrialResp) {
        // 设置总额外费用
        loanTrialResp.setTotalExtraFee(loanTrialResp.getTotalAmcFee());

        // 将每期的AMC费用映射为额外费用
        loanTrialResp.getTrialStagePlanForTrialRespList().forEach(plan -> {
            // 将AMC费用赋值给其他费用
            plan.setExtraFee(plan.getAmcFee());
            plan.setCouponExtraFee(plan.getCouponAmcFee());
            plan.setOriginalExtraFee(plan.getOriginalAmcFee());
            // AMC费用置为0
            plan.setAmcFee(0);
            plan.setCouponAmcFee(0);
            plan.setOriginalAmcFee(0);
        });
        loanTrialResp.setTotalAmcFee(0);
        return loanTrialResp;
    }

    /**
     * 额外费用试算处理：调用loan服务重新计算超过24%的部分
     *
     * @param input         试算输入项
     * @param loanTrialResp 原始试算结果
     * @return 处理后的试算结果
     */
    public LeLoanTrialResp handleExtraFeeTrial(TrialInput input, LeLoanTrialResp loanTrialResp) {
        try {
            BigDecimal twentyFourFeeRate = lendFunctionService.getTwentyFourFeeRate(input.getUid(), input.getAssetBank(), input.getAssetProductId());
            LeLoanTrialResp newTrialResp = loanCoreTrialService.extraFeeTrial(
                    loanTrialResp,
                    input.getUid(),
                    twentyFourFeeRate
            );
            return newTrialResp != null ? newTrialResp : loanTrialResp;
        } catch (Exception e) {
            LELog.warn(log, e, () -> "24利率试算调用extraFeeTrial失败，uid: " + input.getUid());
            return loanTrialResp;
        }
    }

    /**
     * 息差计算试算请求
     *
     * @param loanTrialReq 试算请求参数
     * @return 息差计算试算请求
     */
    public LeLoanTrialResp equityFeeDiffTrial(LeLoanTrialReq loanTrialReq, TrialInput input) {

        if (BooleanUtils.isNotTrue(input.getCanUseEquity())) {
            // 不支持权益则不需要进行息费差试算
            return null;
        }
        // 获取当前需要计算息差的费率，如果当前用户是勾选权益的试算，那么应该传用户风险定价，如果当前用户是普通试算，那么应该传权益定价
        String productCd = BizTypeToProductCdConverter.calcProductCd(input.getProductCd(), input.getBizType(), input.getProduct(),
                input.getBizTypeTag(), LendSourceService.transferToAlias(input.getLendSource()));
        String equityFeeDiffRate = fetchDiffFeeRate(input.getUid(), productCd, input.getStage(),
                input.getLendSource(), input.getHasUsedEquity(), input.getAssetBank(), input.getAssetProductId());

        // 如果不存在息费差，则不需要试算
        if (StringUtils.isBlank(equityFeeDiffRate) || loanTrialReq.getAnnualFeeRate().equals(equityFeeDiffRate)) {
            return null;
        }
        // 息差试算对象转换
        LeLoanTrialReq feeDiffTrialReq = new LeLoanTrialReq();
        BeanUtils.copyProperties(loanTrialReq, feeDiffTrialReq);
        feeDiffTrialReq.setFeeDiffAnnualFeeRate(LEUtils.safetyDivide100(equityFeeDiffRate).toString());
        feeDiffTrialReq.setCalDiffFee(true);

        // 调用试算
        return loanCoreTrialService.trial(feeDiffTrialReq);
    }

    /**
     * 获取息差计算费率
     *
     * @param uid        用户id
     * @param productCd  产品code
     * @param stageNo    期数
     * @param lendSource 借款来源
     * @param usedEquity 是否使用权益
     * @return 息差计算费率
     */
    public String fetchDiffFeeRate(String uid, String productCd, Integer stageNo,
                                   String lendSource, Boolean usedEquity,
                                   String bank, String assetId) {

        // 如果支持权益，但是未使用权益，则息差利率值为：权益利率，如果支持权益，且使用了权益，则息差利率值为：风险定价
        if (BooleanUtils.isTrue(usedEquity)) {
            // 获取风险定价
            return loanCorePricingProxyService.safetyFetchRiskPricing(uid, productCd, stageNo, lendSource);
        }

        // 获取权益定价
        return loanCorePricingProxyService.safetyFetchEquityFeeRate(uid, lendSource, bank, assetId);
    }


    /**
     * 入参校验
     *
     * @param input 请求参数
     */
    private void inputParamCheck(TrialInput input) {
        Args.notNull(input, LendengineConstants.INPUT);
        Args.notNull(input.getAssetBank(), LendengineConstants.ASSET_BANK);
        input.validate();
    }
}
