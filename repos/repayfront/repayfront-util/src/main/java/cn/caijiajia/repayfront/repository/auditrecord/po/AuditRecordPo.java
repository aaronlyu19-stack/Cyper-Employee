package cn.caijiajia.repayfront.repository.auditrecord.po;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.*;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
public class AuditRecordPo {

    @NotBlank(message = "auditSubmitNo 不能为空")
    private String auditSubmitNo;

    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 全链路追踪ID，用于关联预审、审核、还款全流程（可选）
     */
    private String repayFlowId;

    @NotBlank(message = "uid 不能为空")
    private String uid;

    @NotNull(message = "applicantType 不能为空")
    private ApplicantType applicantType;

    private String applicantId;

    @NotNull(message = "auditBizType 不能为空")
    private AuditBizType auditBizType;

    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    @NotBlank(message = "repayElementNo 不能为空")
    private String repayElementNo;

    @NotNull(message = "policyCode 不能为空")
    private String policyCode;

    @NotBlank(message = "policyCaptureInfo 不能为空")
    private String policyCaptureInfo;

    @NotNull(message = "policyMatchAction 不能为空")
    private PolicyMatchActionCode policyMatchAction;

    @NotNull(message = "auditStatus 不能为空")
    private AuditStatus auditStatus;

    @NotNull(message = "auditStatusCode 不能为空")
    private AuditStatusCode auditStatusCode;

    @NotNull(message = "approverType 不能为空")
    private ApproverType approverType;

    private String approverId;

    private String approverRemark;


    @NotNull(message = "auditSubmitTime 不能为空")
    private Date auditSubmitTime;

    @NotNull(message = "auditFinishTime 不能为空")
    private Date auditFinishTime;
}
