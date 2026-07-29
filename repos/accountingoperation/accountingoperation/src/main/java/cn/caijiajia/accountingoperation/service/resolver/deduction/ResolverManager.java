package cn.caijiajia.accountingoperation.service.resolver.deduction;

import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * 所有与人工扣款相关的 resolver 的管理器。
 *
 * @author Gintoki-97
 * @version 2019-03-18
 */
@Slf4j
public final class ResolverManager {

    private static final Map<String, IManualDeductionResolver> resolvers = Maps.newHashMapWithExpectedSize(4);

    private ResolverManager() {}

    /**
     * <p>注册一个 resolver，此 resolver 用于处理指定
     * resolverType 的人工扣款相关请求。</p>
     *
     * <p>如果参数（resolverType、resolver）为空，则
     * 会抛出无效参数异常。</p>
     *
     * @param resolverType 当前 resolver 处理的业务类型
     * @param resolver 需要添加的 resolver
     */
    public static void regisiterResolver(String resolverType, IManualDeductionResolver resolver) {

        if (StringUtils.isBlank(resolverType) || resolver == null) {
            throw new IllegalArgumentException("The resolver is invalid");
        }

        resolvers.put(resolverType, resolver);
    }

    public static IManualDeductionResolver getResolver(String resolverType) {

        if (StringUtils.isBlank(resolverType)) {
            return null;
        }

        return resolvers.get(resolverType.trim());
    }
}