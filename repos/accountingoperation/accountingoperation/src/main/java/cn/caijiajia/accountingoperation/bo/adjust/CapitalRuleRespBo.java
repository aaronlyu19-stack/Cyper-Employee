package cn.caijiajia.accountingoperation.bo.adjust;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @description: 每个参数都必传
 * @author: xiajiyun
 * @createDate: 2023-01-10 5:14 下午
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CapitalRuleRespBo implements Serializable {

    private static final long serialVersionUID = 1084134208449508432L;

    @ApiModelProperty("调整的订单列表")
    private List<AdjustOrder> orderList;

    /**
     * 调整的订单
     */
    @Data
    public static class AdjustOrder {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("调整的分期信息")
        private List<AdjustPlan> adjustPlanList;

        /**
         * 调整的分期信息
         */
        @Data
        public static class AdjustPlan {

            @ApiModelProperty("分期号")
            private String stagePlanNo;

            @ApiModelProperty("逾期状态")
            private String exceedStatus;

            @ApiModelProperty("调整成分列表")
            private List<AdjustComponent> adjustComponentList;
        }

        /**
         * 调整的成分明细
         */
        @Data
        public static class AdjustComponent {

            @ApiModelProperty("成分")
            private ComponentsEnum components;

            @ApiModelProperty("调账成分是否被资金规则拦截，true：不能调账")
            private Boolean capitalRuleNotAdjust;

            @ApiModelProperty("被资金规则拦截时的描述")
            private String msg;
        }
    }

}
