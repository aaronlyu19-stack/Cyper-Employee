package cn.caijiajia.hbloandeal.bo.enjoylend;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/12/25 10:39
 * @Description:
 */
@Data
public class EnjoyLendHome {

    private List<EnjoyLendCard> enjoyLendCards = new ArrayList<>();


    public void addCard(EnjoyLendCard card) {
        if (card == null) {
            return;
        }
        if (enjoyLendCards == null) {
            enjoyLendCards = Lists.newArrayList();
        }
        enjoyLendCards.add(card);
    }
}
