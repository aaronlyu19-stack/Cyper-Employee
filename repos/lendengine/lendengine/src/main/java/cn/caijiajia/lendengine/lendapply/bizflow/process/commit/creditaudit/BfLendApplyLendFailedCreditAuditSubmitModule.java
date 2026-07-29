package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.CreditAuditBo;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.base.BfLendApplyCreditAuditSubmitCommonModule;
import lombok.extern.slf4j.Slf4j;

/**
 * @author handian
 * @Date 2022/4/11 11:35
 * @Description:
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_FAILED_CREDIT_AUDIT_SUBMIT)
public class BfLendApplyLendFailedCreditAuditSubmitModule extends BfLendApplyCreditAuditSubmitCommonModule {

    @Override
    public CreditAuditBo getCreditAuditBo() {
        return CreditAuditBo.builder().scene("LOAN_LIGHT_HEAVY_LENDFIALED").build();
    }

    @Override
    public void loanMapHandle(String uid, String bizSerial) {

    }
}
