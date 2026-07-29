package cn.caijiajia.accountingoperation.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RefundPaymentBo {

    private String refundPaymentNo;

    private String refundNo;

    private String bank;

    private String payeeName;

    private String payeeAccount;

    private String payerName;

    private String payerAccount;

    private Integer amount;

    private String comment;

    private String status;

    private String message;

    private Date paymentTime;

    private String paymentChannel;

    private String channelNo;

    private Date createdAt;

    private Date updatedAt;

    private String paymentOrderNo;

    private String paymentCoreOrderNo;

    private String orderNo;

    private String payeeAccountType;

    private String bankSerial;

    private Date tradeAt;

    private String code;

}