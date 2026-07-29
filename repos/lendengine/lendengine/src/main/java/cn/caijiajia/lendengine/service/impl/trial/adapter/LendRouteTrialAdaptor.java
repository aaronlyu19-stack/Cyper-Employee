package cn.caijiajia.lendengine.service.impl.trial.adapter;

import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto.BizDecisionCommonLendRouteReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.FeeRateAdaptorUtils;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.req.LeLoanTrialReq;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loan.utils.NumberArithmeticUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Date;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendRouteTrialAdaptor {

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private LoanCoreTrialService loanCoreTrialService;

    @Autowired
    private LendengineFunctions functions;

    public String trialForActualAnnualFeeRate(BizDecisionCommonLendRouteReq lendRouteV3Bo, String preBank, String preAssetId) {
        return trialForActualAnnualFeeRate(
                lendRouteV3Bo.getUid(),
                lendRouteV3Bo.getBizSerial(),
                lendRouteV3Bo.getBizType(),
                lendRouteV3Bo.getProductCd(),
                lendRouteV3Bo.getLendAmount(),
                lendRouteV3Bo.getStage(),
                lendRouteV3Bo.getCouponId(),
                lendRouteV3Bo.getLendSource(),
                lendRouteV3Bo.getLendRouteWay(),
                lendRouteV3Bo.getHasUsedEquity(),
                preBank,
                preAssetId
        );
    }

    /**
     * 试算实际年化费率(解耦版本)
     *
     * @param uid           用户ID
     * @param bizSerial     业务流水号
     * @param bizType       业务类型
     * @param productCd     产品代码
     * @param lendAmount    借款金额
     * @param stage         分期数
     * @param couponId      优惠券ID
     * @param lendSource    借款来源
     * @param lendRouteWay  路由方式
     * @param hasUsedEquity 是否使用权益
     * @return 实际年化费率
     */
    public String trialForActualAnnualFeeRate(String uid, String bizSerial, String bizType, String productCd,
                                              Integer lendAmount, Integer stage, String couponId,
                                              String lendSource, LendRouteWayEnum lendRouteWay, Boolean hasUsedEquity,
                                              String bank, String assetId) {
        if (lendRouteWay == LendRouteWayEnum.OUT_AD) {
            return null;
        }
        Coupon coupon = null;
        if (StringUtils.isNotBlank(couponId)) {
            coupon = lendBizCacheProxyService.safetyCoupon(bizSerial, couponId, LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
        }
        // 路由时券后利率获取
        String annualFeeRate = loanCorePricingProxyService.safetyFetchAnnualFeeRate(uid,
                productCd, stage, lendSource, hasUsedEquity, FEE_PACKAGE_PRODUCT_CLASS, bank, assetId);

        boolean needTrial = functions.needTrialForCoupon(coupon);
        if (needTrial) {
            LeLoanTrialReq req = buildLeLoanTrialReq(uid, bizSerial, bizType, productCd, lendAmount, stage, annualFeeRate, coupon);
            LeLoanTrialResp resp = loanCoreTrialService.trial(req);
            BigDecimal actualAnnualReeRate = NumberArithmeticUtils.safeMultiply(resp.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED);
            return FeeRateAdaptorUtils.convertBigDecimalStr(actualAnnualReeRate);
        }
        return annualFeeRate;
    }

    /**
     * 试算实际年化费率(解耦版本)
     *
     * @param uid           用户ID
     * @param bizSerial     业务流水号
     * @param bizType       业务类型
     * @param productCd     产品代码
     * @param lendAmount    借款金额
     * @param stage         分期数
     * @param couponId      优惠券ID
     * @return 实际年化费率
     */
    public String trialForActualAnnualFeeRateForPoll(String uid, String bizSerial, String bizType, String productCd,
                                                     Integer lendAmount, Integer stage, String couponId, String annualFeeRate) {
        Coupon coupon = null;
        if (StringUtils.isNotBlank(couponId)) {
            coupon = lendBizCacheProxyService.safetyCoupon(bizSerial, couponId, LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
        }
        boolean needTrial = functions.needTrialForCoupon(coupon);
        if (needTrial) {
            LeLoanTrialReq req = buildLeLoanTrialReq(uid, bizSerial, bizType, productCd, lendAmount, stage, annualFeeRate, coupon);
            LeLoanTrialResp resp = loanCoreTrialService.trial(req);
            BigDecimal actualAnnualReeRate = NumberArithmeticUtils.safeMultiply(resp.getActualAnnualFeeRate(), NumberArithmeticUtils.ONE_HUNDRED);
            return FeeRateAdaptorUtils.convertBigDecimalStr(actualAnnualReeRate);
        }
        return annualFeeRate;
    }


    private LeLoanTrialReq buildLeLoanTrialReq(String uid, String bizSerial, String bizType, String productCd, Integer lendAmount, Integer stage, String annualFeeRate, Coupon coupon) {
        LeLoanTrialReq req = new LeLoanTrialReq();
        req.setUid(uid);
        req.setBizSerial(bizSerial);
        req.setTotalStage(stage);
        req.setPrincipal(lendAmount);
        req.setAccountType(bizType);
        req.setProductCd(productCd);
        req.setAnnualFeeRate(LEUtils.safetyDivide100(annualFeeRate).toString());
        req.setCoupon(coupon);
        req.setLendDate(Date.from(Instant.now()));
        req.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        return req;
    }

    private LeLoanTrialReq buildLeLoanTrialReq(BizDecisionCommonLendRouteReq lendRouteV3Bo, String annualFeeRate, Coupon coupon) {
        LeLoanTrialReq req = new LeLoanTrialReq();
        req.setUid(lendRouteV3Bo.getUid());
        req.setBizSerial(lendRouteV3Bo.getBizSerial());
        req.setTotalStage(lendRouteV3Bo.getStage());
        req.setPrincipal(lendRouteV3Bo.getLendAmount());
        req.setAccountType(lendRouteV3Bo.getBizType());
        req.setProductCd(lendRouteV3Bo.getProductCd());
        req.setAnnualFeeRate(LEUtils.safetyDivide100(annualFeeRate).toString());
        req.setCoupon(coupon);
        req.setLendDate(Date.from(Instant.now()));
        req.setLendTrialScene(LendTrialSceneEnum.LEND_TRIAL);
        return req;
    }

}
