package cn.caijiajia.channelcore.difference.fql.entity.webvo.card;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 查询用户已绑定的银行卡响应
 *
 * </pre>
 *
 * @author admin
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlQueryCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -1196665578708912927L;
    /**
     * 银行卡列表
     */
    private List<BankCard> cardList;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static final class BankCard {
        /**
         * 银行卡号
         */
        private String cardNo;
        /**
         * 银行名称-中文
         */
        private String bankName;

        /**
         * 合作方银行卡唯一标识
         */
        private String cardIndex;
        /**
         * 银行图标地址
         */
        private String bankIcon;
        /**
         * 银行卡bin简称
         */
        private String abbr;
    }
}
