package cn.caijiajia.repayfront.repository.auditrecord.dto;

import cn.caijiajia.repayfront.repository.auditrecord.constants.ApproverType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatusCode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/3/2
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuditRecordUpdateForAuditReq {

    @NotBlank(message = "auditSubmitNo 不能为空")
    private String auditSubmitNo;

    @NotNull(message = "auditStatus 不能为空")
    private AuditStatus auditStatus;

    @NotNull(message = "auditStatusCode 不能为空")
    private AuditStatusCode auditStatusCode;

    @NotNull(message = "approverType 不能为空")
    private ApproverType approverType;

    private String approverId;

    private String approverRemark;
}
