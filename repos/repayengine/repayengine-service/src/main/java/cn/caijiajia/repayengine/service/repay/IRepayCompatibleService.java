package cn.caijiajia.repayengine.service.repay;

import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplyResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitOutput;

public interface IRepayCompatibleService {

    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplySubmitReq->RepayApplySubmitInput
     *
     * @param req
     * @return
     */
    RepayApplySubmitInput buildRepayApplyInputFromReq(RepayApplySubmitReq req);

    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplySubmitReq->RepayApplyReq
     *
     * @param input
     * @return
     */
    RepayApplyReq buildRepayApplyReqFromReq(RepayApplySubmitReq input);


    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplyResp->RepayApplySubmitResp
     *
     * @param resp
     * @return
     */
    RepayApplySubmitResp buildResponseFromRepayApplyResp(RepayApplyResp resp);

    /**
     * 兼容需要的对象转换，为了解决业务处理流程中的对象不发生变化
     * RepayApplySubmitOutput->RepayApplySubmitResp
     *
     * @param output
     * @return
     */
    RepayApplySubmitResp buildRepayApplySubmitRespFromOut(RepayApplySubmitOutput output);
}
