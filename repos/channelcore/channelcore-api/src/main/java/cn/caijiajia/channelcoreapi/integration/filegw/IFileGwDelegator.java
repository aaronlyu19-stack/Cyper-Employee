package cn.caijiajia.channelcoreapi.integration.filegw;

import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 文件网关服务
 *
 * @author liuchenglong
 * @date 2025-04-27 09:50
 */
public interface IFileGwDelegator extends IDelegator {

    /**
     * 文件网关文件传输
     *
     * @param fileGwTransferBO 文件网关文件传输请求
     * @return 文件网关文件传输响应
     */
    FileGwTransferResponseBO transfer(FileGwTransferBO fileGwTransferBO);
}
