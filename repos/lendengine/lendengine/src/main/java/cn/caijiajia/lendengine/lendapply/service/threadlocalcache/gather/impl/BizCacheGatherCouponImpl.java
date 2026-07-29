package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.bo.Coupon;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 优惠券
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherCouponImpl implements IBizCacheService<String, Coupon> {

    @Autowired
    protected SafetyRpc safetyRpc;

    @Override
    public Coupon fetch(String couponId) {
        return safetyRpc.getCoupon(couponId);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.COUPON;
    }
}
