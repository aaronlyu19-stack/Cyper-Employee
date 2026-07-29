package cn.caijiajia.repayfront.audit.dto.mgr.output;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MgrAuditPolicyListGetOutput {

    /**
     * 策略列表
     */
    @Valid
    List<AuditPolicyArticleVo> policyList;
}
