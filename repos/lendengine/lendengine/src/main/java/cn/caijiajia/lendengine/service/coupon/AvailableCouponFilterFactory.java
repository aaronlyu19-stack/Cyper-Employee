package cn.caijiajia.lendengine.service.coupon;


import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;

import java.util.List;
import java.util.Map;

/**
 * @author 黄昊
 * @date 2024/6/11 11:03 AM
 */
public interface AvailableCouponFilterFactory {

    /**
     * availableCoupons 对获取到的可用优惠券进行条件过滤
     *
     * @param couponMap       优惠券列表
     * @param couponFilterReq 优惠券校验请求
     * @return Map<String, Object>
     */
    List<CouponInfoBo> availableCoupons(Map<String, Object> couponMap, CouponFilterReq couponFilterReq);
}
