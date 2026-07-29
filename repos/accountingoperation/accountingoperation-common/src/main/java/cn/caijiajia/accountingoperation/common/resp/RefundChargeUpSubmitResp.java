package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * @author yuyizhao
 */
@Data
public class RefundChargeUpSubmitResp {
    private String refundNo;
    private String refundType;
    private String refundFirstReason;
    private String refundFirstReasonName;
    private String refundSecondReason;
    private String refundSecondReasonName;
    private String refundReasonDetail;
    private String status;
    private String fileInfo;
    private String submitBy;
    private Date submitTime;
    private String auditNo;
    private String auditBy;
    private String auditComment;
    private Date auditTime;
}
