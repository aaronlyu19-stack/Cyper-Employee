package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.util.UuidUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 构建文件传输请求报文-默认值
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 5:22 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class DefaultFileReqBuilder implements IFileReqBuilder {

    /**
     * 构造文件传输类
     *
     * @param bo
     * @return
     */
    @Override
    public FileGwTransferReq build(FileTransferNode bo) {
        String bizSerial = UuidUtils.getUuid();
        return FileGwTransferReq.builder()
                .bizSerial(bizSerial).interfaceId(bo.getInterfaceId())
                .srcPath(bo.getFileName()).extField(bo.getExt())
                .build();
    }
}
