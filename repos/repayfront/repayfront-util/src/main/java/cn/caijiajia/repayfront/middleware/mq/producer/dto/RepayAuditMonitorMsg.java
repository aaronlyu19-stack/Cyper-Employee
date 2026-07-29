package cn.caijiajia.repayfront.middleware.mq.producer.dto;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayfront.repository.auditpolicy.constants.PolicyMatchActionCode;
import cn.caijiajia.repayfront.repository.auditrecord.constants.ApproverType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditBizType;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatus;
import cn.caijiajia.repayfront.repository.auditrecord.constants.AuditStatusCode;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * bizSerial，repayCategory，repayElementNo，auditStatus唯一键
 * AuditStatus==AUDITING && policyMatchAction==MANUAL_AUDIT 为进入人工审核数
 *
 * @author liMingLiang
 * @date 2020/3/12
 */
@Data
public class RepayAuditMonitorMsg {

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 业务流水号
     */
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    /**
     * 还款类型
     */
    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    /**
     * 需要审批的还款成分单号
     */
    @NotBlank(message = "repayElementNo 不能为空")
    private String repayElementNo;

    /**
     * 需进行审核的业务类型
     */
    @NotNull(message = "auditBizType 不能为空")
    private AuditBizType auditBizType;

    /**
     * 审批状态
     */
    @NotNull(message = "auditStatus 不能为空")
    private AuditStatus auditStatus;

    /**
     * 批准人类型
     */
    @NotNull(message = "approverType 不能为空")
    private ApproverType approverType;

    /**
     * 特殊审批状态编码
     */
    @NotNull(message = "specialStatusCode 不能为空")
    private AuditStatusCode specialStatusCode;

    /**
     * 即将进行的审批操作
     */
    @NotNull(message = "policyMatchAction 不能为空")
    private PolicyMatchActionCode policyMatchAction;
}
