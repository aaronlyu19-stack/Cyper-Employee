package cn.caijiajia.hbloandeal.service.card.defaultDebitCard;


import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * Created by chencheng on 2018/3/19.
 */
public abstract class AbstractDefaultDebitCard {

    @Autowired
    private Configs configs;

    public abstract DefaultDebitCardInfo queryDefaultDebitCard(DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo);

    public String getCardInfo(String cardNo) {
        return "（" + getCardNoLast4(cardNo) + "）";
    }

    public String getCardNoLast4(String cardNo) {
        int length = cardNo.length();
        return cardNo.substring(length > 4 ? length - 4 : 0);
    }

    public String queryBankUrl(String bankName){
        Map<String, Map<String, String>> bankPicUrl = configs.getBankPictureUrls();
        String bankPicUrlStr = null;
        if (bankPicUrl.containsKey(bankName)) {
            bankPicUrlStr = String.valueOf(bankPicUrl.get(bankName).get("DEBIT"));
        } else if (bankPicUrl.containsKey("default")) {
            bankPicUrlStr = String.valueOf(bankPicUrl.get("default"));
        }
        return bankPicUrlStr;
    }

}
