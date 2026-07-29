package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.common.form.CouponForm;
import cn.caijiajia.coupon.common.form.CouponRecoverForm;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/02.
 */
@Component
public class CouponRpc {

    @Autowired
    private CouponDelegator couponDelegator;

    @Autowired
    private CouponFeignClient couponFeignClient;

    /**
     * 获取用户可用优惠券
     * @param couponId  优惠券id
     * @return 优惠券详情
     */
    public CouponVo getCouponDetails(String couponId) {
        return couponDelegator.getCouponDetails(couponId);
    }

    /**
     * 获取用户可用优惠券
     * @param uid  用户id
     * @param type  优惠券类型
     * @return 优惠券详情
     */
    public List<CouponVo> internalGetUserAvailableCoupons(String uid, String type) {
        Map<String, String> parameters = new HashMap();
        parameters.put("type", type);

        Map<String, Object> result = couponDelegator.getRpcUserAvailableCoupons(uid, parameters);
        List<CouponVo> couponVos = this.getCouponVo(result, uid, type);
        return JSON.parseArray(JSON.toJSONString(couponVos), CouponVo.class);
    }

    /**
     * 获取用户可用优惠券
     * @param couponForm  优惠券信息
     * @return 优惠券详情
     */
    public CouponVo internalRedeemCoupon(CouponForm couponForm) {
        return couponDelegator.internalRedeemCoupon(couponForm);
    }

    /**
     * 优惠券回收
     * @param couponRecoverForm  优惠券回收参数
     */
    public void couponRecovery(CouponRecoverForm couponRecoverForm) {
        couponFeignClient.recoverCoupon(couponRecoverForm);
    }

    /**
     * 获取用户可用优惠券
     * @param uid  用户id
     * @param type  优惠券类型
     * @return 优惠券详情
     */
    private List<CouponVo> getCouponVo(Map<String, Object> map, String uid, String type) {
        List<CouponVo> couponVos = new ArrayList();
        if (map == null) {
            return couponVos;
        } else {
            Map<String, Object> responseMap = map;
            if (responseMap != null && responseMap.size() >= 1 && responseMap.containsKey("coupons")) {
                try {
                    return (List) responseMap.get("coupons");
                } catch (ClassCastException var7) {
                    throw new CjjServerException(1001, "获取以下用户可用优惠券失败：" + uid + "，优惠券类型为：" + type);
                }
            } else {
                return couponVos;
            }
        }
    }
}
