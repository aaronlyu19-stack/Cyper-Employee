package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.card;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 甜橙分期查询银行卡响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
public class TcfqQueryCardResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -4241987540503803740L;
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
         * @see CardType
         */
        private String cardType;
        /**
         * 手机号
         */
        private String userMobile;
    }

    @Builder(builderMethodName = "tcfqQueryCardResponseBuilder")
    public TcfqQueryCardResponse(String result, String reasonCode, String reasonMsg, List<BankCard> bankCardList) {
        super(result, reasonCode, reasonMsg);
        this.bankCardList = bankCardList;
    }
}
