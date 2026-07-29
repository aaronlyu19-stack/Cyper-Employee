package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.UserAuditStatusPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 用户审核状态
 * 适用流程：闪付、电商
 *
 * @author liMingLiang
 */
@Service
public class UserAuditStatusDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<UserAuditStatusPredicateInput> {

    @Override
    public UserAuditStatusPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        UserAuditStatusPredicateInput input = new UserAuditStatusPredicateInput();
        assembleCommonForInput(context, input);
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        input.setAuditStatusResp(lendBizCacheProxyService.userAuditStatus(commonInput.getBizSerial(), commonInput.getUid(), null).orElse(null));
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(UserAuditStatusPredicateInput input) {
        AuditStatusResp auditStatusResp = input.getAuditStatusResp();
        if (auditStatusResp == null || AuditStatus.ACCEPTED != auditStatusResp.getAuditStatus()) {
            Integer seqNo = calcSeqNoByLendStepEnum(input.getLendStepEnum());
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.AUDIT_CANT_LEND, seqNo);
        }
        return buildPredicateOutputForPass();
    }

    private Integer calcSeqNoByLendStepEnum(LendStepEnum lendStepEnum) {
        Integer seqNo = null;
        if (LendStepEnum.loan_step_one.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_ONE_AUDITING_NOT_PASS;
        } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_THREE_USER_AUDIT_NOT_PASS;
        } else if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seqNo = BlockedSenceConstants.LOAN_STEP_END_USER_AUDIT_NOT_PASS;
        }
        return seqNo;
    }
}
