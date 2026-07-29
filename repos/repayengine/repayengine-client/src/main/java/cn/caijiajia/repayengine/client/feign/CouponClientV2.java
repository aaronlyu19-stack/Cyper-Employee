package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.coupon.commonv2.constants.CouponStatus;
import cn.caijiajia.coupon.commonv2.domain.vo.CouponVo;
import cn.caijiajia.coupon.commonv2.form.CouponForm;
import cn.caijiajia.coupon.feignclientv2.CouponFeignClient;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * @description: CouponFeignClient
 * @author: wuqingwu
 * @create: 2023/10/19 10:52
 */
@Service
public class CouponClientV2 {

    @Autowired
    private CouponFeignClient couponFeignClient;


    /**
     * 修改优惠券：状态修改为 USED
     *
     * @param uid
     * @param couponId couponId
     * @param orderId  - 使用优惠券的订单号，传 incomeserials
     **/
    public boolean writeOffCouponByCouponId(String uid, String couponId, CouponTypeEnum couponType, String orderId,Integer deductAmount) {
        CouponForm couponForm = new CouponForm();
        couponForm.setUid(uid);
        couponForm.setCouponId(couponId);
        couponForm.setOrderId(orderId);
        couponForm.setDeductAmount(BigDecimal.valueOf(deductAmount));
        couponForm.setCouponType(couponType.name());

        CouponVo couponVo = couponFeignClient.internalRedeemCoupon(couponForm);
        if (couponVo == null || !CouponStatus.USED.equals(couponVo.getStatus())) {
            return false;
        }
        return true;
    }

}
