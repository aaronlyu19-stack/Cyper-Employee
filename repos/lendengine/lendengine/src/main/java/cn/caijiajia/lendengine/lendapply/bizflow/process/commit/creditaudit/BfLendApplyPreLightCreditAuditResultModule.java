package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.CreditAuditBo;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.base.BfLendApplyCreditAuditResultCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant.IParamValueWithApplyCreditContext;

/**
 * @author handian
 * @Date 2022/4/11 11:38
 * @Description:
 */
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_CREDIT_AUDIT_RESULT)
public class BfLendApplyPreLightCreditAuditResultModule extends BfLendApplyCreditAuditResultCommonModule implements IParamValueWithApplyCreditContext {

    @Override
    public CreditAuditBo getCreditAuditBo() {
        return CreditAuditBo.builder().bizFlowFactEnum(BizFlowFactEnum.PRE_LIGHT_CREDIT_AUDIT_RESULT).build();
    }

    @Override
    public void loanMapHandle(String uid, String bizSerial) {
        loanMapService.lightPreLoanApplyQuit(uid, bizSerial);
    }
}
