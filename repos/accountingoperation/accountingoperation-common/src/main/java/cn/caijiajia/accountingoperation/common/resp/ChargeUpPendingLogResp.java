package cn.caijiajia.accountingoperation.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Date:2018/11/20
 * Time:下午3:16
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChargeUpPendingLogResp {
    /*
     * 银行流水号
     * */
    @ApiModelProperty("银行流水号")
    private String bankSerial;
    /*
     * 转账日期
     * */
    @ApiModelProperty("转账日期")
    private String transDate;
    /*
     * 转账时间
     * */
    @ApiModelProperty("转账时间")
    private String transTime;
    /*
     * 转账金额
     * */
    @ApiModelProperty("转账金额")
    private Integer transAmount;
    /*
     * 摘要
     * */
    @ApiModelProperty("摘要")
    private String abstr;
    /*
     * 付方名称
     * */
    @ApiModelProperty("付方名称")
    private String paymentName;
    /*
     * 付方账号
     * */
    @ApiModelProperty("付方账号")
    private String paymentAccount;
    /*
     * 错误原因
     * */
    @ApiModelProperty("错误原因")
    private String errorReason;
    /*
     * 状态
     * */
    @ApiModelProperty("状态")
    private String status;

    /*
     * 扣款订单号
     */
    @ApiModelProperty("扣款订单号")
    private String debitOrderNo;

    @ApiModelProperty("开户行")
    private String accountBank;
}
