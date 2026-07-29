package cn.sunline.cls.base.service.context.negotiate;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsNegotiateFlow;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 15:27
 */
public class ClsNegotiateRepayContext<Q extends ReqInfo, P extends RespInfo> extends ClsTxnContext<ReqInfo, RespInfo> {

    private ClsNegotiateFlow clsNegotiateFlow;

    private ClsOrder clsOrder;

    public ClsNegotiateFlow getClsNegotiateFlow() {
        return clsNegotiateFlow;
    }

    public void setClsNegotiateFlow(ClsNegotiateFlow clsNegotiateFlow) {
        this.clsNegotiateFlow = clsNegotiateFlow;
    }

    public ClsOrder getClsOrder() {
        return clsOrder;
    }

    public void setClsOrder(ClsOrder clsOrder) {
        this.clsOrder = clsOrder;
    }
}
