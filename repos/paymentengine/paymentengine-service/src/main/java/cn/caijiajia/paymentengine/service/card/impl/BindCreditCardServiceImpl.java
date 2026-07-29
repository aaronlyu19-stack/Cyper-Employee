package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.request.CreditBindCardReq;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.impl.PersonasClient;
import cn.caijiajia.paymentengine.service.bo.BindCardWithoutCodeBo;
import cn.caijiajia.paymentengine.service.card.IBindCreditCardService;
import cn.caijiajia.paymentengine.service.card.ICardInfoService;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/24 18:54
 */
@Service
@Slf4j
public class BindCreditCardServiceImpl implements IBindCreditCardService {

    @Autowired
    private ICardClient cardClient;

    @Autowired
    private PersonasClient personasClient;

    @Autowired
    private ICardInfoService cardInfoService;

    @Override
    public String bindCard(CreditBindCardReq req) {
        //卡信息校验
        checkCardInfo(req);
        //用户信息校验
        checkUserInfo(req);

        return cardInfoService.bindCardWithoutCode(BindCardWithoutCodeBo.builder()
                .bankMobile(req.getBankMobile())
                .certificateNo(req.getCertificateNo())
                .cardNo(req.getCardNo())
                .cardType(CardType.CREDIT)
                .userName(req.getUserName())
                .uid(req.getUid())
                .cardChannel(Function.BALANCE_TRANSFER)
                .cardLimit(req.getCardLimit())
                .repayDay(req.getRepayDay())
                .build());
    }

    private void checkUserInfo(CreditBindCardReq req) {
        UserApplyInfoResp userApplyInfo = personasClient.getUserApplyInfoByUid(req.getUid());
        if (userApplyInfo != null && StringUtils.isNotBlank(userApplyInfo.getIdentificationNo())
                && !userApplyInfo.getIdentificationNo().equals(req.getCertificateNo())) {
            throw PEExceptionUtils.newServerException(HBCode.USER_INFO_ERROR);
        }
    }

    private void checkCardInfo(CreditBindCardReq req) {
        //卡号错误
        String cardNo = req.getCardNo();
        if (cardNo.length() < 15 || cardNo.length() > 19) {
            throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_ERROR,"卡号错误");
        }
        //获取card系统卡信息
        CardWrapper cardWrapper = cardClient.getCardByCardNoAndUid(req.getCardNo(),req.getUid(),null);
        if (cardWrapper != null && cardWrapper.getCard() != null) {
            CardVo card = cardWrapper.getCard();
            //卡类型不正确
            if (!StringUtils.equals(CardType.CREDIT.name(), card.getCardType().name())) {
                throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_ERROR,"非信用卡");
            }
            //无效的银行卡
            if (StringUtils.isEmpty(card.getUnipayBankCode())) {
                throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_ERROR,"无效卡");
            }
            if (CollectionUtils.isNotEmpty(cardWrapper.getCard().getFunctions()) && cardWrapper.getCard().getFunctions().contains(Function.BALANCE_TRANSFER)) {
                //已经被绑定
                throw PEExceptionUtils.newServerException(HBCode.CARD_INFO_ERROR,"该卡已绑定");
            }
        }

    }
}
