package cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.imp;

import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;
import cn.caijiajia.bankgateway.common.constant.CardInfo;
import cn.caijiajia.bankgateway.common.constant.QueryType;
import cn.caijiajia.bankgateway.common.constant.UseType;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.service.fundcore.repay.defaultCard.DefaultCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DefaultCardServiceImpl implements DefaultCardService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;

    @Override
    public DefaultCardInfo getDefaultCardInfo(GetDefaultCard getDefaultCard) {
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(getDefaultCard.getUid());
        List<CardInfo> cardInfos = Lists.newArrayList();
        CardInfo cardInfo;
        //TODO:放款卡需要by资方选择不同的类型
        if (QueryType.LEND.equals(getDefaultCard.getQueryType())) {
            cardInfo = this.getCardInfo(userApplyInfoResp.getDebitCardNo(), UseType.LEND);
            if (cardInfo != null) {
                cardInfos.add(cardInfo);
            }
        } else if (QueryType.REPAY.equals(getDefaultCard.getQueryType())) {
            cardInfo = this.getCardInfo(userApplyInfoResp.getDebitCardNo(), UseType.REPAY);
            if (cardInfo != null) {
                cardInfos.add(cardInfo);
            }
        } else {
            cardInfo = this.getCardInfo(userApplyInfoResp.getDebitCardNo(), UseType.REPAY);
            if (cardInfo != null) {
                cardInfos.add(cardInfo);
            }

            cardInfo = this.getCardInfo(userApplyInfoResp.getDebitCardNo(), UseType.LEND);
            if (cardInfo != null) {
                cardInfos.add(cardInfo);
            }
        }
        return DefaultCardInfo.builder().uid(getDefaultCard.getUid()).cardInfoList(cardInfos).build();
    }

    public CardInfo getCardInfo(String cardId, UseType useType) {
        CardVo cardVo = obtainCardService.getCardInfo(cardId);
        return null != cardVo ? CardInfo.builder().cardNo(cardVo.getCardNo()).cardBank(cardVo.getBankName()).cardType(cardVo.getCardType()).useType(useType).build() : null;
    }
}
