package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 挂销账明细
 *
 * @author: wuqingwu
 * @create: 2025/09/19 17:58
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AresQueryChargeDetailDto {

    /**
     * 转账日期
     */
    @ApiModelProperty(value = "转账日期")
    private String transDate;
    /**
     * 转账时间
     */
    @ApiModelProperty(value = " 转账时间")
    private String transTime;
    /**
     * 转账金额
     */
    @ApiModelProperty(value = " 转账金额")
    private Integer transAmount;
    /**
     * 摘要
     */
    @ApiModelProperty(value = " 摘要")
    private String abstr;
    /**
     * 银行流水号
     */
    @ApiModelProperty(value = " 银行流水号")
    private String bankSerial;
    /**
     * 付方名称
     */
    @ApiModelProperty(value = " 付方名称")
    private String paymentName;
    /**
     * 付方账号
     */
    @ApiModelProperty(value = " 付方账号")
    private String paymentAccount;

    /**
     * 还款渠道
     */
    @ApiModelProperty(value = " 还款渠道")
    private String channel;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private String status;

    /**
     *
     */
    @ApiModelProperty(value = "挂账日期")
    private String chargeUpDate;
    /**
     * 入账金额
     */
    @ApiModelProperty(value = "入账金额")
    private Integer enterAmount;
    /**
     * 退款金额
     */
    @ApiModelProperty(value = "退款金额")
    private Integer refundAmount;
    /**
     * 溢缴款
     */
    @ApiModelProperty(value = "溢缴款")
    private Integer overFlowAmount;

    /**
     * 销账日期
     */
    @ApiModelProperty(value = "销账日期")
    private String  chargeOffDate;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 用户的uid
     */
    @ApiModelProperty(value = "用户的uid")
    private String uid;

    /**
     * 流水备注
     */
    @ApiModelProperty(value = "流水备注")
    private String matchRemark;
}
