package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.jmx;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.util.AnnotationUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * @Description:
 * @Author: zhanghua
 * @CreateDate: 2019-09-06 11:37
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019-09-06 11:37
 * @UpdateRemark:
 * @Version: 1.0
 */
@Slf4j
@Component
public class JmxFileGenAndTransferFactory {

    @Autowired
    private List<JmxFileAndTransService> services;

    /**
     * 获取文件生成的服务类
     *
     * @param fileGenType
     * @return
     */
    public JmxFileAndTransService getSupportService(FileGenTypeEnum fileGenType) {
        // 针对服务类进行筛选
        List<JmxFileAndTransService> matchedServices = services.stream().filter(service -> {
            Class<?> serviceName = service.getClass();
            if (AnnotationUtils.isAnnotatedWith(serviceName, FileGenType.class)) {
                FileGenTypeEnum annoType = serviceName.getAnnotation(FileGenType.class).value();
                return annoType == fileGenType;
            } else {
                log.warn("{}服务配置有误", fileGenType.getDesc());
                return false;
            }
        }).collect(toList());

        // 获取实际的服务类
        if (CollectionUtils.isEmpty(matchedServices)) {
            log.warn("{}服务配置有误", fileGenType.getDesc());
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "配置错误：未实现的服务类");
        } else if (matchedServices.size() != 1) {
            log.warn("{}服务配置有误", fileGenType.getDesc());
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "配置错误：存在多个服务类");
        } else {
            return matchedServices.get(0);
        }
    }

}
