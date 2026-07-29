package cn.caijiajia.repayengine.service.repay.task;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * @desc：TODO
 * @date：2021-05-19 10:22:45
 * @author：lujie
 */
@Slf4j
@Builder
public class RepayBatchIncomeBizTask implements Runnable {

    private String bizType;

    private String bizSerial;

    private RepayContext repayContext;

    private BizFlowClient bizFlowClient;

    /**
     * 创建业务流程
     */
    private BizflowResp runBizFlow(String bizKey,
                                   String bizSerial, RepayContext context) {
        BizFlowReq<RepayContext> executeReq = new BizFlowReq<RepayContext>();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        Map<String, Object> facts = new HashMap<>();
        executeReq.setFacts(facts);
        executeReq.setRequestParam(context);
        return bizFlowClient.runBizFlow(executeReq);
    }

    /**
     * 还款申请提交
     *
     * @param repayContext
     * @return
     */


    /**
     * When an object implementing interface <code>Runnable</code> is used
     * to refreshPayTools a thread, starting the thread causes the object's
     * <code>run</code> method to be called in that separately executing
     * thread.
     * <p>
     * The general contract of the method <code>run</code> is that it may
     * take any action whatsoever.
     *
     * @see Thread#run()
     */
    @Override
    public void run() {
        //TODO 此处需要启动异步线程处理
        runBizFlow(bizType, bizSerial, repayContext);
    }
}
