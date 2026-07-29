package cn.caijiajia.lendengine.service.coupon;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author hh
 * DCP商城交易获取可用优惠券。无特殊定制逻辑，根据优惠券限制条件进行过滤
 * <p>
 * INTEREST_DISCOUNT("利息减免券"),
 * INTEREST_RATE_DISCOUNT("利率折扣券"),
 * TRADE_FULL_MINUS（"商城满减券"）
 */
@Service("dcpTransCouponFilterServiceImpl")
public class DcpTransCouponFilterServiceImpl implements AvailableCouponFilterFactory {

    private static final String COUPON_TYPE = "type";

    private static final String INTEREST_DISCOUNT = "INTEREST_DISCOUNT";

    private static final String INTEREST_RATE_DISCOUNT = "INTEREST_RATE_DISCOUNT";

    private static final String TRADE_FULL_MINUS = "TRADE_FULL_MINUS";

    private static final String YHQ_INTEREST = "YHQ_INTEREST";

    private static final String YHQ_FEERATE = "YHQ_FEERATE";

    @Autowired
    private AvailableCouponFilterService availableCouponFilterService;

    @Override
    @SuppressWarnings("unchecked")
    public List<CouponInfoBo> availableCoupons(Map<String, Object> couponMap, CouponFilterReq couponFilterReq) {

        List<CouponInfoBo> couponInfoList = availableCouponFilterService.passUseCheckLimitCouponList(couponMap, couponFilterReq);
        // 利率折扣券优先级>利息优惠券券>交易立减券
        List<CouponInfoBo> interestDiscountCoupons = Lists.newArrayList();
        List<CouponInfoBo> fixedRateCoupons = Lists.newArrayList();
        List<CouponInfoBo> mallFullCutCoupons = Lists.newArrayList();
        List<CouponInfoBo> yhqInterestCoupons = Lists.newArrayList();
        List<CouponInfoBo> yhqFeeRateCoupons = Lists.newArrayList();
        if (CollectionUtils.isEmpty(couponInfoList)) {
            return null;
        }
        couponInfoList.stream().forEach(couponInfoVo -> {
            switch (couponInfoVo.getType()) {
                case INTEREST_DISCOUNT:
                    interestDiscountCoupons.add(couponInfoVo);
                    break;
                case INTEREST_RATE_DISCOUNT:
                    fixedRateCoupons.add(couponInfoVo);
                    break;
                case TRADE_FULL_MINUS:
                    mallFullCutCoupons.add(couponInfoVo);
                    break;
                case YHQ_INTEREST:
                    yhqInterestCoupons.add(couponInfoVo);
                case YHQ_FEERATE:
                    yhqFeeRateCoupons.add(couponInfoVo);
                default:
                    break;
            }
        });
        // 利息减免券
        if (CollectionUtils.isNotEmpty(interestDiscountCoupons)) {
            interestDiscountCoupons.stream()
                    .sorted(Comparator.comparing(CouponInfoBo::getEffectiveTo))
                    .collect(Collectors.toList());
        }
        // 利率折扣券
        if (CollectionUtils.isNotEmpty(fixedRateCoupons)) {
            fixedRateCoupons.stream().sorted(Comparator.comparing(CouponInfoBo::getEffectiveTo)).collect(Collectors.toList());
        }
        // 免息券
        if (CollectionUtils.isNotEmpty(yhqInterestCoupons)) {
            yhqInterestCoupons.stream().sorted(Comparator.comparing(CouponInfoBo::getEffectiveTo)).collect(Collectors.toList());
        }
        // 利息优惠券 新
        if (CollectionUtils.isNotEmpty(yhqFeeRateCoupons)) {
            yhqFeeRateCoupons.stream().sorted(Comparator.comparing(CouponInfoBo::getEffectiveTo)).collect(Collectors.toList());
        }
        // 商城满减券 分为随机和固定
        List<CouponInfoBo> randomMallFullCutCoupons = Lists.newArrayList();
        List<CouponInfoBo> fixationMallFullCutCoupon = Lists.newArrayList();
        mallFullCutCoupons.stream().forEach(couponInfoVo -> {
            UseConditionsBo useConditionInfo = couponInfoVo.getUseConditionInfo().get(0);
            if (Objects.nonNull(useConditionInfo.getFluctuant()) && useConditionInfo.getFluctuant()) {
                randomMallFullCutCoupons.add(couponInfoVo);
            } else {
                fixationMallFullCutCoupon.add(couponInfoVo);
            }
        });
        // 随机满减券
        if (CollectionUtils.isNotEmpty(randomMallFullCutCoupons)) {
            randomMallFullCutCoupons.stream().sorted(Comparator.comparing(CouponInfoBo::getEffectiveTo)).collect(Collectors.toList());
        }
        // 固定满减券
        if (CollectionUtils.isNotEmpty(fixationMallFullCutCoupon)) {
            fixationMallFullCutCoupon.stream().sorted(Comparator.comparing(CouponInfoBo::getValue).thenComparing(CouponInfoBo::getEffectiveTo)).collect(Collectors.toList());
        }
        List<CouponInfoBo> sortedCouponInfoList = Lists.newArrayList();
        sortedCouponInfoList.addAll(fixedRateCoupons);
        sortedCouponInfoList.addAll(interestDiscountCoupons);
        sortedCouponInfoList.addAll(fixationMallFullCutCoupon);
        sortedCouponInfoList.addAll(randomMallFullCutCoupons);
        sortedCouponInfoList.addAll(yhqInterestCoupons);
        sortedCouponInfoList.addAll(yhqFeeRateCoupons);
        return sortedCouponInfoList;
    }
}
