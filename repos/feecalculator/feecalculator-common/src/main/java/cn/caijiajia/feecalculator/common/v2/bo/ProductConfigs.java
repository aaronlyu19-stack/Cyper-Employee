package cn.caijiajia.feecalculator.common.v2.bo;

import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zhangxin
 * @Date 2020/5/9 18:28
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductConfigs {
    /**
     * 冲账顺序
     */
    @ApiModelProperty("冲账顺序")
    private List<OrderedItem<ComponentsEnum>> incomeOrder;

}
