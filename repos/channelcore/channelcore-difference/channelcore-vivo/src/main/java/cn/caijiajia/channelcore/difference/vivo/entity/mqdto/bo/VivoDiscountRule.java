package cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 折扣规则
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoDiscountRule implements Serializable {
    private static final long serialVersionUID = 9008154179239696429L;
    /**
     * 折扣类型
     * 折扣类型，1：利息折扣，2：利息直减，3：利率折扣
     **/
    private Integer discountType;
    /**
     * 利息折扣
     * 利息折扣填写：折扣%，7折则传70
     **/
    private Integer interestDiscount;
    /**
     * 最高减免
     * 利息折扣填写：最高减免，单位：分
     **/
    private Integer maxInterestDeductionAmount;
    /**
     * 利息直减
     * 利息直减填写：直减金额，单位：分
     **/
    private Integer interestDeductionAmount;
    /**
     * 日利率折扣-分子
     **/
    private Integer percentNumerator;
    /**
     * 日利率折扣-分母
     **/
    private Integer percentDenominator;
}