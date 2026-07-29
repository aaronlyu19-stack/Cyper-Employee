package cn.caijiajia.channelcore.difference.tckj.constants.card;

import cn.caijiajia.card.common.constant.CardType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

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
public enum TckjCardType {
    /**
     * 储蓄卡
     */
    DEBIT_CARD(1, CardType.DEBIT),
    /**
     * 信用卡
     */
    CREDIT_CARD(2, CardType.CREDIT),
    ;
    private final Integer code;
    private final CardType cardType;

    public static TckjCardType valueFrom(String cardType) {
        return Arrays.stream(TckjCardType.values())
                .filter(tckjCardType -> tckjCardType.getCardType().name().equals(cardType))
                .findFirst()
                .orElse(null);
    }
}
