package cn.caijiajia.repayfront.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/20 14:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款结清检查请求")
public class SettleShowCheckReq {

    @NotBlank(message = "用户标识不能为空")
    @ApiModelProperty("用户标识")
    private String uid;

    @NotBlank(message = "订单号不能为空")
    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("提前结清违约金")
    private Integer earlySettleFee;

    @ApiModelProperty("整笔订单优惠金额")
    private Integer orderRebateAmt;

    @ApiModelProperty("实际失效优惠金额")
    private Integer actualRebateAmt;


    @ApiModelProperty("流水号，用于埋点日志")
    private String bizSerial;

    @ApiModelProperty("场景码，用于埋点日志")
    private String sceneCode;

}
