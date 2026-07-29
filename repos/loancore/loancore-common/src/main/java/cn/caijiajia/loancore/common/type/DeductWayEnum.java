package cn.caijiajia.loancore.common.type;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DeductWayEnum {
    THIRD_PAY_DEDUCT("第三方支付扣款"),
    PARTNER_DEDUCT("合作伙伴扣款"),
    FUND_DEDUCT("资方扣款"),
    COMPENSATION_DEDUCT("代偿扣款"),
    BUYBACK_DEDUCT("回购扣款"),
    OFFLINE_PAY("线下还款")
    ;

    /**
     * 描述
     */
    private String desc;
}
