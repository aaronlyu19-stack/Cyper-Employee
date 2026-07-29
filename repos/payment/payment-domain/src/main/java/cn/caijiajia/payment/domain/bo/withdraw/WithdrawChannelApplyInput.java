package cn.caijiajia.payment.domain.bo.withdraw;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WithdrawChannelApplyInput {

    /**
     * 交易信息
     */
    private WithdrawTransInfo withdrawTransInfo;

    /**
     * 渠道信息
     */
    private WithdrawChannelInfo withdrawChannelInfo;

    /**
     * 收款人信息
     */
    private WithdrawPayeeInfo withdrawPayeeInfo;

    /**
     * 付款人信息
     */
    private WithdrawPayInfo withdrawPayInfo;

}
