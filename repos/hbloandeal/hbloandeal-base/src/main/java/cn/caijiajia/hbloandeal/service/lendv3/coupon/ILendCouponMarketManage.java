package cn.caijiajia.hbloandeal.service.lendv3.coupon;

import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponMarketStrategy;

public interface ILendCouponMarketManage {

    CouponMarket executionStrategy(LendCouponMarketStrategy lendCouponMarketStrategy);

}
