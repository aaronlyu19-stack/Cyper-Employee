package cn.caijiajia.channelcore.components.service.file;

import cn.caijiajia.channelcore.constants.enums.SceneEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author xiayu
 */
@Service
public class FileSyncServiceFactory {

    @Autowired
    private ApplyFileSyncServiceImpl applyFileSyncService;
    @Autowired
    private CertFileSyncServiceImpl certFileSyncService;
    /**
     * 获取数据修复服务类
     *
     * @param bizScene 业务场景
     * @return service
     */
    public IFileSyncService fetchFixService(String bizScene) {
        if (SceneEnum.CERT_SYNC.name().equals(bizScene)) {
            return certFileSyncService;
        }
        return applyFileSyncService;
    }
}
