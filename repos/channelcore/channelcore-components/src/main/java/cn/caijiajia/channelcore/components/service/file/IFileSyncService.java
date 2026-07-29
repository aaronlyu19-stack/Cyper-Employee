package cn.caijiajia.channelcore.components.service.file;


import cn.caijiajia.channelcore.components.domain.file.FileSyncBO;

/**
 * <pre>
 * 文件执行服务
 * </pre>
 *
 * @author xiayu
 */
public interface IFileSyncService {

    /**
     * 执行数据修复
     * @param fileSyncBO fileBo
     */
    void execute(FileSyncBO fileSyncBO);
}
