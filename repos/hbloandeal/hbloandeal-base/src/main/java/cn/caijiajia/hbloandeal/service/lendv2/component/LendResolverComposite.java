package cn.caijiajia.hbloandeal.service.lendv2.component;

import org.apache.commons.collections.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * LendResolverComposite - composite
 *
 * @author: huang_jiangling
 * @date: 2019/11/6
 **/
public class LendResolverComposite<Req, Resp> implements LendResolver<Req, Resp> {
    private List<LendResolver<Req, Resp>> lendResolverList;
    private List<LendResolverInterceptor<Req, Resp>> interceptors;

    public LendResolverComposite(List<LendResolver<Req, Resp>> lendResolverList) {
        this.lendResolverList = lendResolverList;
    }

    public void setInterceptors(List<LendResolverInterceptor<Req, Resp>> interceptors) {
        this.interceptors = interceptors;
    }

    @Override
    public Resp resolveLendProcess(Req req) {
        if (CollectionUtils.isNotEmpty(lendResolverList)) {
            for (LendResolver<Req, Resp> each : lendResolverList) {

                // 调用拦截器 preProcess 方法；
                String name = each.getClass().getSimpleName();
                invokePreProcess(name, req);

                // 处理具体逻辑；
                Resp resp = each.resolveLendProcess(req);

                // 调用拦截器 postProcess 方法；
                invokePostProcess(name, req, resp);

                // 当有结果时返回结果；
                if (resp != null) {
                    return resp;
                }
            }
        }
        return null;
    }

    /**
     * 调用拦截器 preProcess 方法；
     */
    private void invokePreProcess(String name, Req req) {
        if (Objects.nonNull(interceptors)) {
            for (LendResolverInterceptor<Req, Resp> each : interceptors) {
                each.preProcess(name, req);
            }
        }
    }

    /**
     * 调用拦截器 postProcess 方法；
     */
    private void invokePostProcess(String name, Req req, Resp resp) {
        if (CollectionUtils.isNotEmpty(interceptors)) {
            int size = interceptors.size() - 1;
            while (size >= 0) {
                interceptors.get(size).postProcess(name, req, resp);
                size--;
            }
        }
    }
}
