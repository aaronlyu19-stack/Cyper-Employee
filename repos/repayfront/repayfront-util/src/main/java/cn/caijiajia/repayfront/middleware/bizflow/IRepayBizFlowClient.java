package cn.caijiajia.repayfront.middleware.bizflow;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
public interface IRepayBizFlowClient {

    <T> BizflowResp<T> run(BizFlowReq<T> req);
}
