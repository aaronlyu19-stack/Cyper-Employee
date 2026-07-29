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
 * @date：2019-08-02 14:32
 * @author：lujie
 */
@Slf4j
@Builder
public class RepayApplyBizTask implements Runnable {

    private String bizType;

    private String bizSerial;

    private RepayContext repayTaskContext;

    private BizFlowClient bizFlowClient;

    /**
     * 创建业务流程
     */
    private BizflowResp runBizFlow(String bizKey,
                                   String bizSerial,RepayContext context) {
        BizFlowReq<RepayContext> executeReq = new BizFlowReq<RepayContext>();
        executeReq.setBizKey(bizKey);
        //TODO 这种方案，待 BIZFLOW 升级完成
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
        runBizFlow(bizType, bizSerial,repayTaskContext);
    }
}
