package cn.caijiajia.lendengine.service.impl.querycard;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.querycard.CardQueryOutput;
import cn.caijiajia.lendengine.service.querycard.ICardQueryHBCardService;
import cn.caijiajia.loanutil.enums.AuditStatus;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.LinkedList;
import java.util.List;

/**
 * @author jiangweifeng
 * @date:
 * @desc: 从还呗卡系统查询卡信息实现类
 * (目前仅仅返回余额代偿相关卡)
 */
@Slf4j
@Service
public class CardQueryHBCardServiceImpl implements ICardQueryHBCardService {

    @Autowired
    private SafetyRpc safetyRpc;

    @Autowired
    private CardFeignClient cardRpc;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    /**
     * 过滤用户还呗储蓄卡和信用卡(余额代偿业务)
     *
     * @param customerInfo input
     * @param cardBriefs   input
     * @param debitCards   output
     * @param creditCards  output
     */
    private static void getHBCard(UserInfo customerInfo, List<CardBriefsResp.CardBrief> cardBriefs,
                                  LinkedList<CardDom> debitCards, LinkedList<CardDom> creditCards) {
        if (CollectionUtils.isEmpty(cardBriefs)) {
            return;
        }

        for (CardBriefsResp.CardBrief cardBrief : cardBriefs) {
            if ((cardBrief.isPrebound()) || // 预借款绑的卡
                    ((null != cardBrief.getFunctions()) && cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER))) {// 余额代偿业务
                boolean isAvailable = isAvailable(customerInfo, cardBrief);
                CardDom cardDom = CardDom.builder()
                        .bankSupportCode(isAvailable ? BankSupportCode.SUPPORT : BankSupportCode.NON_PERSONAL_CARD)
                        .cardType(cardBrief.getCardType())
                        .bankCode(cardBrief.getUnipayBankCode())
                        .bankName(cardBrief.getBankName())
                        .cardId(cardBrief.getCardId())
                        .shortCardNo(cardBrief.getCardNo().substring(cardBrief.getCardNo().length() - 4, cardBrief.getCardNo().length()))
                        .cardNo(cardBrief.getCardNo())
                        .isDefault(false)
                        .createdAt(cardBrief.getCreatedAt())
                        .updatedAt(cardBrief.getUpdatedAt())
                        .build();

                // 过滤非本人卡或置灰卡
                if (CardType.CREDIT == cardBrief.getCardType()) {   // 贷记卡
                    if (isAvailable) {
                        creditCards.addFirst(cardDom);
                    } else {
                        creditCards.addLast(cardDom);   // 置灰卡排在后面
                    }
                } else if (CardType.DEBIT == cardBrief.getCardType()) { // 借记卡
                    if (isAvailable) {
                        debitCards.addFirst(cardDom);
                    } else {
                        debitCards.addLast(cardDom);    // 置灰卡排在后面
                    }
                }
            }
        }
    }

    /**
     * 过滤非本人卡
     *
     * @param customerInfo
     * @param cardBrief
     * @return
     */
    private static boolean isAvailable(UserInfo customerInfo, CardBriefsResp.CardBrief cardBrief) {
        // 审核用户非本人卡不可用
        if ((null == customerInfo.getAuditStatus()) ||
                (null == customerInfo.getIdentificationNo()) ||
                AuditStatus.CREATED.toString().equals(customerInfo.getAuditStatus())) {
            return true;
        }

        return customerInfo.getIdentificationNo().equals(cardBrief.getCertificateNo());
    }

    @Override
    public CardQueryOutput getHBCards(String uid) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }

        // 获取客户信息
        UserInfo customerInfo = safetyRpc.getUserFromUserLoan(uid, LendStepEnum.loan_step_two);

        // 获取客户还呗卡信息
        LinkedList<CardDom> debitCards = Lists.newLinkedList();
        LinkedList<CardDom> creditCards = Lists.newLinkedList();
        getHBCard(customerInfo, getCustomerCardsFromCard(uid), debitCards, creditCards);

        return CardQueryOutput.builder()
                .creditCards(creditCards)
                .debitCards(debitCards)
                .build();
    }

    /**
     * 从卡系统查询用户已绑定的还呗储蓄卡和信用卡
     * 没有卡时返回空列表
     *
     * @param uid
     * @return
     */
    private List<CardBriefsResp.CardBrief> getCustomerCardsFromCard(String uid) {
        // 从卡系统获取卡信息
        CardBriefsResp cardBriefsResp;

        if (GrayUtil.inGray(uid)) {
            cardBriefsResp = customerCardFeignClientProxy.getCardBriefs(uid);
        } else {
            cardBriefsResp = cardRpc.getCardBriefs(uid);
        }
        if (null == cardBriefsResp) {
            return null;
        }

        return cardBriefsResp.getCardBriefs();
    }

}
