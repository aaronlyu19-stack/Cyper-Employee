package cn.caijiajia.fundcore.service.pipeline.v2.file.builder;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

import java.util.List;

/**
 * 构造文件传输子类
 *
 * @Author wangjingyuan
 * @Date 2020/5/19 3:49 下午
 * @Version 1.0
 **/
public interface IFileGwSubTransferReqBuilder {

    /**
     * 构建文件传输子类
     *
     * @param lendTransBo
     * @return
     */
    List<SubFileTransferReq> buildSubFileTransferReq(LendTransBo lendTransBo);
}
