package cn.caijiajia.fundcore.service.standard.infoupload.build;

import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

import java.util.List;
import java.util.Map;

/**
 * @author zengxiaojie
 */
public interface ISubFileTransferReqBuilder {

    /**
     * 构造文件传输请求类
     * @param lendTransBo
     * @param facts 业务流上下文输入项
     * @return
     */
    List<SubFileTransferReq> buildSubFileTransferReq(LendTransBo lendTransBo, Map<String, Object> facts);
}
