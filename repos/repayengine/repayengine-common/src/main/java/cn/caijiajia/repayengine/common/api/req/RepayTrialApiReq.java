package cn.caijiajia.repayengine.common.api.req;

import cn.caijiajia.repayengine.common.api.enums.RepayTrialType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * 还款试算请求
 * @description: 还款试算请求
 * @author: wuqingwu
 * @create: 2024/09/09 10:31
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款试算请求")
public class RepayTrialApiReq {

    /**
     * 请求流水号
     *
     */
    @ApiModelProperty("请求流水号")
    @NotBlank(message = "请求流水号不能为空")
    private String bizSerial;
    /**
     * 用户标识
     *
     */
    @ApiModelProperty("用户标识")
    @NotBlank(message = "用户标识不能为空")
    private String uid;
    /**
     * 订单信息
     *
     */
    @ApiModelProperty("订单信息")
    @NotNull(message = "订单信息不能为空")
    private List<TrialOrder> trialOrderList;
    /**
     * 是否按照金额试算，Y、N
     */
    @ApiModelProperty("是否按照金额试算，Y、N")
    @NotBlank(message = "是否按照金额试算标识不能为空")
    private String inputAmount;

    /**
     * 还款金额
     */
    @ApiModelProperty("还款金额")
    private Integer repayAmount;

    /**
     * 还款时间,不传默认当前时间
     */
    @ApiModelProperty("还款时间,不传默认当前时间")
    private Date repayDate;







    /**
     * 分期明细
     */
    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "还款试算订单入参")
    public static class TrialOrder {
        /**
         * 订单号
         *
         */
        @ApiModelProperty("订单号")
        @NotBlank(message = "订单号不能为空")
        private String orderNo;
        /**
         * 分期号
         *
         */
        @ApiModelProperty("分期号")
        @NotNull(message = "分期号不能为空")
        private List<String> planNoList;

    }
}
