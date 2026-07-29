package cn.caijiajia.accountingoperation.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author yuyizhao
 */
@Data
public class RefundVoucherReq {
    /*** 编号 ***/
    @NotNull
    private Integer seq;
    /*** 银行流水 ***/
    @NotBlank
    private String bankSerial;
    /*** 溢缴款金额 ***/
    @NotNull
    private Integer overFlowAmount;
    /*** 退款金额 ***/
    private Integer refundAmount;
    /*** 入账金额 ***/
    private Integer enterAmount;
    /**入账渠道**/
    private String channel;
}
