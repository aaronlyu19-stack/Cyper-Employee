package cn.caijiajia.repayfront.audit.dto.mgr.input;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleDbPost;
import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyMain;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BpmAuditPolicyPostInput {

    /**
     * 主策略
     */
    @Valid
    @NotNull(message = "policyMain 不能为空")
    private AuditPolicyMain policyMain;

    /**
     * 审批规则
     */
    @Valid
    private List<AuditPolicyArticleDbPost> dbPostList;

    @NotBlank(message = "operator 不能为空")
    private String operator;
}
