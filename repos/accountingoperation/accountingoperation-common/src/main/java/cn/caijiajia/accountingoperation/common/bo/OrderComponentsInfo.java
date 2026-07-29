package cn.caijiajia.accountingoperation.common.bo;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import java.util.List;

/**
 * @Author: Xia Yu
 * @Description: 订单调整明细
 * @Date:Create: in 2024/1/16 14:31
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class OrderComponentsInfo {
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 订单应还金额
     */
    private Integer scheduledAmount;

    /**
     * 订单调整前剩余未还金额
     */
    private Integer leftAmount;

    /**
     * 订单调整金额
     */
    private Integer adjustAmount = 0;

    /**
     * 订单调整后剩余应还金额
     */
    private Integer afterScheduledAmount;

    /**
     * 订单调整后剩余未还金额
     */
    private Integer afterLeftAmount;

    /**
     * 订单调整明细
     */
    private List<AdjustComponentInfo> adjustComponentInfos;

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AdjustComponentInfo {

        @ApiModelProperty(value = "调整成分")
        private ComponentsEnum components;

        @ApiModelProperty(value = "应还金额")
        private Integer scheduledAmount;

        @ApiModelProperty(value = "调整前剩余未还金额")
        private Integer leftAmount;

        @ApiModelProperty(value = "调整金额")
        private Integer adjustAmount = 0;

        @ApiModelProperty("调整后剩余未还金额")
        private Integer afterLeftAmount;

        @ApiModelProperty("调整后剩余应还金额")
        private Integer afterScheduledAmount;

        public void computeAdjustAmt() {
            afterLeftAmount = getLeftAmount() - getAdjustAmount();
        }

        public AdjustComponentInfo(ComponentsEnum components,Integer scheduledAmount,Integer leftAmount, Integer adjustAmount) {
            this.components = components;
            this.scheduledAmount = scheduledAmount;
            this.leftAmount = leftAmount;
            this.adjustAmount = adjustAmount;
            this.afterLeftAmount = leftAmount - adjustAmount;
            this.afterScheduledAmount = scheduledAmount - adjustAmount;
        }

    }

}
