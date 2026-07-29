package cn.caijiajia.hbloandeal.bo.card;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by chencheng on 2018/3/19.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class DefaultDebitCardInfo {

    private String debitCardLogo;

    private String debitCardName;

    private String shortCardNo;

    private String cardNo;

    private String cardId;

    private String bankName;
    /**
     * 为true 代表当前默认卡为还呗默认卡
     */
    private Boolean hbDefaultCard;

    /**
     * 为true 代表当前默认卡为资方默认卡
     */
    private Boolean assetDefaultCard;

}
