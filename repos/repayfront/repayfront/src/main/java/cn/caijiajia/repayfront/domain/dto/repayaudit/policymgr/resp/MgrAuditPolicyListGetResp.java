package cn.caijiajia.repayfront.domain.dto.repayaudit.policymgr.resp;

import cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.AuditPolicyArticleVo;
import lombok.Data;

import javax.validation.Valid;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/25
 */
@Data
public class MgrAuditPolicyListGetResp {

    /**
     * 策略列表
     */
    @Valid
    List<AuditPolicyArticleVo> policyList;
}
