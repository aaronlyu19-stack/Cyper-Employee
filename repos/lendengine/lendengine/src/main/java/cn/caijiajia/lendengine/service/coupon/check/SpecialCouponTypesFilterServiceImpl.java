package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.coupon.common.constants.CouponType;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.ProductInfo;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.UseCouponBusinessTypeEnum;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.coupon.AccountService;
import cn.caijiajia.lendengine.service.coupon.UniversalHandleService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.util.Objects;

import static cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService.FEE_PACKAGE_PRODUCT_CLASS;

/**
 * @author shijiahui
 */
@Service
@Slf4j
public class SpecialCouponTypesFilterServiceImpl implements CouponUseLimitCheck {
    private static final String PERCENT_TAG = "%";
    @Autowired
    private AccountService accountService;
    @Autowired
    private Configs configs;
    @Autowired
    private UniversalHandleService universalHandleService;
    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        Boolean ableUse = true;
        // 利率折扣券
        if (CouponType.FIXED_RATE_COUPON.name().equals(couponInfoBo.getType())) {
            Double customRate = getCustomRate(couponFilterReq);
            // 没有查到客户年化
            if (customRate == null) {
                // 预借款没账户，置灰
                couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_MSG);
                couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_CODE);
                return false;
            }

            String fixedRateStr = useConditionsInfo.getFixedRate();
            ableUse = rateCouponAbleUse(fixedRateStr, customRate);
        } else if (CouponType.INTEREST_DISCOUNT_COUPON.name().equals(couponInfoBo.getType())) {
            //利息减免券
            ableUse = discountCouponCanUse(couponFilterReq, useConditionsInfo);
        } else if (CouponType.INTEREST_RATE_DISCOUNT.name().equals(couponInfoBo.getType())) {
            ableUse = interestRateDiscountCanUse(couponFilterReq, useConditionsInfo);
        } else if (CouponType.YHQ_FEERATE.name().equals(couponInfoBo.getType())) {
            ableUse = interestRateDiscountCanUseNew(couponFilterReq, useConditionsInfo);
        }

        if (!ableUse) {
            couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_MSG);
            couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_CUSTOM_RATE_CODE);
        }
        return ableUse;
    }

    /**
     * @param couponFilterReq
     * @param useConditionsInfo
     * @return
     */
    public Boolean interestRateDiscountCanUseNew(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo) {
        try {
            Double customRate;
            if (UseCouponBusinessTypeEnum.FLASH_PAY.name().equals(couponFilterReq.getBizType()) || UseCouponBusinessTypeEnum.STORE_PAY.name().equals(couponFilterReq.getBizType())) {
                customRate = universalHandleService.getUserPricing(couponFilterReq.getUid(), couponFilterReq.getBizType(), couponFilterReq.getBusinessType(), couponFilterReq.getTransStage());
            } else {
                customRate = getCustomRate(couponFilterReq);
            }

            // 没有查到客户年化
            if (customRate == null) {
                return false;
            }
            boolean ableUse;
            // 固定比例
            if (Objects.nonNull(useConditionsInfo.getFixedFeerate())) {
                double fixRate = useConditionsInfo.getFixedFeerate().doubleValue();
                ableUse = customRate > fixRate;
                if (!ableUse) {
                    return false;
                }
            }
            // 折扣利率
            if (Objects.nonNull(useConditionsInfo.getFeerateDiscountLimit())) {
                return customRate > useConditionsInfo.getFeerateDiscountLimit().doubleValue();
            }
        } catch (Exception e) {
            log.info("利率折扣校验失败:{}", JSON.toJSONString(couponFilterReq), e);
            return false;
        }
        return true;
    }


    private Boolean rateCouponAbleUse(String fixRateStr, Double customRate) {
        log.info("FIXED_RATE_COUPON获取年化利率:{},fixRateStr:{},uid:{}", customRate, fixRateStr, ParameterThreadLocal.getUid());
        if (StringUtils.isEmpty(fixRateStr)) {
            return true;
        }
        double fixRate;
        try {
            // 9.00%
            String substring = fixRateStr.substring(0, fixRateStr.indexOf(PERCENT_TAG));
            fixRate = Double.parseDouble(substring);
        } catch (Exception e) {
            log.warn(String.format("利率折扣券校验异常:fixRate:{%s}", fixRateStr), e);
            return false;
        }

        //  券利率 > 切线 && 券利率 < 客户定价
        return fixRate > configs.getFixedRatMax() && fixRate < customRate;
    }


    private Boolean discountCouponCanUse(CouponFilterReq input, UseConditionsBo useConditions) {
        boolean ableUse = true;

        //获取年化利率
        Double annualFeeRate = getCustomRate(input);
        if (annualFeeRate == null) {
            // 预借款没账户，置灰
            return false;
        }

        String discountRatioStr = useConditions.getDiscountRatio();

        if (StringUtils.isNotEmpty(discountRatioStr)) {
            try {
                // 67.89%,转换的结果是0.6789
                Double discountRatio = (Double) NumberFormat.getPercentInstance().parse(discountRatioStr);
                log.info("INTEREST_DISCOUNT_COUPON获取年化利率:{},discountRatio:{},uid:{}", annualFeeRate, discountRatio, ParameterThreadLocal.getUid());
                if ((1.0 - discountRatio) * annualFeeRate < configs.getFixedRatMax()) {
                    ableUse = false;
                }
            } catch (Exception e) {
                log.warn("优惠券解析失败", e);
                ableUse = false;
            }
        }
        return ableUse;
    }

    private boolean interestRateDiscountCanUse(CouponFilterReq input, UseConditionsBo useConditions) {
        boolean ableUse = true;
        Double customRate = getCustomRate(input);
        // 没有查到客户年化
        if (customRate == null) {
            // 预借款没账户，置灰
            return false;
        }
        Double discountRatioLimitValue = useConditions.getDiscountRatioLimitValue();
        log.info("INTEREST_RATE_DISCOUNT获取年化利率:{},discountRatioLimitValue:{},uid:{}", customRate, discountRatioLimitValue, ParameterThreadLocal.getUid());
        try {
            if (discountRatioLimitValue != null) {
                // qcc 产品说 比较下限就行了，本身折扣比例*定价与下限会取大的
                ableUse = customRate > discountRatioLimitValue;
            }
        } catch (Exception e) {
            log.warn("优惠券解析失败", e);
            ableUse = false;
        }
        return ableUse;
    }

    /**
     * 获取用户定价
     *
     * @param req 优惠券获取请求参数
     * @return 用户定价
     */
    private Double getCustomRate(CouponFilterReq req) {
        try {
            String productCd = req.getProductCd();
            if (StringUtils.isBlank(productCd)) {
                ProductInfo productInfo = accountService.getProductInfo(req);
                if (Objects.isNull(productInfo)) {
                    return null;
                }
                productCd = productInfo.getProductCd();
            }
            String annualFeeRate = loanCorePricingProxyService.safetyFetchAnnualFeeRate(req.getUid(), productCd, req.getTransStage(),
                    LendSourceCode.HB.name(), req.getHasUsedEquity(), FEE_PACKAGE_PRODUCT_CLASS, req.getAssetBank(), req.getAssetProductId());
            if (StringUtils.isBlank(annualFeeRate)) {
                return null;
            }
            return Double.valueOf(annualFeeRate);
        } catch (Exception e) {
            log.info("获取用户定价异常,{}", JSON.toJSONString(req), e);
            return null;
        }
    }
}
