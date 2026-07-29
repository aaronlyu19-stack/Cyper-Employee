package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.common.form.CouponForm;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/01.
 */
@FeignClient(value = "coupon", path = "/coupon")
public interface CouponDelegator {

    /**
     * 获取优惠券详情
     *
     * @param couponId 优惠券id
     * @return 优惠券详情
     */
    @GetMapping(value = "/coupon/coupon/{couponId}")
    CouponVo getCouponDetails(@PathVariable("couponId") String couponId);

    /**
     * 获取用户已激活优惠券列表(可按类型获取) 无校验
     *
     * @param uid    用户id
     * @param params 查询参数
     * @return 优惠券列表
     */
    @GetMapping("/coupon/coupons/{uid}/available/internal")
    Map<String, Object> getRpcUserAvailableCoupons(@PathVariable("uid") String uid, @RequestParam Map<String, String> params);

    /**
     * 兑换优惠券
     *
     * @param couponForm 优惠券信息
     * @return 优惠券详情
     */
    @PostMapping("coupon/redeem/internal")
    CouponVo internalRedeemCoupon(@RequestBody CouponForm couponForm);

}

