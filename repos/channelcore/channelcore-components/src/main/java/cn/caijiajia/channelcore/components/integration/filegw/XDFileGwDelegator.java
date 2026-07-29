package cn.caijiajia.channelcore.components.integration.filegw;

import cn.caijiajia.channelcore.components.convertor.FileGWMapping;
import cn.caijiajia.channelcore.components.domain.filegw.FileGwTransferBO;
import cn.caijiajia.channelcore.components.domain.filegw.FileGwTransferResponseBO;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.resp.FileGwTransferResp;
import cn.caijiajia.filegw.feignclient.FilegwFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 小贷文件网关Delegator
 */
@Slf4j
@Service
public class XDFileGwDelegator {
    @Autowired
    private FilegwFeignClient filegwFeignClient;

    /**
     * 调用文件网关传输文件
     * @param fileGwTransferBO 文件传输入参bo
     * @return 文件网关返回bo
     */
    public FileGwTransferResponseBO transfer(FileGwTransferBO fileGwTransferBO) {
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
    }
}
