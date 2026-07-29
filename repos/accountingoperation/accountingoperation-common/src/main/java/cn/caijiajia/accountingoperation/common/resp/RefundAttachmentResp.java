package cn.caijiajia.accountingoperation.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * @author yuyizhao
 */
@Data
public class RefundAttachmentResp {
    /*** 附件编号 ***/
    private String attachmentNo;
    /*** 退款单号 ***/
    private String refundNo;
    /*** 附件名称 ***/
    private String attachmentName;
    /*** 附件地址 ***/
    private String attachmentUrl;
    /*** 上传人 ***/
    private String uploadBy;
    /*** 上传时间***/
    private Date uploadTime;
}
