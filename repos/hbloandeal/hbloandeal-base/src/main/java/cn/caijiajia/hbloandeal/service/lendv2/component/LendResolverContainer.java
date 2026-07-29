package cn.caijiajia.hbloandeal.service.lendv2.component;

import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Objects;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * LendResolverContainer - container
 *
 * @author: huang_jiangling
 * @date: 2019/11/6
 **/
public class LendResolverContainer<Req, Resp> {

    private LendResolverComposite<Req, Resp> lendResolver;

    public LendResolverContainer<Req, Resp> ofLendResolver(List<LendResolver<Req, Resp>> resolvers) {
        checkArgument(CollectionUtils.isNotEmpty(resolvers), "resolvers不能为空；");
        lendResolver = new LendResolverComposite<>(resolvers);
        return this;
    }

    public LendResolverContainer<Req, Resp> ofInterceptor(List<LendResolverInterceptor<Req, Resp>> lendResolverInterceptors) {
        checkNotNull(lendResolver, "LendResolverContainer字段尚未初始化，请先调用ofLendResolver方法，设置LendResolver；");
        checkArgument(CollectionUtils.isNotEmpty(lendResolverInterceptors), "lendResolverInterceptors不能为空；");
        if (Objects.nonNull(lendResolver)) {
            lendResolver.setInterceptors(lendResolverInterceptors);
        }
        return this;
    }

    public Resp resolveLendProcess(Req req) {
        checkNotNull(lendResolver, "LendResolverContainer字段尚未初始化，请先调用ofLendResolver方法，设置LendResolver；");
        return lendResolver.resolveLendProcess(req);
    }
}
