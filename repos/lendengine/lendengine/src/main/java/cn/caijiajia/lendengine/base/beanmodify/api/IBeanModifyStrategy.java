package cn.caijiajia.lendengine.base.beanmodify.api;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;

/**
 * @author limingliang
 */
public interface IBeanModifyStrategy extends IElementProvider {

    Object postProcessAfterInitialization(Object bean, String beanName);
}
