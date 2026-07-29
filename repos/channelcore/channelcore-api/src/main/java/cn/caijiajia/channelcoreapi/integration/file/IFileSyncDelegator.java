package cn.caijiajia.channelcoreapi.integration.file;

import cn.caijiajia.channelcoreapi.domain.file.FileSyncBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * <pre>
 * 文件同步接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/6
 */
public interface IFileSyncDelegator extends IDelegator {

    /**
     * 文件同步接口
     *
     * @param fileSyncBO 文件同步接口
     * @return fileSyncBO
     */
    FileSyncBO syncFile(FileSyncBO fileSyncBO);

}
