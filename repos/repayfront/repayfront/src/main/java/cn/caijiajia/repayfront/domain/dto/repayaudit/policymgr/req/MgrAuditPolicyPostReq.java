package cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.req;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleMgrPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class MgrAuditPolicyPostReq {

    /**
     * 主策略
     */
    @Valid
    @NotNull(message = "policyMain「全局审批策略」不能为空")
    private AuditPolicyMain policyMain;

    /**
     * 策略列表
     */
    @Valid
    private List<AuditPolicyArticleMgrPost> policyList;

    /**
     * 操作人
     */
    @NotBlank(message = "operator「操作人」不能为空")
    private String operator;

    /**
     * uid
     */
    private String uid;

}
