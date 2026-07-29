package cn.caijiajia.accountingoperation.common.bo;

import lombok.*;

import java.util.Date;

/**
 * date 2019/11/20
 * time 下午2:49
 *
 * @author lilongsheng
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OverFlowPaymentBo {

    private Integer id;

    private String bankSerial;

    private String uid;

    private Date transDate;

    private Integer transAmount;

    private String abstr;

    private String paymentName;

    private String paymentAccount;

    private String channel;

    private String status;

    private Date chargeUpDate;

    private String chargeUpId;

    private Integer enterAmount;

    private Integer refundAmount;

    private String workNo;

    private Integer overFlowAmount;

    private Date chargeOffDate;

    private String chargeOffId;

    private String extend;

    private Date createdAt;

    private Date updatedAt;

    private String debitOrderNo;

    private String accountBank;

    private Boolean reincomeFlag;

    private Date reincomeDate;

    private Integer reincomeAmount;

    private String remark;

    private String repayUid;

    private String matchRemark;

    private Integer frozenAmount;

    private String repayOrderNo;

    private String flowStatus;

    private Date controlEffectDate;

    private Boolean selfPay;

}
