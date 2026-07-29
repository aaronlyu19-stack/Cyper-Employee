package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.paymentengine.service.bo.BindCardWithoutCodeBo;
import cn.caijiajia.paymentengine.wrapper.card.UserInfoBO;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/13 14:25
 */
public interface ICardInfoService {

    CardWrapper getCard(String uid,String cardId);

    String bindCardWithoutCode(BindCardWithoutCodeBo bindCardWithoutCodeBo);

    /**
     * 卡信息&已实名身份证号校验
     * 1.当前卡号是否已绑定其他uid
     * 2.如当前uid已实名，验证身份证号是否和当前身份证号一致
     * @param uid 用户标识
     * @param idNo 身份证号
     * @param cardNo 卡号
     */
    void cardInfoCheck(String uid,String idNo, String cardNo);

    /**
     * 根据uid获取用户信息
     * @param uid 用户标识
     * @return 用户信息
     */
    UserInfoBO getUserInfo(String uid);
}
