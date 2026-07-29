package cn.caijiajia.lendengine.service.impl.querycard;

import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;
import cn.caijiajia.bankgateway.common.constant.CardInfo;
import cn.caijiajia.bankgateway.common.constant.QueryType;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.DefaultCustomerCardFeignClient;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.querycard.CardQueryInput;
import cn.caijiajia.lendengine.service.querycard.IDefaultCardQueryService;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author jiangweifeng
 * @date:
 * @desc: 默认卡查询接口类
 */
@Slf4j
@Service
public class DefaultCardQueryServiceImpl implements IDefaultCardQueryService {

    @Autowired
    private LoanWrapperService loanWrapperService;

    @Autowired
    private CardFeignClient cardRpc;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Autowired
    private LendengineFunctions lendengineFunctions;

    @Autowired
    private DefaultCustomerCardFeignClient defaultCustomerCardFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    /**
     * 获取卡号后4位
     *
     * @param cardNo
     * @return
     */
    public static String getCardNoLast4(String cardNo) {
        int length = cardNo.length();
        return cardNo.substring(length > 4 ? length - 4 : 0);
    }

    @Override
    public CardDom getHBDefaultCard(CardQueryInput cardQueryInput, CardType cardType) {
        Map<CardType, CardDom> typeCardDomMap = getHBDefaultCards(cardQueryInput);
        return CollectionUtils.isEmpty(typeCardDomMap) ? null : typeCardDomMap.get(cardType);
    }

    @Override
    public DefaultDebitCardResp safetyFetchDefaultCard(DefaultDebitCardQueryReq req) {
        DefaultDebitCardResp resp = fetchDefaultCard(req);
        if (resp == null) {
            throw ExceptionUtils.newClientException(ErrorRspCode.DEBIT_CARD_NOT_BOUND);
        }
        return resp;
    }

    public DefaultDebitCardResp fetchDefaultCard(DefaultDebitCardQueryReq req) {
        return signDebitCardFeignClient.fetchDefaultDebitCard(ConvertUtils.beanToMapIgnoreNullValue(req));
    }

    @Override
    public Map<CardType, CardDom> getHBDefaultCards(CardQueryInput cardQueryInput) {

        List<String> cardIds = Lists.newArrayList();
        //通过cardEngine获取默认还款卡
        DefaultDebitCardQueryReq defaultDebitCardQueryReq = new DefaultDebitCardQueryReq();
        // 体验金兼容，待上线后改为直调pe
        if (cn.caijiajia.lendengine.constant.BizTypeCode.TRIAL_FUND.equals(cardQueryInput.getBizType())) {
            defaultDebitCardQueryReq.setBizType(BizTypeCode.CASH);
        } else {
            defaultDebitCardQueryReq.setBizType(BizTypeCode.valueOf(cardQueryInput.getBizType().name()));
        }
        defaultDebitCardQueryReq.setSystemNo(lendengineFunctions.mappingSystemNo(cardQueryInput.getLendSource()));
        defaultDebitCardQueryReq.setAssetBank(cardQueryInput.getAssetBank());
        defaultDebitCardQueryReq.setAssetProductId(cardQueryInput.getAssetProductId());
        defaultDebitCardQueryReq.setUid(cardQueryInput.getUid());
        defaultDebitCardQueryReq.setRequestSource(LendSourceService.transferToAlias(cardQueryInput.getLendSource()));

        DefaultDebitCardResp defaultDebitCardResp = signDebitCardFeignClient.fetchDefaultDebitCard(ConvertUtils.beanToMapIgnoreNullValue(defaultDebitCardQueryReq));
        if (defaultDebitCardResp == null) {
            return null;
        }
        // 默认借记卡
        if (defaultDebitCardResp != null && !StringUtils.isEmpty(defaultDebitCardResp.getCardId())) {
            cardIds.add(defaultDebitCardResp.getCardId());
        }
        if (CollectionUtils.isEmpty(cardIds)) {
            return null;
        }

        // 获取卡信息
        CardIdsForm cardIdsForm = new CardIdsForm();
        cardIdsForm.setCardIds(cardIds);
        CardsWrapper cardsWrapper;
        if (GrayUtil.inGray(cardQueryInput.getUid())) {
            cardsWrapper = customerCardFeignClientProxy.getCardByCardIds(cardQueryInput.getUid(), cardIds);
        } else {
            cardsWrapper = cardRpc.getCardsByCardIds(cardIdsForm);
        }
        if ((null == cardsWrapper) || CollectionUtils.isEmpty(cardsWrapper.getCards())) {
            return null;
        }

        Map<CardType, CardDom> typeCardDomMap = Maps.newHashMap();
        for (CardVo cardVo : cardsWrapper.getCards()) {
            typeCardDomMap.put(cardVo.getCardType(),
                    CardDom.builder()
                            .bankSupportCode(BankSupportCode.SUPPORT)
                            .cardType(cardVo.getCardType())
                            .bankCode(cardVo.getUnipayBankCode())
                            .bankName(cardVo.getBankName())
                            .cardId(cardVo.getCardId())
                            .shortCardNo(getCardNoLast4(cardVo.getCardNo()))
                            .cardNo(cardVo.getCardNo())
                            .isDefault(true)
                            .build());
        }

        return typeCardDomMap;
    }

    @Override
    public CardDom getBankGatewayDefaultDebitCard(String uid, String assetBank, String assetProductId) {
        GetDefaultCard getDefaultCard = GetDefaultCard.builder()
                .uid(uid)
                .bank(assetBank)
                .assetId(assetProductId)
                .queryType(QueryType.REPAY)
                .build();
        // 从bankgateway获取默认卡信息
        DefaultCardInfo defaultCardInfo = bankGatewayProxyService.getDefalutCard(getDefaultCard);
        if ((null == defaultCardInfo) || CollectionUtils.isEmpty(defaultCardInfo.getCardInfoList())) {
            return null;
        }

        CardInfo defaultCard = defaultCardInfo.getCardInfoList().get(0);
        CardWrapper cardWrapper;
        if (GrayUtil.inGray(uid)) {
            cardWrapper = customerCardFeignClientProxy.getCardByCardNo(defaultCard.getCardNo(), uid, false, false);
        } else {
            cardWrapper = cardRpc.getCardByCardNo(defaultCard.getCardNo(), null, false);
        }

        if ((null == cardWrapper) || (null == cardWrapper.getCard())) {
            return null;
        }

        String cardId = cardWrapper.getCard().getCardId();
        String bankCode = cardWrapper.getCard().getUnipayBankCode();
        return CardDom.builder()
                .bankSupportCode(BankSupportCode.SUPPORT)
                .cardType(defaultCard.getCardType())
                .bankCode(bankCode)
                .bankName(defaultCard.getCardBank())
                .cardId(cardId)
                .shortCardNo(getCardNoLast4(defaultCard.getCardNo()))
                .cardNo(defaultCard.getCardNo())
                .isDefault(true)
                .build();
    }

}
