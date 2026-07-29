package cn.caijiajia.channelcore.difference.aqy.entity.webvo.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 查询银行卡响应
 *
 * </pre>
 */
@Setter
@Getter
public class AqyQueryCardResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -5821596556250566285L;

    /**
     * 银行卡列表
     */
    private List<BankCard> bankCardList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class BankCard {
        /**
         * 开户行
         */
        private String bankNo;
        /**
         * 开户行-中文
         */
        private String bankName;
        /**
         * 银行卡号
         */
        private String cardNo;
        /**
         * 银行卡类型
         *
         */
        private String cardType;
        /**
         * 手机号
         */
        private String userMobile;
    }

    @Builder(builderMethodName = "aqyQueryCardResponseBuilder")
    public AqyQueryCardResponse(String result, String reasonCode, String reasonMsg, List<BankCard> bankCardList) {
        super(result, reasonCode, reasonMsg);
        this.bankCardList = bankCardList;
    }
}
