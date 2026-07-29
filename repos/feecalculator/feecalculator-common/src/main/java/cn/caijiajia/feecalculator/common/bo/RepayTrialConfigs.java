package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @author yinjiaqi
 * @Date 2019/8/31 18:28
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RepayTrialConfigs {

    /**
     * 冲账顺序
     */
    @ApiModelProperty("冲账顺序")
    private List<OrderedItem<ComponentsEnum>> incomeOrder;

    /**
     * 允许使用的优惠券类型
     */
    @ApiModelProperty("允许使用的还款优惠券类型")
    private List<String> allowedCouponType;

    /**
     * 允许使用优惠券的余额成分 null or empty 所有都允许(默认)
     */
    @ApiModelProperty("还款优惠券可抵扣的余额成分 null or empty 所有都允许(默认)")
    private List<ComponentsEnum> allowCouponComponents;

}
