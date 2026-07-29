package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * 利率约束配置
 *
 * @author gyk
 * @date 2023-02-25
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendRateConstraintConfigBo {

    @ApiModelProperty("无优惠券时展示类型")
    private String noCouponRateType;

    @ApiModelProperty("有优惠券时展示利率类型")
    private String haveCouponRateType;

    @ApiModelProperty("删除线利率类型")
    private String deletedRateType;

    @ApiModelProperty("免息话术")
    private String noInterestMessage;

    @ApiModelProperty("用户定价上限")
    private String lendRateIrrUp;

    @ApiModelProperty("实际利率上限")
    private String realRateIrrUp;

    @ApiModelProperty("超出用户定价拦截话术")
    private String moreThanBlockMessage;
}
