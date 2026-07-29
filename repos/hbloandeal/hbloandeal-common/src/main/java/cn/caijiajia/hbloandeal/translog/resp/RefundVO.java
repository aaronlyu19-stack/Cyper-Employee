package cn.caijiajia.hbloandeal.translog.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * Created by qmac on 17/4/25.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundVO {

    /**
     * 银行
     */
    private String bankName;

    /**
     * 尾号
     */
    private String tailNo;

    /**
     * 期数
     */
    private String stage;

    /**
     * 总期数
     */
    private String totalStage;

    /**
     * 还呗白条 等
     */
    private String productType;

    /**
     * 还款时间
     */
    private String refundDate;

    /**
     * 还款金额
     */
    private String amount;

    /**
     * 状态
     */
    private StatusInfo status;

    private String businessType;

    private String cusOrderNo;

    private String logDesc;

    private String lendDate;

    private String detailUrl;

    private String orderNo;

    private Boolean zaimiNewFlag;


    @ApiModelProperty("api订单渠道名称")
    private String apiChannelName;

    @ApiModelProperty("api渠道图标")
    private String apiIcon;

    @ApiModelProperty("api渠道对客描述")
    private String apiDesc;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusInfo {

        /**
         * 按钮文本
         */
        private String detail;

        private String color;

        private Object value;
    }
}
