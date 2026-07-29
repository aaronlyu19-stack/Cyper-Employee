package cn.caijiajia.accountingoperation.bo.adjust;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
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
public class CapitalRuleReqBo implements Serializable {

    private static final long serialVersionUID = 3955499458481622728L;

    @ApiModelProperty("调整的订单列表")
    private List<AdjustOrder> orderInfoList;

    /**
     * 调整的订单
     */
    @Data
    public static class AdjustOrder {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("调账方向")
        public DirectionEnum adjustDirection;

        @ApiModelProperty("bank")
        private String bank;

        @ApiModelProperty("assetId")
        private String assetId;

        @ApiModelProperty("调整的分期信息")
        private List<AdjustPlanInfo> adjustPlanInfoList;

        /**
         * 调整的分期信息
         */
        @Data
        public static class AdjustPlanInfo {

            @ApiModelProperty("分期号")
            private String stagePlanNo;

            @ApiModelProperty("当前期数")
            private String termNo;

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
            @ApiModelProperty("调整金额")
            private Integer amount;
        }
    }

}
