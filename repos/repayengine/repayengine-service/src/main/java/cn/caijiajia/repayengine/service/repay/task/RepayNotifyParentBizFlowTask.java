package cn.caijiajia.repayengine.service.repay.task;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import lombok.Builder;
import lombok.extern.slf4j.Slf4j;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/08/13 16:21
 */
@Slf4j
@Builder
public class RepayNotifyParentBizFlowTask implements Runnable{
    private String bizKey;
    private String bizSerial;
    private boolean ignoreNextHandleTime;
    private BizFlowClient bizFlowClient;

    @Override
    public void run() {
        BizFlowReq req = new BizFlowReq();
        req.setBizKey(bizKey);
        req.setBizSerial(bizSerial);
        req.setIgnoreNextHandleTime(ignoreNextHandleTime);
        bizFlowClient.runBizFlow(req);
    }
}
