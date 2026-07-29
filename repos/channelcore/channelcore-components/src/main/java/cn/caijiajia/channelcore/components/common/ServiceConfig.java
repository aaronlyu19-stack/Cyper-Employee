package cn.caijiajia.channelcore.components.common;


import cn.caijiajia.channelcore.components.config.RestFulServices;
import cn.caijiajia.channelcore.components.service.convert.BaseRestFulService;
import cn.caijiajia.channelcore.components.service.file.IFileHandleService;
import com.google.common.base.Joiner;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 接口服务配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/19
 */
@Configuration
public class ServiceConfig {

    @Autowired(required = false)
    private List<BaseRestFulService> baseRestFulServices;

    /**
     * 创建并返回一个包含文件处理服务的映射。
     * 映射中的键是服务的渠道和文件类型组合，值是具体的服务实例。
     * 此方法通过筛选出基础RESTful服务中提供文件处理服务的实例，并根据渠道和文件类型生成映射键。
     * 如果没有符合条件的服务，则返回一个空映射。
     *
     * @return 包含文件处理服务的映射，键为渠道和文件类型的组合，值为具体的服务实例。
     */
    @Bean(name = "fileHandleServiceMap")
    public Map<String, IFileHandleService> fileHandleServiceMap() {
        if (CollectionUtils.isNotEmpty(baseRestFulServices)) {
            return baseRestFulServices.stream()
                    .filter(service -> RestFulServices.FILE_HANDLE.getServiceId().equals(service.serviceId()))
                    .map(service -> (IFileHandleService) service)
                    .collect(Collectors.toMap(service -> Joiner.on("_").join(service.channel(), service.fileType()), service -> service));
        }
        return Maps.newHashMap();
    }
}
