package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.feecalculator.common.bo.DiscountCoupon;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CouponDeductVo extends DiscountCoupon {

    private String uid;

    private String orderId;
    /**
     * 优惠券使用条件
     */
    private String useConditions;
    /**
     * 本次入账金额
     */
    private Integer useValue;
    /**
     * 累计入账金额
     */
    private Integer usedValue;
}
