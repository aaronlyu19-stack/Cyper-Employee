package cn.caijiajia.payment.client.wrapper.card;

import cn.caijiajia.card.common.resp.CardVo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 银行卡信息
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CardInfo {

    /**
     * 卡id
     */
    private String cardId;

    /**
     * 卡预留手机号
     */
    private String mobile;

    /**
     * 用户姓名
     */
    private String uname;

    /**
     * 卡号
     */
    private String cardNo;

    public void mapCardVo2This(CardVo cardVo) {
        this.setCardNo(cardVo.getCardNo());
        this.setMobile(cardVo.getMobile());
        this.setUname(cardVo.getUname());
        this.setCardId(cardVo.getCardId());
    }

}
