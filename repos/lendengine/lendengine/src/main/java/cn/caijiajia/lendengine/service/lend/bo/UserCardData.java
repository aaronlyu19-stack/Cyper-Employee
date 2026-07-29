package cn.caijiajia.lendengine.service.lend.bo;

import cn.caijiajia.lendengine.bo.CardDom;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 12:34
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserCardData {
    /**
     * 信用卡列表
     */
    private List<CardDom> creditCardList;

    /**
     * 储蓄卡列表
     */
    private List<CardDom> debitCardList;

}
