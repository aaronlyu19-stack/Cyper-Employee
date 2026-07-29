package cn.caijiajia.feecalculator.service.v2.coupon;

import cn.caijiajia.feecalculator.service.v2.coupon.impl.*;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LendCouponMethodFactory {

    @Autowired
    private InterestCouponServiceImpl interestCouponService;
    @Autowired
    private DiscountCouponServiceImpl discountCouponService;
    @Autowired
    private TradeFullMinusCouponServiceImpl tradeFullMinusCouponServiceImpl;
    @Autowired
    private InterestReduceCouponServiceImpl interestReduceCouponService;
    @Autowired
    private FreeCouponServiceImpl freeCouponService;

    public LendCouponService getLendCouponService(CouponTypeEnum couponTypeEnum){

        LendCouponService lendCouponService = null;
        switch (couponTypeEnum) {
            case INTEREST:// 首期息费减免券
                lendCouponService = interestCouponService;
                break;
            case FIXED_RATE_COUPON:// 固定利率券
            case INTEREST_DISCOUNT_COUPON:// 利率折扣券
            case INTEREST_RATE_DISCOUNT:// 利率折扣券(无面额上限)
                lendCouponService = discountCouponService;
                break;
            case TRADE_FULL_MINUS:// 交易满减券
                lendCouponService = tradeFullMinusCouponServiceImpl;
                break;
            case INTEREST_DISCOUNT:// 利息优惠券
                lendCouponService = interestReduceCouponService;
                break;
            case INTEREST_FREE_NEW:// 免息券
                lendCouponService = freeCouponService;
                break;
            default:
                log.error("优惠券类型异常:{}", couponTypeEnum);
        }
        return lendCouponService;
    }

}
