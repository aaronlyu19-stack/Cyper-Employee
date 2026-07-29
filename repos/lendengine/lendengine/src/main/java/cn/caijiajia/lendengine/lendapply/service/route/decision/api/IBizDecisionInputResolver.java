package cn.caijiajia.lendengine.lendapply.service.route.decision.api;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;

/**
 * @author limingliang
 */
public interface IBizDecisionInputResolver<T, R> extends IElementProvider {

    /**
     * 解析输入参数
     *
     * @param req   请求参数
     * @return   结果
     */
    R resolve(T req);

}
