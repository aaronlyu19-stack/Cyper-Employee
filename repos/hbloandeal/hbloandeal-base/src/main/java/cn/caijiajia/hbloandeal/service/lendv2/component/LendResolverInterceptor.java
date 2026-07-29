package cn.caijiajia.hbloandeal.service.lendv2.component;

/**
 * LendResolverInterceptor - lendResolver->interceptor
 *
 * @author: huang_jiangling
 * @date: 2019/11/11
 **/
public interface LendResolverInterceptor<Req, Resp> {

    void preProcess(String resolverName, Req req);

    void postProcess(String resolverName, Req req, Resp resp);
}
