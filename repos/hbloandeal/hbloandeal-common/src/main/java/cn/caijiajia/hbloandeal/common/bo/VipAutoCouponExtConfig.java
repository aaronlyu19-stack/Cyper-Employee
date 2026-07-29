package cn.caijiajia.hbloandeal.common.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * VIP自动用券扩展配置
 *
 * @author: 黄昊
 * @date: 2026/3/31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VipAutoCouponExtConfig {

    /** 用券策略：选减免金额最大的券 */
    public static final String STRATEGY_MAX = "max";
    /** 用券策略：选减免金额最小的券 */
    public static final String STRATEGY_MIN = "min";
    /** 默认用券策略 */
    public static final String DEFAULT_STRATEGY = STRATEGY_MIN;

    @ApiModelProperty("用券策略：max=实际减免金额最大，min=实际减免金额最小")
    private String strategy;
}
