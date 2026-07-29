package cn.caijiajia.accountingoperation.service.negotiateRepayment;

import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.*;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.*;

/**
 * @Author: Xia Yu
 * @Description: 协商还款服务接口
 * @Date:Create: in 2023/11/16 17:38
 */
public interface NegotiateRepayService {

    /**
     * 协商还款试算（金额）
     */
    NegotiateRepayTrialAmountResp negotiateRepayTrialAmount(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq);

    /**
     * 协商还款试算
     */
    NegotiateRepayTrialResp negotiateRepayTrial(NegotiateRepaymentTrialReq negotiateRepaymentTrialReq);

    /**
     * 协商还款申请
     */
    NegotiateRepayApplyResp negotiateRepayApply(NegotiateRepayApplyReq negotiateRepayApplyReq);

    /**
     *协商还款确认
     */
    NegotiateRepayConfirmResp negotiateRepayConfirm(NegotiateRepayConfirmReq negotiateRepayConfirmReq);

    /**
     *协商还款取消
     */
    NegotiateRepayCancelResp negotiateRepayCancel(NegotiateRepayCancelReq negotiateRepayCancelReq);

    /**
     *协商还款记录查询
     */
    NegotiateRepayQueryRecordResp negotiateRepayQueryRecord(NegotiateRepayQueryRecordReq queryRecordReq);

    /**
     * 协商还款批量取消
     * @param negotiateRepayBatchCancelReq
     * @return
     */
    NegotiateRepayBatchCancelResp negotiateRepayBatchCancel(NegotiateRepayBatchCancelReq negotiateRepayBatchCancelReq);
}
