package cn.caijiajia.hbloandeal.service.card.query;

import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.vo.HbCreditCard;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import org.springframework.stereotype.Service;

/**
 * 卡信息脱敏节点
 * cardNo不返回给客户端
 *
 * Created by wangyang on 2018/4/26.
 */
@Service
public class CardV2QueryDesensitizationNode implements ICardQueryNode {

    @Override
    public CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception{
        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        resultBo.setNodeName("CardV2QueryDesensitizationNode");
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);

        for(HbDebitCard hbDebitCard:resultBo.getUserCardListVo().getDebitCardList()){
            hbDebitCard.setCardNo(null);
        }
        for(HbDebitCard hbDebitCard:resultBo.getDebitCardListVo().getDebitCardList()){
            hbDebitCard.setCardNo(null);
        }
        for(HbCreditCard hbCreditCard:resultBo.getUserCardListVo().getCreditCardList()){
            hbCreditCard.setCardNo(null);
        }
        for(HbCreditCard hbCreditCard:resultBo.getCreditCardList()){
            hbCreditCard.setCardNo(null);
        }
        return resultBo;
    }


}
