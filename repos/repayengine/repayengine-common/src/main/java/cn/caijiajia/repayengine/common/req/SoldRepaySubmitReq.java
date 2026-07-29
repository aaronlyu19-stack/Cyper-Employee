package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * 出让订单还款提交请求
 * @author Claude Code
 * @date 2026-03-13
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单还款提交请求")
public class SoldRepaySubmitReq {

    @NotBlank(message = "用户ID不能为空")
    @ApiModelProperty(value = "用户ID", required = true)
    private String uid;

    @NotBlank(message = "订单号不能为空")
    @ApiModelProperty(value = "订单号(只支持单订单还款)", required = true)
    private String orderNo;

    @NotBlank(message = "业务流水号不能为空")
    @Size(min = 20, max = 64, message = "业务流水号长度错误")
    @ApiModelProperty(value = "业务流水号", required = true)
    private String bizSerial;

    @NotBlank(message = "受让方机构Code不能为空")
    @ApiModelProperty(value = "受让方机构Code", required = true)
    private String bizCode;

    @ApiModelProperty(value = "受让方机构名称")
    private String bizCodeName;

    @NotNull(message = "还款金额不能为空")
    @Min(value = 1, message = "还款金额必须大于0")
    @Max(value = 100000000, message = "还款金额不能超过100万元")
    @ApiModelProperty(value = "还款金额(分)", required = true)
    private Integer repayAmount;

    @ApiModelProperty(value = "出让后剩余待还总金额(分),如传则校验:repayAmount + 出让后累计还款成功金额 ≤ remainTotalAmount")
    private Integer remainTotalAmount;

    @NotBlank(message = "还款银行卡ID不能为空")
    @ApiModelProperty(value = "还款银行卡ID", required = true)
    private String bankCardId;

    @ApiModelProperty(value = "还款银行卡号", required = false)
    private String bankCardNo;

    @NotBlank(message = "请求来源不能为空")
    @ApiModelProperty(value = "请求来源", required = true)
    private String requestSource;

    @NotBlank(message = "还款方式不能为空")
    @ApiModelProperty(value = "还款方式", required = true)
    private String repayWay;
}