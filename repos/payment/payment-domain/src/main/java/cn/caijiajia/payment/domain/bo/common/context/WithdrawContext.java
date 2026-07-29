package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawPayInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawPayeeInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 提现业务上下文
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WithdrawContext {

    /**
     * 代付交易信息
     */
    private WithdrawTransInfo withdrawTransInfo;

    /**
     * 收款人信息
     */
    private WithdrawPayeeInfo withdrawPayeeInfo;

    /**
     * 付款人信息
     */
    private WithdrawPayInfo withdrawPayInfo;

    /**
     * 渠道信息
     */
    private WithdrawChannelInfo withdrawChannelInfo;

    public static WithdrawApplyContext mapWithdrawApplyInput2This(WithdrawApplyInput withdrawApplyInput) {
        WithdrawApplyContext withdrawApplyContext = new WithdrawApplyContext();

        // 交易信息
        withdrawApplyContext.setWithdrawTransInfo(withdrawApplyInput.getWithdrawTransInfo());
        // 收款信息
        withdrawApplyContext.setWithdrawPayeeInfo(withdrawApplyInput.getWithdrawPayeeInfo());
        // 付款信息
        withdrawApplyContext.setWithdrawPayInfo(withdrawApplyInput.getWithdrawPayInfo());
        withdrawApplyContext.setWithdrawChannelInfo(withdrawApplyInput.getWithdrawChannelInfo());

        return withdrawApplyContext;
    }

}
