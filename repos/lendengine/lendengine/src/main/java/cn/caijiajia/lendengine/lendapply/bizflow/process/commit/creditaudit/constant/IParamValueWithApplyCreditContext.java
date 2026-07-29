package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.creditaudit.constant;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.CreditAuditBo;

/**
 * @author handian
 * @Date 2022/4/11 11:47
 * @Description:
 */
public interface IParamValueWithApplyCreditContext {
    CreditAuditBo getCreditAuditBo();

    void loanMapHandle(String uid, String bizSerial);
}
