package cn.caijiajia.channelcore.difference.tckj.entity.webvo.card;

import cn.caijiajia.channelcore.difference.tckj.constants.card.TckjCardType;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.util.List;

/**
 * <pre>
 * 58同城查询银行卡响应
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TckjQueryCardResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -6213670339494210834L;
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
        private String openBank;
        /**
         * 银行卡号
         */
        private String bankCard;
        /**
         * 银行卡类型
         * @see TckjCardType
         */
        private Integer cardType;
        /**
         * 预留手机号
         */
        private String phone;
    }
}
