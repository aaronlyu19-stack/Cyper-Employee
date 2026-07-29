package cn.caijiajia.fundcore.service.job;

import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 补充协议上传服务工厂
 *
 * @author huchen
 * @date 2025/08/11
 */
@Service
public class SupplementalProtocolUploadServiceFactory {
    private static final Map<String, ISupplementalProtocolUploadService> strategies = new HashMap<>();

    @Resource
    private DefaultSupplementalProtocolUploadService defaultSupplementalProtocolUploadService;

    /**
     * 补充协议上传服务工厂
     *
     * @param serviceList 服务列表
     */
    public SupplementalProtocolUploadServiceFactory (List<ISupplementalProtocolUploadService> serviceList) {
        serviceList.forEach(service -> strategies.put(service.getName(), service));
    }

    /**
     * 获取服务
     *
     * @param bankName 银行名称
     * @return {@link ISupplementalProtocolUploadService }
     */
    public ISupplementalProtocolUploadService getService(String bankName) {
        return strategies.getOrDefault(bankName, defaultSupplementalProtocolUploadService);
    }


}
