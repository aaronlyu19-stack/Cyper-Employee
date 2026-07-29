package cn.caijiajia.fundcore.service.fundcore.file.standard;

import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.bo.common.FilePersonalizationResult;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * 文件个性化处理工程类
 *
 * @author liuchenglong
 * @date 2022/07/26/14:06
 */
@Component
public class FilePersonalizationServiceFactory {

    @Autowired
    private List<FundStandardFilePersonalizationService> serviceList;

    @Autowired
    private FundStandardDefaultFilePersonalizationServiceImpl defaultService;

    /**
     * 获取文件个性化处理的服务类
     * 首先根据文件操作类型，再根据资方bank
     *
     * @param fileGenType 文件操作类型
     * @param bank        资方bank
     * @return {@link FundStandardFilePersonalizationService} 对应的实现类
     */
    public FundStandardFilePersonalizationService getSupportService(@NonNull FileGenTypeEnum fileGenType,
                                                                    @NonNull String bank) {
        // 针对服务类进行筛选
        List<FundStandardFilePersonalizationService> matchedServices = serviceList.stream().filter(service -> {
            Class<?> serviceName = service.getClass();
            return serviceName.isAnnotationPresent(FileGenType.class)
                    && serviceName.getAnnotation(FileGenType.class).value() == fileGenType;
        }).collect(toList());

        // 获取实际的服务类
        if (CollectionUtils.isEmpty(matchedServices)) {
            return defaultService;
        }
        return ServiceSupportUtils.getAnalysisService(matchedServices, BankEnum.valueOf(bank), defaultService);
    }

    public FilePersonalizationResult afterFileGwTransfer(FileTransferBo fileTransferBo) {
        return getSupportService(fileTransferBo.getFileGenType(), fileTransferBo.getBank())
                .afterFileGwTransfer(fileTransferBo);
    }
}
