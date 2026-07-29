package cn.caijiajia.paymentengine.service.process;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.paymentengine.domain.context.Context;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/06 12:11
 */
@Slf4j
@Builder
public class BizTask implements Runnable {

    private String bizKey;

    private String bizSerial;

    private Context taskContext;

    private BizFlowClient bizFlowClient;

    /**
     * 创建业务流程
     */
    private BizflowResp runBizFlow(String bizKey,
                                   String bizSerial, Context context) {
        BizFlowReq<Context> executeReq = new BizFlowReq<Context>();
        executeReq.setBizKey(bizKey);
        executeReq.setBizSerial(bizSerial);
        Map<String, Object> facts = new HashMap<>();
        executeReq.setFacts(facts);
        executeReq.setRequestParam(context);
        return bizFlowClient.runBizFlow(executeReq);
    }

    @Override
    public void run() {
        runBizFlow(bizKey, bizSerial,taskContext);
    }
}