package cn.caijiajia.payment.client.feign.paygw;

import cn.caijiajia.payment.client.wrapper.paygw.*;

/**
 * 提现
 */
public interface IWithdrawPayGwClient {

    /**
     * 提现申请
     *
     * @param withdrawApplyPayGwRequest
     * @return
     */
    WithdrawApplyPayGwResponse withdrawApply(WithdrawApplyPayGwRequest withdrawApplyPayGwRequest);

    /**
     * 提现结果查询
     *
     * @param withdrawQueryPayGwRequest
     * @return
     */
    WithdrawQueryPayGwResponse withdrawQuery(WithdrawQueryPayGwRequest withdrawQueryPayGwRequest);
}