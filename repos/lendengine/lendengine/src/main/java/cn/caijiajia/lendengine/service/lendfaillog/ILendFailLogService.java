package cn.caijiajia.lendengine.service.lendfaillog;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.req.QueryLendFailReasonReq;
import cn.caijiajia.lendengine.common.resp.LendFailReasonResp;
import cn.caijiajia.lendengine.domain.TLendFailLog;

import java.util.List;

/**
 * @Auther: guoxijin
 * @Date: 2018/6/25 15:57
 * @Description:
 */
public interface ILendFailLogService {

    void save(LendFailLog lendFailLog) throws CjjServerException;

    List<TLendFailLog> getLendFailLog(LendFailLog lendFailLog) throws CjjServerException;

    boolean isRepetitionLendFailLog(LendFailLog lendFailLog) throws CjjServerException;

    /**
     * 查询订单失败原因
     *
     * @param reasonReq
     * @return
     * @throws CjjServerException
     */
    LendFailReasonResp queryLendFailReasons(QueryLendFailReasonReq reasonReq);

}
