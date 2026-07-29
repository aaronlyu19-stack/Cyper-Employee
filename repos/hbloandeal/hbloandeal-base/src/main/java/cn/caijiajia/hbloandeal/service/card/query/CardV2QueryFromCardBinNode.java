package cn.caijiajia.hbloandeal.service.card.query;


import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.UserRealInfo;
import cn.caijiajia.hbloandeal.bo.UserApplyInfo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.bo.configs.UserCardListConfig;
import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.UserApplyInfoDelegator;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.hbloandeal.vo.HbCreditCard;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loanproduct.common.constant.AuditStatusEnum;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 从card系统获取用户绑定的储蓄卡和信用卡
 * 审核用户非本人卡不可用
 */
@Service
public class CardV2QueryFromCardBinNode implements ICardQueryNode {

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private CardV2QueryService cardV2QueryService;

    @Autowired
    private UserApplyInfoDelegator userApplyInfoDelegator;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception {
        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        resultBo.setNodeName("CardV2QueryFromCardBinNode");
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        String uid = cardQueryBo.getUid();
        UserApplyInfo userApplyInfo = userApplyInfoDelegator.getUserApplyInfo(uid);
        try {
            //从卡系统查询
            List<CardBriefsResp.CardBrief> cardBriefs = cardV2QueryService.getCardBriefListFromCard(uid, cardQueryBo.getQueryScene());
            List<HbCreditCard> creditCardList = Lists.newArrayList();
            List<HbDebitCard> debitCardList = Lists.newArrayList();
            Map<String, CardView> cardViewSettings = configs.getCardViewSettings();
            UserCardListConfig userCardListConfig = configs.getUserCardListConfig();
            for (CardBriefsResp.CardBrief cardBrief : cardBriefs) {
                // 构建卡列表
                buildCardList(uid, userApplyInfo, userCardListConfig, creditCardList, debitCardList, cardViewSettings, cardBrief);
            }
            //置灰卡排在后面
            sortCardList(creditCardList, debitCardList);

            //获取用户实名信息，判断用户是否实名
            UserRealInfo userRealInfo = customerSdk.getUserRealInfo(uid);
            //设置返回
            UserCardListVo userCardListVo = UserCardListVo.builder()
                    .creditCardList(creditCardList)
                    .debitCardList(debitCardList)
                    .hbCustomerName(getUserName(userApplyInfo, uid))
                    .realUser(Objects.nonNull(userRealInfo))
                    .build();
            DebitCardListVo debitCardListVo = DebitCardListVo.builder()
                    .debitCardList(debitCardList)
                    .build();
            resultBo.setUserCardListVo(userCardListVo);
            resultBo.setDebitCardListVo(debitCardListVo);
            resultBo.setCreditCardList(creditCardList);
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }
        return resultBo;
    }

    /**
     * 构建卡列表
     *
     * @param uid
     * @param userApplyInfo
     * @param userCardListConfig
     * @param creditCardList
     * @param debitCardList
     * @param cardViewSettings
     * @param cardBrief
     */
    private void buildCardList(String uid, UserApplyInfo userApplyInfo, UserCardListConfig userCardListConfig, List<HbCreditCard> creditCardList, List<HbDebitCard> debitCardList, Map<String, CardView> cardViewSettings, CardBriefsResp.CardBrief cardBrief) {
        boolean isAvailable = isAvailable(userApplyInfo, cardBrief);
        // 组装信用卡列表
        if (CardType.CREDIT == cardBrief.getCardType()) {
            // 客户中心sdk迁移
            CardWrapper cardWrapper = customerSdk.getCard(uid, cardBrief.getCardId());
            creditCardList.add(HbCreditCard.builder()
                    .available(isAvailable)
                    .bankCode(cardBrief.getUnipayBankCode())
                    .bankLogo(cardV2QueryService.getBankLogo(cardBrief.getBankName(), cardViewSettings))
                    .bankName(cardBrief.getBankName())
                    .cardId(cardBrief.getCardId())
                    .startColor(cardV2QueryService.getStartColor(cardBrief.getBankName(), cardViewSettings))
                    .endColor(cardV2QueryService.getEndColor(cardBrief.getBankName(), cardViewSettings))
                    .shortCardNo(cardBrief.getCardNo().substring(cardBrief.getCardNo().length() - 4))
                    .cardNo(cardBrief.getCardNo())
                    .msg(isAvailable ? null : userCardListConfig.getNotUsersCreditCardMsg())
                    .isDefault(0)
                    .cardNo(cardBrief.getCardNo())
                    .repaymentDay(cardWrapper.getCard().getRepaymentDay())
                    .build());
        }
        // 组装储蓄卡列表
        if (CardType.DEBIT == cardBrief.getCardType()) {
            debitCardList.add(HbDebitCard.builder()
                    .available(isAvailable)
                    .bankLogo(cardV2QueryService.getBankLogo(cardBrief.getBankName(), cardViewSettings))
                    .bankName(cardBrief.getBankName())
                    .cardId(cardBrief.getCardId())
                    .startColor(cardV2QueryService.getStartColor(cardBrief.getBankName(), cardViewSettings))
                    .endColor(cardV2QueryService.getEndColor(cardBrief.getBankName(), cardViewSettings))
                    .shortCardNo(cardBrief.getCardNo().substring(cardBrief.getCardNo().length() - 4))
                    .msg(isAvailable ? null : userCardListConfig.getNotUsersDebitCardMsg())
                    .cardNo(cardBrief.getCardNo())
                    .isDefault(0)
                    .cardNo(cardBrief.getCardNo())
                    .mobile(StringUtils.isEmpty(cardBrief.getMobile()) ? null : new StringBuffer(cardBrief.getMobile()).replace(3, 7, " **** ").toString())
                    .build());
        }
    }

    /**
     * 判断卡是否可用
     *
     * @param userApplyInfo
     * @param cardBrief
     * @return
     */
    private boolean isAvailable(UserApplyInfo userApplyInfo, CardBriefsResp.CardBrief cardBrief) {
        //审核用户非本人卡不可用
        if (null == userApplyInfo || null == userApplyInfo.getAuditStatus() || AuditStatusEnum.CREATED.toString().equals(userApplyInfo.getAuditStatus())
                || null == userApplyInfo.getIdentificationNo()) {
            return true;
        }
        return userApplyInfo.getIdentificationNo().equalsIgnoreCase(cardBrief.getCertificateNo());
    }

    private void sortCardList(List<HbCreditCard> creditCardList, List<HbDebitCard> debitCardList) {
        Collections.sort(creditCardList, (card1, card2) -> {
            if (card1.getCardId().equals(card2.getCardId())) {
                return 0;
            }
            return card1.isAvailable() ? -1 : 1;
        });
        Collections.sort(debitCardList, (card1, card2) -> {
            if (card1.getCardId().equals(card2.getCardId())) {
                return 0;
            }
            return card1.isAvailable() ? -1 : 1;
        });
    }

    private String getUserName(UserApplyInfo userApplyInfo, String uid) {
        if (null != userApplyInfo && null != userApplyInfo.getName()) {
            return userApplyInfo.getName();
        }
        // todo 查询本地card_info表获取持卡人姓名
        return null;
    }

}
