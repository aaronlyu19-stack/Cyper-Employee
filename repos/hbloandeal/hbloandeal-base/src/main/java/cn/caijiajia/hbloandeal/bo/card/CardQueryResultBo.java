package cn.caijiajia.hbloandeal.bo.card;

import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.vo.CardListVo;
import cn.caijiajia.hbloandeal.vo.HbCreditCard;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午6:07 2018/2/1
 * @Description:
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class CardQueryResultBo extends CardResultBaseBo {

    /** 卡列表封装VO */
    private CardListVo cardListVo;

    //v2版本我的银行卡
    private UserCardListVo userCardListVo;
    //v2版本储蓄卡列表
    private DebitCardListVo debitCardListVo;
    //v2版本信用卡列表
    private List<HbCreditCard> creditCardList;

    private String bank = "";

    private String assetId = "";
}
