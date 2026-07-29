package cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.loanaudit;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author limingliang
 */
@Service
public class LoanAuditExtendTeFlagElementResolver implements ILoanAuditExtendElementResolver<String> {

    @Override
    public String resolveFormExtendContext(Map<String, Object> extendContext) {
        return MapUtils.getString(extendContext, elementProvided().getKey());
    }

    @Override
    public IElementProvided elementProvided() {
        return LoanAuditExtendElementEnum.TE_FLAG;
    }
}
