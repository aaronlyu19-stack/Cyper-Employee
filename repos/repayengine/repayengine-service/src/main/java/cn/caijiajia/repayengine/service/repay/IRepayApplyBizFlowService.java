package cn.caijiajia.repayengine.service.repay;

import cn.caijiajia.repayengine.common.msg.PaymentDeductResultMsg;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;

/**
 * @author lujie
 * @desc 基于 bizflow 的还款申请流程
 * @date 2019-08-20 11:12:37
 */
public interface IRepayApplyBizFlowService {

    /**
     * 还款申请提交-灰度
     *
     * @param req - 原始还款请求 Request 对象
     * @return RepayApplySubmitResp - 接口响应的 Response 对象
     */
    RepayApplySubmitResp repayApply(RepayApplySubmitReq req);

    /**
     * 还款试算接口
     *
     * @param req
     * @return
     */
    RepayTrialResp repayTrial(RepayTrialReq req);

    void restoreBizFlow(PaymentDeductResultMsg paymentDeductResultMsg);
}
