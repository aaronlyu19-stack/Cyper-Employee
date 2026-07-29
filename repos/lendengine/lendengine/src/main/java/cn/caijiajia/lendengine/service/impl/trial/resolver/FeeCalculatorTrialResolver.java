package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.impl.trial.adapter.LendSchemeAdaptor;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.ITrialResolver;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.LEUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * 新试算-直接调用feecalculator
 *
 * @Author: houjun
 * @Date: 2018/5/17 17:06
 * @Description:
 */
@Service("feeCalculatorTrialResolver")
@Slf4j
public class FeeCalculatorTrialResolver extends TrialResolverBase implements ITrialResolver {

    @Autowired
    private LendSchemeAdaptor lendSchemeAdaptor;

    @Autowired
    private LoanCoreTrialService loanCoreTrialService;

    @Autowired
    private ProductConfigProvider productConfigProvider;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private SafetyRpc safetyRpc;

    @Autowired
    private Configs configs;

    /**
     * 仅借款第二步「借款试算」使用
     */
    @Override
    public TrialOutput trial(TrialInput input) throws CjjServerException {
        Args.notNull(input, "input");
        input.validate();
        Args.notNull(input.getAssetBank(), "assetBank");
        String actualAccType = functions.calcActualAccType(input.getUid(), input.getBizType().name(), input.getAssetBank(), input.getAssetProductId());
        //loan进行试算，设置分期
        LeLoanTrialResp loanTrialResp = doLoanTrial(input, actualAccType);

        // 构建试算结果
        return super.buildTrialOutput(input, loanTrialResp, null);
    }

    private LeLoanTrialResp doLoanTrial(TrialInput input, String actualAccType) {
        if (input.getLendSource() == null && BizTypeCode.isEcomPay(input.getBizType())) {
            // 逻辑兼容用，tradeOrder 借款提交时，会将这个值刷掉，现保证这两个接口的一致性
            LELog.warn(log, null, () -> "上游试算接口调用时，lendSource字段传值有误，现传入默认值");
            input.setLendSource(LendSourceCode.STAGESTORE.name());
        }

        // 灰度判断: 使用新架构直接调用 LoanCoreTrialService 或使用旧实现 LendSchemeAdaptor
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.LOAN_TRIAL_REFACTOR_GRAY, input.getUid(), configs.getFunGraySwitchNew())) {
            return doLoanTrialNew(input);
        } else {
            return lendSchemeAdaptor.loanTrialV2(input);
        }
    }

    /**
     * 新架构实现 - 直接调用 LoanCoreTrialService
     * 复制 LendSchemeAdaptor.loanTrialV2(TrialInput) 的转换逻辑
     */
    private LeLoanTrialResp doLoanTrialNew(TrialInput input) {
        // 1. 构建 LeLoanTrialReq (复制 LendSchemeAdaptor.buildLeLoanTrialReqUnified 的逻辑)
        LeLoanTrialReq loanTrialReq = buildLeLoanTrialReq(input);

        // 2. 直接调用核心试算服务
        return loanCoreTrialService.trial(loanTrialReq);
    }

    /**
     * 构建试算请求
     * 复制自 LendSchemeAdaptor.buildLeLoanTrialReqUnified 的逻辑
     */
    private LeLoanTrialReq buildLeLoanTrialReq(TrialInput input) {
        // 1. 计算产品编码
        String productCd = BizTypeToProductCdConverter.calcProductCd(
            input.getProductCd(), input.getBizType(), input.getProduct(),
            input.getBizTypeTag(), LendSourceService.transferToAlias(input.getLendSource())
        );

        // 2. 查询年化费率
        String annualFeeRate = loanCorePricingProxyService.safetyFetchAnnualFeeRate(
                input.getUid(), productCd, input.getStage(),
                input.getLendSource(), input.getHasUsedEquity(), FEE_PACKAGE_PRODUCT_CLASS,
                input.getAssetBank(), input.getAssetProductId());

        // 3. 构建请求对象
        LeLoanTrialReq loanTrialReq = new LeLoanTrialReq();
        loanTrialReq.setUid(input.getUid());
        loanTrialReq.setBizSerial(input.getBizSerial());
        loanTrialReq.setTotalStage(input.getStage());
        loanTrialReq.setPrincipal(input.getLendAmount());
        loanTrialReq.setAccountType(productConfigProvider.safetyAccountType(productCd));
        loanTrialReq.setProductCd(productCd);
        loanTrialReq.setLendDate(Date.from(Instant.now()));
        loanTrialReq.setAnnualFeeRate(LEUtils.safetyDivide100(annualFeeRate).toString());
        loanTrialReq.setBank(input.getAssetBank());
        loanTrialReq.setAssetId(input.getAssetProductId());
        loanTrialReq.setCycleInterval(input.getCycleInterval());
        loanTrialReq.setCycleType(input.getCycleType());
        loanTrialReq.setFlowScene(LoanServiceMapLeSceneEnum.HEAVY_TRIAL.getCode());
        loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);

        // 4. 处理优惠券 (从 couponId 查询)
        loanTrialReq.setCoupon(queryCoupon(input.getCouponId()));

        return loanTrialReq;
    }

    /**
     * 查询优惠券
     * 复制自 LendSchemeAdaptor.convertCouponUnified 的逻辑
     */
    private cn.caijiajia.lendengine.bo.Coupon queryCoupon(String couponId) {
        if (StringUtils.isNotBlank(couponId)) {
            try {
                return safetyRpc.getCoupon(couponId);
            } catch (CjjServerException e) {
                // 优惠券不可用时会进此异常,按照未传优惠券处理
                LELog.warn(log, null, () -> "优惠券不可用：" + couponId);
            }
        }
        return null;
    }
}
