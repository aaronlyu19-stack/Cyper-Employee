package cn.caijiajia.payment.domain.bo.common.decision;

import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import lombok.Data;

/**
 * DecisionContext
 *
 * @author kancy
 * @date 2020/11/12 11:47
 */
@Data
public class DecisionContext {
    private String id;
    private Throwable throwable;
    private Object input;
    private Object output;
    private long startExecuteTime;
    private long endExecuteTime;

    public DecisionContext() {
        this.id = IDUtils.genUUID();
    }

    public long getExecuteTime(){
        return (endExecuteTime > 0) ? endExecuteTime - startExecuteTime: System.currentTimeMillis() - startExecuteTime;
    }

    @Data
    public static class BizFlowDecisionContext extends DecisionContext {
        private BizFlowReq bizFlowReq;
        private BizflowResp bizflowResp;
    }

}
