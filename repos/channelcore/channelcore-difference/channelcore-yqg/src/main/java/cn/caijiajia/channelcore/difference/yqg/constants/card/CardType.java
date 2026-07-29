package cn.caijiajia.channelcore.difference.yqg.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * <pre>
 * 银行卡类型
 * 1.储蓄卡 2. 信用卡
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum CardType {
    /**
     * 储蓄卡
     */
    DEBIT_CARD(1),
    /**
     * 信用卡
     */
    CREDIT_CARD(2),
    ;
    private final Integer code;

}
