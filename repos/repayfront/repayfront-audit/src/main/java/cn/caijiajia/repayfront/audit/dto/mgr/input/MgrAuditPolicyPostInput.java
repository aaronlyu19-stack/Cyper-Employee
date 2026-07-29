package cn.caijiajia.repayfront.audit.dto.mgr.input;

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
public class MgrAuditPolicyPostInput {

    /**
     * 主策略
     */
    @Valid
    @NotNull(message = "policyMain 不能为空")
    AuditPolicyMain policyMain;

    /**
     * 策略列表
     */
    @Valid
    @NotNull(message = "policyList 不能为空")
    List<AuditPolicyArticleMgrPost> policyList;

    /**
     * 操作人
     */
    @NotBlank(message = "operator「操作人」不能为空")
    private String operator;

    /**
     * uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

}
