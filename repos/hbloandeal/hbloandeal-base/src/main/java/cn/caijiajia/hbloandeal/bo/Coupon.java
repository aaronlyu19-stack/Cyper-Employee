package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.hbloandeal.common.enums.CouponTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

/**
 * @ClassName Coupon
 * @Description 优惠券
 * @Author wangzhenbin
 * @Date 2019/3/19 7:46 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Coupon {

    private CouponTypeEnum couponTypeEnum;

    private int value;

    private String couponId;

    private String useConditions;

    public boolean isValid(Integer principle, Integer stage, String businessType) {
        if (StringUtils.isEmpty(useConditions)) {
            return true;
        }

        JSONArray jsonArray = JSON.parseArray(useConditions);
        for (Object json : jsonArray) {
            CouponCondition condition = JSON.parseObject(json.toString(), CouponCondition.class);

            if (!CollectionUtils.isEmpty(condition.getApplyToBizTypes()) && !condition.getApplyToBizTypes().contains(businessType)) {
                continue;
            }

            if (condition.getMinLoan() != null && condition.getMinLoan() * 100 > principle) {
                continue;
            }

            if (condition.getMinStages() != null && condition.getMinStages() > stage) {
                continue;
            }

            if (condition.getMaxStages() != null && condition.getMaxStages() < stage) {
                continue;
            }

            if (condition.getMaxLoan() != null && condition.getMaxLoan() * 100 < principle) {
                continue;
            }

            return true;
        }

        return false;
    }

    public boolean hasCoupon() {
        return null != this;
    }
}
