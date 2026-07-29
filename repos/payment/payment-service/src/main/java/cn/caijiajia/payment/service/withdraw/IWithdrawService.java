package cn.caijiajia.payment.service.withdraw;

import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryOutput;

/**
 * 提现
 */
public interface IWithdrawService {

    /**
     * 提现申请
     *
     * @param withdrawApplyInput
     * @return
     */
    WithdrawApplyOutput apply(WithdrawApplyInput withdrawApplyInput);

    /**
     * 提现申请
     *
     * @param withdrawChannelApplyInput
     * @return
     */
    WithdrawChannelApplyOutput applyChannel(WithdrawChannelApplyInput withdrawChannelApplyInput);

    /**
     * 提现结果查询
     *
     * @param withdrawResultQueryInput
     * @return
     */
    WithdrawResultQueryOutput resultQuery(WithdrawResultQueryInput withdrawResultQueryInput);

}
