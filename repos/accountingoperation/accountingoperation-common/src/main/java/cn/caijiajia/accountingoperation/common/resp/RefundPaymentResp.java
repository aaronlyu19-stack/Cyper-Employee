package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * @author yuyizhao
 */
@Data
public class RefundPaymentResp {
    /*** 支付ID ***/
    private Long id;
    /*** 支付单号 ***/
    private String refundPaymentNo;
    /*** 退款单号 ***/
    private String refundNo;
    /*** 银行 ***/
    private String bank;
    /*** 收款方姓名 ***/
    private String payeeName;
    /*** 收款方账号 ***/
    private String payeeAccount;
    /*** 付方姓名 ***/
    private String payerName;
    /*** 付方账号 ***/
    private String payerAccount;
    /*** 退款金额 ***/
    private Integer amount;
    /*** 备注 ***/
    private String comment;
    /*** 状态 ***/
    private String status;
    /*** 消息 ***/
    private String message;
    /*** 支付时间 ***/
    private Date paymentTime;
    /*** 支付渠道 ***/
    private String paymentChannel;
    /*** 渠道流水 ***/
    private String channelNo;
}
