package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * @author yuyizhao
 */
@Data
public class RefundVoucherResp {
    /*** ***/
    private String voucherNo;
    /*** 退款单号 ***/
    private String refundNo;
    /*** 流水号 ***/
    private String bankSerial;
    /*** 用户ID ***/
    private String uid;
    /*** 转账日期 ***/
    private Date transDate;
    /*** 转账金额 ***/
    private Integer transAmount;
    /*** 摘要 ***/
    private String abstr;
    /*** 付方名称 ***/
    private String paymentName;
    /*** 付方账号 ***/
    private String paymentAccount;
    /*** 还款渠道 ***/
    private String channel;
    /*** 状态 ***/
    private String status;
    /*** 挂账日期 ***/
    private Date chargeUpDate;
    /*** 挂账ID ***/
    private String chargeUpId;
    /*** 入账金额 ***/
    private Integer enterAmount;
    /*** 退款金额 ***/
    private Integer refundAmount;
    /*** 工单号 ***/
    private String workNo;
    /*** 溢缴款 ***/
    private Integer overFlowAmount;
    /*** 核销日期 ***/
    private Date chargeOffDate;
    /*** 核销单号 ***/
    private String chargeOffId;
}
