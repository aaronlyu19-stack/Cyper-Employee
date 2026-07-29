package cn.caijiajia.channelcore.service.common.repay;

import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.service.Repay;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;

/**
 * 还款通知
 */
public interface IRepayNoticeService extends Repay {


    /**
     * 返现通知
     * @param repayApplyResult 还款结果
     */
    void rebackNotice(RepayApplyResultMsg repayApplyResult);
}
