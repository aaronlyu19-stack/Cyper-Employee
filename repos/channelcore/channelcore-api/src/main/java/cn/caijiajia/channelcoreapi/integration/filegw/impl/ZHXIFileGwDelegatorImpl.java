package cn.caijiajia.channelcoreapi.integration.filegw.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.FileGWMapping;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcoreapi.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.filegw.IFileGwDelegator;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 文件网关服务实现
 *
 * @author liuchenglong
 * @date 2025-04-27 10:02
 */
@Slf4j
@Service
public class ZHXIFileGwDelegatorImpl extends BaseZhxDelegator implements IFileGwDelegator {
    @Autowired
    private FilegwFeignClient filegwFeignClient;

    @Override
    public FileGwTransferResponseBO transfer(FileGwTransferBO fileGwTransferBO) {
        return super.apply(() -> {
            FileGwTransferReq fileGwTransferReq = FileGWMapping.INSTANCE.convertToFileGwTransferReq(fileGwTransferBO);
            log.info("文件网关传输请求, request: {}", JSON.toJSONString(fileGwTransferReq));
            FileGwTransferResp fileGwTransferResp = filegwFeignClient.transfer(fileGwTransferReq);
            log.info("文件网关传输请求响应, response: {}", JSON.toJSONString(fileGwTransferResp));
            FileGwTransferResponseBO fileGwTransferRespBO = FileGWMapping.INSTANCE.convertToFileGwTransferResponseBO(fileGwTransferResp);
            if (fileGwTransferRespBO != null
                    && fileGwTransferRespBO.isAccept()
                    && "2000".equals(fileGwTransferRespBO.getCode())) {
                fileGwTransferRespBO.setTransferSuccess(true);
                return fileGwTransferRespBO;
            }
            log.warn("文件网关传输请求异常, request: {}, response: {}", JSON.toJSONString(fileGwTransferReq), JSON.toJSONString(fileGwTransferResp));
            fileGwTransferRespBO = Optional.ofNullable(fileGwTransferRespBO).orElse(new FileGwTransferResponseBO());
            fileGwTransferRespBO.setTransferSuccess(false);
            return fileGwTransferRespBO;
        });
    }


    @Override
    protected String callError() {
        return CallError.CALL_FILE_GW_ERROR.getMsg();
    }
}
