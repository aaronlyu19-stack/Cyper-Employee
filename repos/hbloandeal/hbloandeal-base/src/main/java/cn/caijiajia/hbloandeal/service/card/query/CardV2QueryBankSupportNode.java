package cn.caijiajia.hbloandeal.service.card.query;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReqV2;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.cardengine.feign.proxy.SignDebitCardFeignClientProxy;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.bo.configs.DebitCardListConfig;
import cn.caijiajia.hbloandeal.bo.configs.UserCardListConfig;
import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.constants.BankConstants;
import cn.caijiajia.hbloandeal.delegator.CardEngineFeignClient;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.card.SupportSetDefaultCardService;
import cn.caijiajia.hbloandeal.service.card.defaultDebitCard.DefaultDebitCardService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.vo.HbCreditCard;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Function;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;


/**
 * 查询合作方支持的储蓄卡和信用卡
 * 不支持的卡置灰
 */
@Service
public class CardV2QueryBankSupportNode implements ICardQueryNode {

    @Autowired
    private DefaultDebitCardService defaultDebitCardService;

    @Autowired
    private Configs configs;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private CardEngineFeignClient cardEngineFeignClient;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private SupportSetDefaultCardService supportSetDefaultCardService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;

    @Override
    public CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception {
        CardQueryResultBo resultBo = cardQueryBo.getResultBo();
        resultBo.setNodeName("CardV2QueryBankSupportNode");
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        String bank;
        if (!StringUtils.isEmpty(cardQueryBo.getBank()) && !"null".equals(cardQueryBo.getBank())) {
            bank = cardQueryBo.getBank();
        } else {
            bank = BankConstants.SELF;
        }
        String uid = cardQueryBo.getUid();
        String assetId = cardQueryBo.getAssetId();
        DebitCardListVo debitCardListVo = resultBo.getDebitCardListVo();
        List<HbCreditCard> creditCardList = resultBo.getCreditCardList();
        UserCardListConfig userCardListConfig = configs.getUserCardListConfig();
        if (supportSetDefaultCardService.isOutDefaultCard(bank, assetId)) {
            //合作方是否支持
            List<CardBo> cardBos = Lists.newArrayList(Collections2.transform(debitCardListVo.getDebitCardList(), new Function<HbDebitCard, CardBo>() {
                @Override
                public CardBo apply(HbDebitCard hbDebitCard) {
                    return CardBo.builder()
                            .cardType(CardType.DEBIT)
                            .bankName(hbDebitCard.getBankName())
                            .cardNo(hbDebitCard.getCardNo())
                            .build();
                }
            }));
            cardBos.addAll(Lists.newArrayList(Collections2.transform(creditCardList, new Function<HbCreditCard, CardBo>() {
                @Override
                public CardBo apply(HbCreditCard creditCard) {
                    return CardBo.builder()
                            .cardType(CardType.CREDIT)
                            .bankName(creditCard.getBankName())
                            .cardNo(creditCard.getCardNo())
                            .build();
                }
            })));
            QuerySupportBankReqV2 querySupportBankReq = QuerySupportBankReqV2.builder()
                    .cardBos(cardBos)
                    .bankEnum(bank)
                    .build();
            QuerySupportBankResp querySupportBankResp = bankGatewayProxyService.querySupportBankV2(querySupportBankReq);
            Map<String, Boolean> debitCardSupportBankMap = Maps.newHashMap();
            Map<String, Boolean> creditCardSupportBankMap = Maps.newHashMap();
            for (QuerySupportBankResp.SupportBank supportBank : querySupportBankResp.getSupportBanks()) {
                if (CardType.DEBIT == supportBank.getCardType()) {
                    debitCardSupportBankMap.put(supportBank.getCardNo(), supportBank.getIsSupport());
                }
                if (CardType.CREDIT == supportBank.getCardType()) {
                    creditCardSupportBankMap.put(supportBank.getCardNo(), supportBank.getIsSupport());
                }
            }
            for (HbDebitCard debitCard : debitCardListVo.getDebitCardList()) {
                if (debitCard.isAvailable()) {
                    debitCard.setAvailable(debitCardSupportBankMap.get(debitCard.getCardNo()));
                    if (!debitCard.isAvailable()) {
                        debitCard.setMsg(userCardListConfig.getDebitCardMsg());
                        debitCard.setAssetSupport(false);
                    }
                }
            }
            for (HbCreditCard creditCard : creditCardList) {
                if (creditCard.isAvailable()) {
                    creditCard.setAvailable(creditCardSupportBankMap.get(creditCard.getCardNo()));
                    if (!creditCard.isAvailable()) {
                        creditCard.setMsg(userCardListConfig.getCreditCardMsg());
                    }
                }
            }

            Collections.sort(debitCardListVo.getDebitCardList(), new Comparator<HbDebitCard>() {
                @Override
                public int compare(HbDebitCard card1, HbDebitCard card2) {
                    if (card1.getCardId().equals(card2.getCardId())) {
                        return 0;
                    }
                    return card1.isAvailable() ? -1 : 1;
                }
            });
            Collections.sort(creditCardList, new Comparator<HbCreditCard>() {
                @Override
                public int compare(HbCreditCard card1, HbCreditCard card2) {
                    if (card1.getCardId().equals(card2.getCardId())) {
                        return 0;
                    }
                    return card1.isAvailable() ? -1 : 1;
                }
            });
        }
        //默认还款卡
        DefaultDebitCardInfo defaultDebitCardInfo = null;
        if (BizTypeCode.isEnjoyPay(cardQueryBo.getProductType())) {

            DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
            req.setSystemNo(SystemNoCode.HB);
            req.setBizType(BizTypeCode.ENJOY_PAY);
            req.setRequestSource("loanproduct");
            req.setUid(uid);
            DefaultDebitCardResp defaultDebitCardResp;
            if (switchConfigService.cardenegineOfflineSwitch()) {
                Map params = JSON.parseObject(JSON.toJSONString(req), Map.class);
                defaultDebitCardResp = signDebitCardFeignClient.fetchDefaultDebitCard(params);
            } else {
                defaultDebitCardResp = cardEngineFeignClient.fetchDefaultDebitCard(req);
            }
            if (null != defaultDebitCardResp) {
                defaultDebitCardInfo = new DefaultDebitCardInfo();
                defaultDebitCardInfo.setCardId(defaultDebitCardResp.getCardId());
            }
        } else {
            defaultDebitCardInfo = getDefaultDebitCardInfo(uid, bank, assetId);
        }

        if (null != defaultDebitCardInfo) {
            for (HbDebitCard debitCard : debitCardListVo.getDebitCardList()) {
                if (defaultDebitCardInfo.getCardId().equals(debitCard.getCardId())) {
                    debitCard.setIsDefault(1);
                }
            }
        }
        //其他信息
        DebitCardListConfig debitCardListConfig = configs.getDebitCardListConfig();
        if (null != debitCardListConfig && debitCardListConfig.getContractInfo().containsKey(bank)) {
            debitCardListVo.setContractHint(debitCardListConfig.getContractInfo().get(bank).getContractHint());
            debitCardListVo.setContractName(debitCardListConfig.getContractInfo().get(bank).getContractName());
        }
        if (BizTypeCode.isEnjoyPay(cardQueryBo.getProductType())) {
            debitCardListVo.setInstitutionName(userCardListConfig.getEnjoyPayInstitutionName());
        } else {
            if (supportSetDefaultCardService.isOutDefaultCard(bank, assetId)) {
                String bankName = assetBankConfigService.getBankName(bank);
                debitCardListVo.setInstitutionName(bankName);
            } else {
                debitCardListVo.setInstitutionName(userCardListConfig.getHbInstitutionName());
            }
        }
        disableNotSupportCard(cardQueryBo, debitCardListVo.getDebitCardList(), creditCardList);
        resultBo.setDebitCardListVo(debitCardListVo);
        resultBo.setCreditCardList(creditCardList);

        return resultBo;
    }

    private DefaultDebitCardInfo getDefaultDebitCardInfo(String uid, String bank, String assetId) {
        DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo = DefaultDebitCardInfoQueryBo.builder()
                .uid(uid)
                .assetId(assetId)
                .bank(bank)
                .build();
        return defaultDebitCardService.queryDefaultDebitCard(defaultDebitCardInfoQueryBo);
    }

    /**
     * 处理不支持的card
     */
    private void disableNotSupportCard(CardQueryBo cardQueryBo, List<HbDebitCard> hbDebitCards, List<HbCreditCard> hbCreditCards) {
        if (assetBankConfigService.lightAssetBank(cardQueryBo.getAssetId())) {
            Boolean inDisplayConf = configs.getBankEntranceMappingV2().stream().anyMatch(displayDefaultCardBo -> cardQueryBo.getAssetId().equalsIgnoreCase(displayDefaultCardBo.getAssetProductId()));
            if (Boolean.TRUE.equals(inDisplayConf)) {
                //公共轻资产筛选
                Map<String, List<String>> commonSupportBankMap = configs.getFundcoreCardSupportBanks();
                if (CollectionUtils.isNotEmpty(commonSupportBankMap.get(cardQueryBo.getBank()))) {
                    dealBankMap(commonSupportBankMap.get(cardQueryBo.getBank()), hbDebitCards, hbCreditCards);
                }
                //马上轻资产筛选
                if ("MSXF".equals(cardQueryBo.getBank())) {
                    List<String> msSupportBanks = configs.getMsxfdockingCardSupportanks();
                    if (CollectionUtils.isNotEmpty(msSupportBanks)) {
                        dealBankMap(msSupportBanks, hbDebitCards, hbCreditCards);
                    }
                }
                //万达轻资产筛选
                if ("WANDA".equals(cardQueryBo.getBank())) {
                    List<String> wdSupportBanks = configs.getWandadockingCardSupportBanks();
                    if (CollectionUtils.isNotEmpty(wdSupportBanks)) {
                        dealBankMap(wdSupportBanks, hbDebitCards, hbCreditCards);
                    }
                }
            }
        }

    }

    /**
     * 根据银行过滤处理卡
     *
     * @param supportBanks
     * @param hbDebitCards
     * @param hbCreditCards
     */
    private void dealBankMap(List<String> supportBanks, List<HbDebitCard> hbDebitCards, List<HbCreditCard> hbCreditCards) {
        for (HbDebitCard hbDebitCard : hbDebitCards) {
            if (!supportBanks.contains(hbDebitCard.getBankName())) {
                hbDebitCard.setAvailable(false);
            }
        }

        for (HbCreditCard hbCreditCard : hbCreditCards) {
            if (!supportBanks.contains(hbCreditCard.getBankName())) {
                hbCreditCard.setAvailable(false);
            }
        }

    }


}
