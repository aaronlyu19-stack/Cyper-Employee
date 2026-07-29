package cn.caijiajia.fundcore.service.fundcore.file.analysis;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.impl.FileAnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 文件生成和传输工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-06-13 18:19
 * @Version 1.0
 **/
@Slf4j
@Component
public class FileAnalysisServiceFactory {

    @Autowired
    private List<FileAnalysisService> services;

    /**
     * 获取文件生成的服务类
     *
     * @param fileGenType
     * @return
     */
    public IFileAnalysisService getSupportService(FileGenTypeEnum fileGenType) {
        // 针对服务类进行筛选
        List<IFileAnalysisService> matchedServices = services.stream().filter(service -> {
            Class<?> serviceName = service.getClass();
            return serviceName.isAnnotationPresent(FileGenType.class)
                    && serviceName.getAnnotation(FileGenType.class).value() == fileGenType;
        }).collect(toList());

        // 获取实际的服务类
        if (CollectionUtils.isEmpty(matchedServices)) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "配置错误：未实现的服务类");
        } else if (matchedServices.size() != 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "配置错误：存在多个服务类");
        } else {
            return matchedServices.get(0);
        }
    }

}
