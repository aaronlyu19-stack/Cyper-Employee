package cn.caijiajia.channelcoreapi.service.filegw;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.filegw.IFileGwDelegator;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * api 文件网关服务
 *
 * @author liuchenglong
 * @date 2025-04-27 10:26
 */
@Slf4j
@Service("apiFileGwService")
public class FileGwService {

    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * 调用文件网关传输
     *
     * @param fileGwTransferBO 文件网关传输参数
     * @return 文件网关传输结果
     */
    public FileGwTransferResponseBO transfer(FileGwTransferBO fileGwTransferBO) {
        try {
            IFileGwDelegator fileDelegator = delegatorFactory.getDelegator(IFileGwDelegator.class);
            return fileDelegator.transfer(fileGwTransferBO);
        } catch (Exception e) {
            log.warn("调用文件网关异常，fileGwTransferBO:{}", JSON.toJSONString(fileGwTransferBO), e);
            throw new ApiBizException(ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), "调用文件网关异常", e.getCause());
        }
    }
}
