package cn.caijiajia.hbloandeal.bo;

import lombok.*;

import java.util.List;

/**
 * @ClassName CouponCondition
 * @Description 优惠券使用条件
 * @Author wangzhenbin
 * @Date 2019/3/19 7:48 PM
 * @Version 1.0
 **/
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CouponCondition {

    private List<String> applyToBizTypes;

    private Integer minLoan;

    private Integer minStages;

    private Integer maxLoan;

    private Integer maxStages;
}
