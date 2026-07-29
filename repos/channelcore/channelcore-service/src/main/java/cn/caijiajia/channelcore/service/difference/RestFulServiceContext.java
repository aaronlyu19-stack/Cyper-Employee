package cn.caijiajia.channelcore.service.difference;

import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 渠道差异服务基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/25
 */
@Component
public class RestFulServiceContext implements InitializingBean {

    private final Map<String, BaseRestFulService> restFulServiceMap = Maps.newHashMap();

    @Autowired(required = false)
    private List<BaseRestFulService> baseRestFulServices;

    /**
     * 根据渠道和服务名获取对应实现类
     *
     * @return
     */
    public BaseRestFulService fetchRestFulService(String channel, String serviceId) {
        final String key = Joiner.on("_").join(channel, serviceId);
        if (restFulServiceMap.containsKey(key)) {
            return restFulServiceMap.get(key);
        }
        return null;
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        if (CollectionUtils.isNotEmpty(baseRestFulServices)) {
            baseRestFulServices.forEach(baseRestFulService -> {
                restFulServiceMap.put(Joiner.on("_").join(baseRestFulService.channel(), baseRestFulService.serviceId()), baseRestFulService);
            });
        }
    }
}
