package cn.caijiajia.lendengine.service.impl.querycard;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.GrayLevelSwitchConfig;
import cn.caijiajia.lendengine.configuration.MappingLendDebitCardConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendEngineGraySwitchFuncName;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.bgconfplus.BankgatewayConfplusService;
import cn.caijiajia.lendengine.service.querycard.*;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.RPC_CALL_ERROR;

/**
 * @author jiangweifeng
 * @date:
 * @desc: 卡查询实现类
 */
@Slf4j
@Service
public class CardQueryServiceImpl implements ICardQueryService {

    @Autowired
    private Configs configs;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ICardQueryHBCardService cardQueryHBCardService;

    @Autowired
    private IDefaultCardQueryService defaultCardQueryService;

    @Resource
    private BankgatewayConfplusService bankgatewayConfplusService;

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 设置默认卡信息
     *
     * @param hbCards           还呗卡信息
     * @param typeCardDomMap    卡类型对应关系
     */
    private static void setDefaultCard(CardQueryOutput hbCards, Map<CardType, CardDom> typeCardDomMap) {
        if (null == typeCardDomMap) {
            return;
        }

        // 设置默认借记卡
        CardDom defaultDebitCard = typeCardDomMap.get(CardType.DEBIT);
        if (null != defaultDebitCard) {
            for (CardDom debitCard : hbCards.getDebitCards()) {
                if (BankSupportCode.isSupport(debitCard.getBankSupportCode()) &&
                        debitCard.getCardId().equals(defaultDebitCard.getCardId())) {
                    debitCard.setIsDefault(true);
                    break;
                }
            }
        }

        // 设置默认贷记卡
        CardDom defaultCreditCard = typeCardDomMap.get(CardType.CREDIT);
        if (null != defaultCreditCard) {
            for (CardDom creditCard : hbCards.getCreditCards()) {
                if (BankSupportCode.isSupport(creditCard.getBankSupportCode()) &&
                        creditCard.getCardId().equals(defaultCreditCard.getCardId())) {
                    creditCard.setIsDefault(true);
                    break;
                }
            }
        }
    }

    /**
     * CardDom -> CardBo
     *
     * @param hbCards
     * @return
     */
    private static List<CardBo> getCardBoList(CardQueryOutput hbCards) {
        List<CardBo> cardBos = Lists.newArrayList(Collections2.transform(hbCards.getDebitCards(), cardDom -> CardBo.builder()
                .cardType(CardType.DEBIT)
                .bankName(cardDom.getBankName())
                .cardNo(cardDom.getCardNo())
                .build()));
        cardBos.addAll(Lists.newArrayList(Collections2.transform(hbCards.getCreditCards(), cardDom -> CardBo.builder()
                .cardType(CardType.CREDIT)
                .bankName(cardDom.getBankName())
                .cardNo(cardDom.getCardNo())
                .build())));

        return cardBos;
    }

    /**
     * 刷新支持的卡信息
     *
     * @param supportBanks
     * @param hbCards
     */
    private static void refreshSupportCards(List<QuerySupportBankResp.SupportBank> supportBanks, CardQueryOutput hbCards) {
        Map<String, BankSupportCode> debitCardSupportBankMap = Maps.newHashMap();
        Map<String, BankSupportCode> creditCardSupportBankMap = Maps.newHashMap();
        for (QuerySupportBankResp.SupportBank supportBank : supportBanks) {
            if (CardType.DEBIT == supportBank.getCardType()) {
                debitCardSupportBankMap.put(supportBank.getCardNo(),
                        supportBank.getIsSupport() ? BankSupportCode.SUPPORT : BankSupportCode.BANK_GATEWAY_NOT_SUPPORT);
            }
            if (CardType.CREDIT == supportBank.getCardType()) {
                creditCardSupportBankMap.put(supportBank.getCardNo(),
                        supportBank.getIsSupport() ? BankSupportCode.SUPPORT : BankSupportCode.BANK_GATEWAY_NOT_SUPPORT);
            }
        }

        // 只处理原本可用的卡
        for (CardDom debitCard : hbCards.getDebitCards()) {
            if (BankSupportCode.isSupport(debitCard.getBankSupportCode())) {
                debitCard.setBankSupportCode(debitCardSupportBankMap.get(debitCard.getCardNo()));
            }
        }
        for (CardDom creditCard : hbCards.getCreditCards()) {
            if (BankSupportCode.isSupport(creditCard.getBankSupportCode())) {
                creditCard.setBankSupportCode(creditCardSupportBankMap.get(creditCard.getCardNo()));
            }
        }
    }

    /**
     * 返回的所有卡号脱敏处理
     *
     * @param hbCards
     */
    private static void maskAllCardNo(CardQueryOutput hbCards) {
        for (CardDom debitCard : hbCards.getDebitCards()) {
            debitCard.setCardNo(maskCardNo(debitCard.getCardNo()));
        }
        for (CardDom creditCard : hbCards.getCreditCards()) {
            creditCard.setCardNo(maskCardNo(creditCard.getCardNo()));
        }
    }

    /**
     * 卡号脱敏（保留前6后4）
     *
     * @param cardNo
     * @return
     */
    public static String maskCardNo(String cardNo) {
        if (StringUtils.isEmpty(cardNo) || cardNo.length() <= 10) {
            return cardNo;
        }

        return StringUtils.left(cardNo, 6).concat(
                StringUtils.removeStart(
                        StringUtils.leftPad(StringUtils.right(cardNo, 4),
                                cardNo.length(), "*"),
                        "******"));
    }

    @Override
    public CardQueryOutput getBTCardList(CardQueryInput cardQueryInput) {
        // 校验传入的参数
        if ((null == cardQueryInput) || StringUtils.isEmpty(cardQueryInput.getUid())) {
            return null;
        }

        // 获取客户还呗卡信息
        CardQueryOutput hbCards = cardQueryHBCardService.getHBCards(cardQueryInput.getUid());
        if ((null == hbCards) ||
                (CollectionUtils.isEmpty(hbCards.getCreditCards()) &&
                        CollectionUtils.isEmpty(hbCards.getDebitCards()))) { // 没有卡信息
            return null;
        }

        // 过滤并设置BankGateway支持的卡信息
        if (GrayLevelSwitchConfig.isOn(LendEngineGraySwitchFuncName.FILTER_BANKGATEWAY_SUPPORT_CARDS_V2_SWITCH, configs)) {

            filterBankGatewaySupportCards(cardQueryInput.getBizType(), cardQueryInput.getAssetProductId(), cardQueryInput.getAssetBank(), hbCards);
        } else {
            // 老逻辑

            filterBankGatewaySupportCards(cardQueryInput.getAssetBank(), cardQueryInput.getAssetProductId(), hbCards);
        }

        // 获取并设定默认还款卡信息
        setDefaultCard(hbCards, getDefaultCard(cardQueryInput));

        // 卡号脱敏处理
        maskAllCardNo(hbCards);

        return hbCards;
    }

    @Override
    public Map<CardType, CardDom> getDefaultCard(CardQueryInput cardQueryInput) {
        // 校验传入的参数
        if ((null == cardQueryInput) || StringUtils.isEmpty(cardQueryInput.getUid())) {
            return null;
        }

        Map<CardType, CardDom> typeCardDomMap = Maps.newHashMap();
        //资方是否支持设置默认卡卡
        boolean needCallBgwDefaultCard = cardQueryInput.getAssetBank() != null
                && StringUtils.isNotBlank(cardQueryInput.getAssetProductId())
                && isNeedCallBgwDefaultCard(cardQueryInput.getAssetBank().toString(), cardQueryInput.getAssetProductId());
        if (needCallBgwDefaultCard) {
            CardDom defaultDebitCard = defaultCardQueryService.getBankGatewayDefaultDebitCard(
                    cardQueryInput.getUid(),
                    cardQueryInput.getAssetBank().toString(),
                    cardQueryInput.getAssetProductId());
            CardDom defaultCreditCard = defaultCardQueryService.getHBDefaultCard(
                    cardQueryInput, CardType.CREDIT);
            if (null != defaultDebitCard) {
                typeCardDomMap.put(CardType.DEBIT, defaultDebitCard);
            }
            if (null != defaultCreditCard) {
                typeCardDomMap.put(CardType.CREDIT, defaultCreditCard);
            }
        } else {
            typeCardDomMap = defaultCardQueryService.getHBDefaultCards(cardQueryInput);
        }

        return typeCardDomMap;
    }

    @Override
    public CardDom getLendDefaultDebitCard(CardQueryInput cardQueryInput) {
        // 校验传入的参数
        if ((null == cardQueryInput) || StringUtils.isEmpty(cardQueryInput.getUid())) {
            return null;
        }

        CardDom defaultDebitCard = null;
        boolean isOutBank = cardQueryInput.getAssetBank() != null
                && StringUtils.isNotBlank(cardQueryInput.getAssetProductId())
                && isNeedCallBgwDefaultCard(cardQueryInput.getAssetBank().toString(), cardQueryInput.getAssetProductId());
        if (isOutBank) {
            // 在第三方查询默认卡
            defaultDebitCard = defaultCardQueryService.getBankGatewayDefaultDebitCard(
                    cardQueryInput.getUid(),
                    cardQueryInput.getAssetBank().toString(),
                    cardQueryInput.getAssetProductId());
        }

        if (null == defaultDebitCard) { // 第三方未查到,或直接从还呗查默认卡
            // 查询还呗的默认卡
            defaultDebitCard = defaultCardQueryService.getHBDefaultCard(cardQueryInput, CardType.DEBIT);
            if ((null != defaultDebitCard) && isOutBank) {
                // 在第三方没有设置过默认卡，校验还呗的默认卡是否支持

                List<CardBo> cardBos = Lists.newArrayList();
                cardBos.add(CardBo.builder()
                        .cardType(CardType.DEBIT)
                        .bankName(defaultDebitCard.getBankName())
                        .cardNo(defaultDebitCard.getCardNo())
                        .build());
                List<QuerySupportBankResp.SupportBank> supportBanks = getBankGatewaySupportBanks(
                        cardBos, cardQueryInput.getAssetBank());

                // 判断该卡在第三方是否支持
                boolean isSupport = false;
                for (QuerySupportBankResp.SupportBank supportBank : supportBanks) {
                    if (supportBank.getIsSupport()) {
                        isSupport = true;
                        break;
                    }
                }
                defaultDebitCard.setBankSupportCode(isSupport ? BankSupportCode.SUPPORT : BankSupportCode.BANK_GATEWAY_NOT_SUPPORT);
            }
        }

        return defaultDebitCard;
    }

    /**
     * 过滤并设置BankGateway支持的卡信息
     *
     * @param bank
     * @param hbCards
     */
    public void filterBankGatewaySupportCards(BankEnum bank, String assetProductId, CardQueryOutput hbCards) {
        bank = (null == bank) ? BankEnum.SELF : bank;
        if (!isOut(bank, assetProductId)) {
            return;
        }

        // 获取BankGateway支持的卡信息
        List<QuerySupportBankResp.SupportBank> supportBanks = getBankGatewaySupportBanks(
                getCardBoList(hbCards), bank);

        // 刷新支持的卡信息
        refreshSupportCards(supportBanks, hbCards);
    }

    /**
     * 过滤并设置BankGateway支持的卡信息
     * 当业务类型为BT(余额代偿) 且 放款卡只支持储蓄卡时不需要校验资方是否支持信用卡
     *
     * @param bizType
     * @param assetProductId
     * @param bank
     * @param hbCards
     */
    public void filterBankGatewaySupportCards(BizTypeCode bizType, String assetProductId, BankEnum bank, CardQueryOutput hbCards) {

        bank = (null == bank) ? BankEnum.SELF : bank;
        if (!isOut(bank, assetProductId)) {
            return;
        }

        // 获取BankGateway支持的卡信息
        List<QuerySupportBankResp.SupportBank> supportBanks = getBankGatewaySupportBanks(
                getCardBoList(hbCards), bank);

        refreshSupportCards(bizType, assetProductId, supportBanks, hbCards);
    }

    /**
     * 判断是否是走bankgateway
     *
     * @param bank
     * @return
     */
    private boolean isOut(BankEnum bank, String assetProductId) {
        if (bank == null)
            return false;

        Boolean supportCard = bankgatewayConfplusService.supportCards(bank.name(), assetProductId);
        if (supportCard != null) {
            return supportCard;
        }
        return ((configs.getCardCallBankgatewaybanks() != null) &&
                configs.getCardCallBankgatewaybanks().contains(bank.toString()));
    }

    /**
     * 获取BankGateway支持的卡信息
     *
     * @param cardBos
     * @param bank
     * @return
     */
    private List<QuerySupportBankResp.SupportBank> getBankGatewaySupportBanks(List<CardBo> cardBos, BankEnum bank) {
        QuerySupportBankReq querySupportBankReq = QuerySupportBankReq.builder()
                .cardBos(cardBos)
                .bankEnum(bank)
                .build();
        QuerySupportBankResp querySupportBankResp = bankGatewayProxyService.querySupportBank(querySupportBankReq);
        if (null == querySupportBankResp) {
            throw MonitorExceptionUtil.newClientException(RPC_CALL_ERROR, BlockedSenceConstants.LOAN_STEP_TWO_BG_SERVER_ERR);
        }

        return querySupportBankResp.getSupportBanks();
    }

    /**
     * 刷新支持的卡信息
     * 当业务类型为BT(余额代偿) 且 放款卡只支持储蓄卡时不需要校验资方是否支持信用卡
     *
     * @param bizType           业务类型
     * @param assetProductId    资金包id
     * @param supportBanks      支持的资方
     * @param hbCards           还呗卡信息
     */
    private void refreshSupportCards(BizTypeCode bizType, String assetProductId, List<QuerySupportBankResp.SupportBank> supportBanks, CardQueryOutput hbCards) {
        Map<String, BankSupportCode> debitCardSupportBankMap = Maps.newHashMap();
        Map<String, BankSupportCode> creditCardSupportBankMap = Maps.newHashMap();
        for (QuerySupportBankResp.SupportBank supportBank : supportBanks) {
            if (CardType.DEBIT == supportBank.getCardType()) {
                debitCardSupportBankMap.put(supportBank.getCardNo(),
                        supportBank.getIsSupport() ? BankSupportCode.SUPPORT : BankSupportCode.BANK_GATEWAY_NOT_SUPPORT);
            }
            if (CardType.CREDIT == supportBank.getCardType()) {
                creditCardSupportBankMap.put(supportBank.getCardNo(),
                        supportBank.getIsSupport() ? BankSupportCode.SUPPORT : BankSupportCode.BANK_GATEWAY_NOT_SUPPORT);
            }
        }

        // 只处理原本可用的卡
        for (CardDom debitCard : hbCards.getDebitCards()) {
            if (BankSupportCode.isSupport(debitCard.getBankSupportCode())) {
                debitCard.setBankSupportCode(debitCardSupportBankMap.get(debitCard.getCardNo()));
            }
        }

        if (BizTypeCode.isBalanceTransfer(bizType)) {
            // 余额代偿

            MappingLendDebitCardConfig mappingLendDebitCardConfig = configs.getMappingLendDebitCardConfig();
            Map<String, Boolean> lendMappingLendDebitCard = mappingLendDebitCardConfig.getLendMappingLendDebitCard();
            if (!MapUtils.isEmpty(lendMappingLendDebitCard)) {

                Boolean aBoolean = lendMappingLendDebitCard.get(assetProductId);

                if (aBoolean) {
                    // 该资方放款卡只支持储蓄卡

                    return;
                }

            }
        }

        for (CardDom creditCard : hbCards.getCreditCards()) {
            if (BankSupportCode.isSupport(creditCard.getBankSupportCode())) {
                creditCard.setBankSupportCode(creditCardSupportBankMap.get(creditCard.getCardNo()));
            }
        }
    }

    /**
     * 是否需要从bgw查询默认卡
     *
     * @param assetBank      资方
     * @param assetProductId    资金包
     * @return 是否需要从bgw查询默认卡
     */
    private boolean isNeedCallBgwDefaultCard(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetProductId);
        if (lendConfig == null) {
            return false;
        }
        return Boolean.TRUE.equals(lendConfig.getCardConfigModule().getAssetRepayCardConfig());
    }

}
