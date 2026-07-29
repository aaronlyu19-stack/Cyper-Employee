package cn.caijiajia.repayfront.middleware.bizflow.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.repayfront.middleware.bizflow.IRepayBizFlowClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author liMingLiang
 * @date 2020/3/6
 */
@Service
public class RepayBizFlowClientImpl implements IRepayBizFlowClient {

    @Autowired
    private BizFlowClient bizFlowClient;

    /**
     * 新建或重试并且业务流程拉起执行
     * 可以使用重复的业务流号，如果前面的业务流处于PAUSED会重试拉起，如果处于RUNNING会抛送异常，否则返回上一次的结果
     */
    @Override
    public <T> BizflowResp<T> run(BizFlowReq<T> req) {
        return bizFlowClient.runBizFlow(req);
    }
}
