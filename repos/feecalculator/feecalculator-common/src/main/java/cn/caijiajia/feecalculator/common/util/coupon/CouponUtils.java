package cn.caijiajia.feecalculator.common.util.coupon;

import cn.caijiajia.productconfig.common.bo.Coupon;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;


@UtilityClass
public class CouponUtils {
    public static Coupon convertJsonObjectToCoupon(String couponId, JSONObject couponJsonObj) {
        if (StringUtils.isBlank(couponId)) {
            return null;
        }
        Coupon coupon = new Coupon();
        coupon.setCouponId(couponId);
        coupon.setUseConditions(couponJsonObj.getString("useConditions"));
        coupon.setCouponTypeEnum(CouponTypeEnum.NONE);

        final String type = couponJsonObj.getString("type");
        Arrays.stream(CouponTypeEnum.values()).filter(cte -> cte.toString().equals(type))
                .findFirst().ifPresent(couponTypeEnum -> {

            coupon.setCouponTypeEnum(couponTypeEnum);
            // 按照元处理
            coupon.setValue(couponJsonObj.getIntValue("value"));
        });
        return coupon;
    }
}
