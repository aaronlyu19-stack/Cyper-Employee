package cn.caijiajia.channelcore.enums.repay;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 扣款方式
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public enum DeductWay {

    THIRD_PAY_DEDUCT("三方支付扣款"),
    XD_DEDUCT("小贷扣款"),
    PARTNER_DEDUCT("合作方扣款"),
    OFFLINE_PAY("线下还款");

    private final String caption;

}
