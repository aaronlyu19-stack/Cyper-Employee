package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;

import java.util.List;

/**
 * @author yuyizhao
 */
@Data
public class RefundChargeUpResp {
    /*** 退款单号 ***/
    private String refundNo;
    /*** 退款类型 ***/
    private String refundType;
    /*** 退款原因 一级原因 ***/
    private String refundFirstReason;
    /*** 退款原因 一级原因 名字 ***/
    private String refundFirstReasonName;
    /*** 退款原因 二级原因 ***/
    private String refundSecondReason;
    /*** 退款原因 二级原因 名字***/
    private String refundSecondReasonName;
    /*** 原因详述 ***/
    private String refundReasonDetail;
    /*** 状态 ***/
    private String status;
    /*** 挂帐信息 ***/
    private List<RefundVoucherResp> voucherRespList;
    /*** 附件信息 ***/
    private List<RefundAttachmentResp> attachmentRespList;
    /*** 支付信息 ***/
    private List<RefundPaymentResp> paymentRespList;
    /*** 补偿退款订单 ***/
    private List<RefundOrderDetailResp.RefundOrderDetail> refundOrderDetails;

    /**
     * 支付成功汇总笔数
     */
    private Integer successPayNum;

    /**
     * 支付成功汇总金额
     */
    private Integer successPayAmount;

    /**
     * 支付失败汇总笔数
     */
    private Integer errorPayNum;

    /**
     * 支付失败汇总金额
     */
    private Integer errorPayAmount;
}
