package cn.caijiajia.repayengine.service.refund;

import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.req.RefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.api.resp.RefundApplyResp;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bo.refund.RefundInvokerResponse;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;

public interface RefundService {

    /**
     * 退款发出
     */
    RefundInvokerResponse repayRefund(RefundBill refundBill);

    /**
     * 退款状态查询
     */
    RefundInvokerResponse queryRefundStatus(RefundBill refundBill);

    /**
     * 通用退款申请
     */
    RefundApplyResp refundApply(RefundApplyReq req);

    /**
     * 批量退款申请
     */
    BatchRefundApplyResp batchRefundApply(BatchRefundApplyReq req);

    /**
     * 执行 loancore 应退记账
     */
    void executeLoanCoreRefund(RefundBill refundBill);

    /**
     * 单订单退款试算
     */
    RefundTrialOrderResp refundTrial(String repayApplyNo, StageOrderWrapper stageOrder);

    /**
     * 初始化退款记录
     */
    RefundBill initRefundBill(RefundApplyReq req, Integer finalRefundAmount, StageOrderWrapper stageOrderWrapper, RefundTrialOrderResp refundTrialOrderResp);
}
