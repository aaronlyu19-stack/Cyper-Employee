package cn.caijiajia.fundcore.job.file.standard;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.util.AnnotationUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 标准化-文件操作工厂类
 *
 * @author admin
 */
@Slf4j
@Component
public class FundStandardFileOperateFactory {

    @Autowired
    private List<FundStandardFileOperateService> services;

    @Autowired
    private FundStandardFileOperateFlowServiceImpl defaultService;

    /**
     * 获取文件生成的服务类
     *
     * @param fileGenType 文件类型
     * @return 匹配的服务类
     */
    public FundStandardFileOperateService getSupportService(FileGenTypeEnum fileGenType) {
        // 针对服务类进行筛选
        List<FundStandardFileOperateService> matchedServices = services.stream().filter(service -> {
            Class<?> serviceName = service.getClass();
            if (AnnotationUtils.isAnnotatedWith(serviceName, FileGenType.class)) {
                FileGenTypeEnum annoType = serviceName.getAnnotation(FileGenType.class).value();
                return annoType == fileGenType;
            }
            return false;
        }).collect(toList());
        // 获取实际的服务类
        if (CollectionUtils.isEmpty(matchedServices)) {
            throw new CjjServerException(ErrorResponse.NOT_SUPPORTED_CODE, "配置错误：未实现的服务类");
        }
        if (matchedServices.size() != 1) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "配置错误：存在多个服务类");
        }
        return defaultService;
    }


    /**
     * 获取文件生成的服务类
     *
     * @param bank 资方bank
     * @return 匹配的服务类
     */
    public FundStandardFileOperateService getSupportService(String bank) {
        return ServiceSupportUtils.getAnalysisService(services, BankEnum.valueOf(bank), defaultService);
    }
}
