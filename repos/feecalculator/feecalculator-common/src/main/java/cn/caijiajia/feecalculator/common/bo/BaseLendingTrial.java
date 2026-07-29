package cn.caijiajia.feecalculator.common.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class BaseLendingTrial {
    /**
     * 本金
     */
    private Integer principal;
    /**
     * 总期数
     */
    private Integer totalStage;

    @ApiModelProperty("允许优惠的成分 null or empty 所有都允许(默认)")
    private List<ComponentsEnum> allowCouponComponents;

    /**
     * 目前只有新上海银行有多挡费率
     */
    @ApiModelProperty("多挡费率")
    private List<BigDecimal> multiAnnualFeeRate;

    /**
     * 低于切点是否可放款 如恒丰银行低于24%时可放款，此时计息方式为等额本息
     */
    @ApiModelProperty("低于切点是否可放款")
    private Boolean lessPointAllowLend;

    @ApiModelProperty("允许调账的余额成分 null or empty 所有都允许(默认)")
    private List<ComponentsEnum> allowAdjustComponents;
}
