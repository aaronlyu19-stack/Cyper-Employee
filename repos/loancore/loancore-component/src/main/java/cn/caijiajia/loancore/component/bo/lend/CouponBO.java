package cn.caijiajia.loancore.component.bo.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * <pre>
 * 优惠券
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Getter
@Setter
@ToString
public class CouponBO {

    /**
     * 优惠券ID
     */
    private String couponId;

    /**
     * 优惠券类型
     * INTEREST_DISCOUNT|借款券-利息折扣
     * INTEREST_FREE|借款券-免息
     * ASSIGN_INTEREST_RATE|指定利率券
     * DCP_REDUCE|DCP交易立减
     */
    private String couponTypeEnum;

    /**
     * 优惠值
     */
    private Integer value;

    /**
     * 优惠券扩展信息
     */
    private String useConditions;

}
