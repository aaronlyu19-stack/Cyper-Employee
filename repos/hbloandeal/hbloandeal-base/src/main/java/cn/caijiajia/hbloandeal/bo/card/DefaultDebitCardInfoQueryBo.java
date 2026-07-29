package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

import java.util.List;

/**
 * Created by chencheng on 2018/3/19.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DefaultDebitCardInfoQueryBo {

    private String uid;

    private String bank;

    private String assetId;

    /**
     * 是否是外部资方
     */
    private Boolean outerAsset;

    private List<Card> debitCardList;   //用户绑定的储蓄卡，用于查询外部的默认卡

    @Setter
    @Getter
    public static class Card {
        private String cardId;

        private String cardNo;

        private String bankName;
    }
}
