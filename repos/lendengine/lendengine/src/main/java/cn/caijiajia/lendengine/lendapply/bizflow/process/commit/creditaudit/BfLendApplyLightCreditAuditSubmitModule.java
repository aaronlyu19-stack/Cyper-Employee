package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.CreditAuditBo;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.base.BfLendApplyCreditAuditSubmitCommonModule;
import lombok.extern.slf4j.Slf4j;

/**
 * 轻资产授信通用提交
 * 包含：轻资产预借款和正常轻资产
 *
 * @author: 郭永康
 * @date 2024-06-21 17:28
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_CREDIT_AUDIT_COMMON_SUBMIT)
public class BfLendApplyLightCreditAuditSubmitModule extends BfLendApplyCreditAuditSubmitCommonModule {

    @Override
    public CreditAuditBo getCreditAuditBo() {
        return CreditAuditBo.builder().scene("LOAN_LIGHT").build();
    }

    @Override
    public void loanMapHandle(String uid, String bizSerial) {
    }


}
