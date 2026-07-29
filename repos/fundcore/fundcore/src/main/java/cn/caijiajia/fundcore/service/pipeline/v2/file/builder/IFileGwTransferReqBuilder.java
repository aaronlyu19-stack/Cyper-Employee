package cn.caijiajia.fundcore.service.pipeline.v2.file.builder;

import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

import java.util.List;
import java.util.Map;

/**
 * 构建文件传输接口
 *
 * @Author wangjingyuan
 * @Date 2020/6/4 4:25 下午
 * @Version 1.0
 **/
public interface IFileGwTransferReqBuilder {

    /**
     * 构建文件传输类
     *
     * @param lendTransBo
     * @return
     */
    List<FileGwTransferReq> buildFileTransferReq(LendTransBo lendTransBo, Map<String, Object> facts);
}
