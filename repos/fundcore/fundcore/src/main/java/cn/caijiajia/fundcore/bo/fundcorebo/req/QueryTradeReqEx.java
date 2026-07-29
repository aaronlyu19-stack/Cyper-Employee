package cn.caijiajia.fundcore.bo.fundcorebo.req;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.fundcore.bo.fundcorebo.enhance.IBankAware;

/**
 * 查询trade的增强类，只为增加IBankAware支持
 *
 * @Author wangjingyuan
 * @Date 2019-05-14 14:43
 * @Version 1.0
 **/
public class QueryTradeReqEx extends QueryTradeReq implements IBankAware {

    /**
     * 转换类
     *
     * @param queryTradeReq
     */
    public QueryTradeReqEx(QueryTradeReq queryTradeReq) {
        super();
        setBank(queryTradeReq.getBank());
        setUid(queryTradeReq.getUid());
        setAccountNo(queryTradeReq.getAccountNo());
        setLawId(queryTradeReq.getLawId());
        setBizSerial(queryTradeReq.getBizSerial());
        setStageOrderNo(queryTradeReq.getStageOrderNo());
        setForceQuery(queryTradeReq.isForceQuery());
    }

}
