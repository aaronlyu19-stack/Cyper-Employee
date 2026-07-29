package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;

/**
 * 构建文件传输请求报文
 *
 * @Author wangjingyuan
 * @Date 2020/6/13 5:21 下午
 * @Version 1.0
 **/
public interface IFileReqBuilder {

    /**
     * 构建文件传输请求报文
     *
     * @param node
     * @return
     */
    FileGwTransferReq build(FileTransferNode node);

}
