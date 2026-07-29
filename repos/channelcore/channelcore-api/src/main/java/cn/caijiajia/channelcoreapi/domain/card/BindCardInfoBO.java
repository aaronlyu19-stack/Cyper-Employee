package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author 黄士民
 * @date 2025/2/11 17:26
 */
@Getter
@Setter
@ToString
public class BindCardInfoBO {

    /**
     * 数禾绑卡id
     */
    private String cardId;

    /**
     * 银行编号
     */
    private String bankNo;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行卡
     */
    private String cardNo;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 姓名
     */
    private String userName;

    /**
     * 身份证号
     */
    private String identificationNo;

    /**
     * DEBIT：储蓄卡 CREDIT：信用卡
     */
    private String cardType;

    /**
     * 是否默认还款卡
     * Y：是
     * <p>
     * N：否
     */
    private Indicator defaultRepayCard;

    /**
     * 是否默认借款卡
     * Y：是
     * <p>
     * N：否
     */
    private Indicator defaultLendCard;
}
