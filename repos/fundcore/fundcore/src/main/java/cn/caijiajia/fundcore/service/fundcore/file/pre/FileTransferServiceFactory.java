package cn.caijiajia.fundcore.service.fundcore.file.pre;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 文件上传工厂类
 *
 * @Author wangjingyuan
 * @Date 2019-05-30 16:40
 * @Version 1.0
 **/
@Slf4j
@Component
public class FileTransferServiceFactory {

    @Autowired
    private Configs configs;
    @Autowired
    private Map<String, IFileTransferPreService> services;

    /**
     * 查询适用的文件传输服务类
     *
     * @param interfaceId
     * @return
     */
    public IFileTransferPreService getFileTransferService(String interfaceId) {
        String beanName = configs.getFileTransferServiceName().get(interfaceId);
        log.info("当前使用的文件传输服务类beanName：{}", beanName);
        IFileTransferPreService service = services.get(beanName);
        if (service == null) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "未查询到适用的文件传输服务，请确认是否配置");
        }
        return service;
    }
}
