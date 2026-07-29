package cn.caijiajia.fundcore.service.fundcore.reconciliation.parser;

import cn.caijiajia.bankgateway.common.bo.ReconBo;
import cn.caijiajia.bankgateway.common.req.ParseReconReq;

/**
 * 对账文件解析器（对外接口）
 *
 * @Author wangjingyuan
 * @Date 2019-08-29 13:34
 * @Version 1.0
 **/
public interface IReconFileParser {

    /**
     * 解析对账文件字符串内容
     *
     * @param req
     * @return
     */
    ReconBo parse(ParseReconReq req);
}
