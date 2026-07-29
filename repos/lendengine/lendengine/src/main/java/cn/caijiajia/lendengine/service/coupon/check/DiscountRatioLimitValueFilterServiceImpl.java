package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.pricing.common.req.UserPricingMultiGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author hh利率下限校验
 */
@Service
public class DiscountRatioLimitValueFilterServiceImpl implements CouponUseLimitCheck {

    private static final String ANNUAL_FEE_RATE = "annualFeeRate";

    @Autowired
    private PricingFeignClient pricingFeignClient;

    /**
     * 检查优惠券使用条件是否符合要求。
     * 此方法主要用于在使用优惠券前，验证用户是否满足特定的折扣率限制条件。
     *
     * @param couponFilterReq   优惠券过滤请求对象，包含业务类型和用户ID等信息。
     * @param useConditionsInfo 使用条件信息对象，包含折扣率限制值等信息。
     * @param couponInfoBo      优惠券信息对象，暂未在方法内使用，可能用于未来的扩展。
     * @return 返回一个布尔值，表示优惠券使用是否符合条件。如果符合条件，返回true；否则返回false。
     */
    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 如果使用条件信息为空或折扣率限制值为空，则认为条件符合，直接返回true。
        if (Objects.isNull(useConditionsInfo) || Objects.isNull(useConditionsInfo.getDiscountRatioLimitValue())) {
            return true;
        }

        // 将折扣率限制值转换为小数形式。
        Double discountRatioLimitValueByConfiguration = useConditionsInfo.getDiscountRatioLimitValue() / 100;

        // 根据用户uid获取用户定价利率
        List<UserLevelPricingBo> userLevelPricingBoList = pricingFeignClient.syntheticQueryUserLevelPricing(UserPricingMultiGetReq.builder().businessType(couponFilterReq.getBusinessType()).uid(couponFilterReq.getUid()).build());

        // 如果用户的定价信息为空，则认为条件不符合，返回false。
        StagePricingBo stagePricingInfo = null;
        if (CollectionUtils.isEmpty(userLevelPricingBoList)) {
            return false;
        }

        // 遍历用户的定价信息，找到与业务类型匹配的定价信息。
        List<StagePricingBo> stagePricingBos = Lists.newArrayList();
        for (UserLevelPricingBo userLevelPricingBo : userLevelPricingBoList) {
            if (userLevelPricingBo.getProductCd().equals(couponFilterReq.getBizType())) {
                stagePricingBos = userLevelPricingBo.getStagePricingBoList();
                break;
            }
        }

        // 如果定价信息为空，则认为条件不符合，返回false。
        if (CollectionUtils.isEmpty(stagePricingBos)) {
            return false;
        }

        // 在定价信息中，找到与交易和类型匹配的特定定价信息。
        for (StagePricingBo stagePricingBo : stagePricingBos) {
            if (stagePricingBo.getStageNo().equals(couponFilterReq.getTransStage().toString()) && stagePricingBo.getFeeType().equals(ANNUAL_FEE_RATE)) {
                stagePricingInfo = stagePricingBo;
                break;
            }
        }

        // 如果没有找到匹配的定价信息，则认为条件不符合，返回false。
        if (Objects.isNull(stagePricingInfo)) {
            return false;
        }

        // 系统用户定价
        Double discountRatioLimitValue = stagePricingInfo.getFeeValue();

        // 比较系统设定的折扣率限制值和用户实际的折扣率值，判断是否符合使用条件。
        if (discountRatioLimitValue >= discountRatioLimitValueByConfiguration) {
            return true;
        } else {
            return false;
        }
    }

}
