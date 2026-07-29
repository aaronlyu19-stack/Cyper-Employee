package cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.loanaudit;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * @author limingliang
 */
public interface ILoanAuditExtendElementResolver<T> extends IElementProvider {

    default Object resolveFormExtendInput(Map<String, Object> extendInput) {
        return MapUtils.getObject(extendInput, elementProvided().getKey());
    }

    default void assembleExtendContext(Map<String, Object> extendInput, Map<String, Object> extendContext) {
        Object obj = resolveFormExtendInput(extendInput);
        extendContext.put(elementProvided().getKey(), obj);
    }

    T resolveFormExtendContext(Map<String, Object> extendContext);
}
