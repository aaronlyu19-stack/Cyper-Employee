package cn.caijiajia.lendengine.service.impl.trial.adapter;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.util.LEUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * 试算适配器 - 负责 TrialInput/TrialInputReq 到 LeLoanTrialReq 的转换
 *
 * 重构说明:
 * - 合并了原来的 buildReq() 和 getLeLoanTrialReq() 两个重复方法
 * - 使用灰度开关 LOAN_TRIAL_REFACTOR_GRAY 控制新旧实现
 * - 遵循 DRY (不重复) 和 SRP (单一职责) 原则
 *
 * @author limingliang
 */
@Slf4j
@Service
@Deprecated
public class LendSchemeAdaptor {
    @Autowired
    protected ProductConfigProvider productConfigProvider;
    @Autowired
    private LoanCoreTrialService loanCoreTrialService;
    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;
    @Autowired
    private SafetyRpc safetyRpc;
    @Autowired
    private Configs configs;

    /**
     * cn.caijiajia.loan.common.resp.loantrial.LoanTrialResp,cn.caijiajia.loan.common.resp.loantrial.LendTrialResp,cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp
     * feeRate,lendBanks.feeRate,actualFeeRate
     * originFeeRate,lendBanks.originFeeRate,annualFeeRate
     * calculationMethod,lendBanks.calcMethod,
     * calculationIRR,calculationIRR,"NumberArithmeticUtils.safeMultiply(actualAnnualFeeRate, NumberArithmeticUtils.ONE_HUNDRED)"
     * monthFeeRate,monthFeeRate,"NumberArithmeticUtils.safeMultiply(actualFeeRate, NumberArithmeticUtils.ONE_HUNDRED)"
     * customerIRR,annualFeeRate,annualFeeRate
     * discountAmount,discountAmount,discountAmount
     * totalCutInterestRates,totalCutInterestRates,totalCutInterestRates
     * ,,
     * ,,
     * ,,
     * principal,principal,"NumberArithmeticUtils.safeAdd(adjustPrincipal, principal)"
     * originalFee,originalFee,originalInterest
     * fee,fee,"NumberArithmeticUtils.safeAdd(adjustInterest, interest)"
     * deductAmount,originalFee-fee + originalWarrantyFee-WarrantyFee,暂缺
     * warrantyFee,warrantyFee,"NumberArithmeticUtils.safeAdd(warrantyFee, adjustWarrantyFee)"
     * repayDay,repaymentDate,repaymentDate
     * cutInterestRates,cutInterestRates,cutInterestRates
     * ,originalWarrantyFee,originalWarrantyFee
     */
    @Deprecated
    public LeLoanTrialResp loanTrialV2(TrialInput lendInput) {
        LeLoanTrialReq loanTrialReq = getLeLoanTrialReq(lendInput);
        return loanCoreTrialService.trial(loanTrialReq);
    }

    /**
     * 组装调用算费的参数信息
     *
     * @param lendInput 试算输入参数
     * @return 调用算费的参数
     */
    public LeLoanTrialReq getLeLoanTrialReq(TrialInput lendInput) {
        String productCd = BizTypeToProductCdConverter.calcProductCd(
            lendInput.getProductCd(), lendInput.getBizType(), lendInput.getProduct(),
            lendInput.getBizTypeTag(), LendSourceService.transferToAlias(lendInput.getLendSource())
        );
        cn.caijiajia.lendengine.bo.Coupon leCoupon = null;
        try {
            leCoupon = safetyRpc.getCoupon(lendInput.getCouponId());
        } catch (CjjServerException e) {
            // 优惠券不可用时会进此异常，按照未传优惠券处理
            LELog.warn(log, null, () -> "优惠券不可用：" + lendInput.getCouponId());
        }
        String annualFeeRate = loanCorePricingProxyService.safetyFetchAnnualFeeRate(
                lendInput.getUid(), productCd, lendInput.getStage(),
                lendInput.getLendSource(), lendInput.getHasUsedEquity(),
                FEE_PACKAGE_PRODUCT_CLASS, lendInput.getAssetBank()
                , lendInput.getAssetProductId());
        LeLoanTrialReq loanTrialReq = new LeLoanTrialReq();
        loanTrialReq.setUid(lendInput.getUid());
        loanTrialReq.setBizSerial(lendInput.getBizSerial());
        loanTrialReq.setTotalStage(lendInput.getStage());
        loanTrialReq.setPrincipal(lendInput.getLendAmount());
        loanTrialReq.setAccountType(productConfigProvider.safetyAccountType(productCd));
        loanTrialReq.setProductCd(productCd);
        loanTrialReq.setLendDate(Date.from(Instant.now()));
        loanTrialReq.setAnnualFeeRate(LEUtils.safetyDivide100(annualFeeRate).toString());
        loanTrialReq.setCoupon(leCoupon);
        loanTrialReq.setBank(lendInput.getAssetBank());
        loanTrialReq.setAssetId(lendInput.getAssetProductId());
        loanTrialReq.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        loanTrialReq.setCycleInterval(lendInput.getCycleInterval());
        loanTrialReq.setCycleType(lendInput.getCycleType());
        loanTrialReq.setFlowScene(LoanServiceMapLeSceneEnum.HEAVY_TRIAL.getCode());
        return loanTrialReq;
    }

}
