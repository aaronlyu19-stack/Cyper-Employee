package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 出让订单支付页请求
 *
 * @author hh~~
 * @date 2026-03-20
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单支付页请求")
public class SoldOrderPayPageReq {

    @ApiModelProperty(value = "分期订单号", required = true)
    private String stageOrderNo;

    @ApiModelProperty("还款金额（分），用于判断银行卡是否超限")
    private Integer repayAmount;

    @ApiModelProperty("银行卡 ID，切换卡时传入，首次为空")
    private String cardId;
}
