package cn.caijiajia.lendengine.lendapply.service.predicate.dto.input;

import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class UserAuditStatusPredicateInput extends SimpleLendApplyPredicateInput {

    private AuditStatusResp auditStatusResp;
}
