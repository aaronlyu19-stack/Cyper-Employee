package cn.caijiajia.accountingoperation.service.impl.querycard;

import cn.caijiajia.accountingoperation.common.bo.DefaultDebitCardBo;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardInput;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;
import cn.caijiajia.accountingoperation.common.constants.Constants;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.service.CardCommonService;
import cn.caijiajia.accountingoperation.service.ManualDeductionRpcService;
import cn.caijiajia.accountingoperation.service.querycard.AoCardQueryHBCardService;
import cn.caijiajia.accountingoperation.service.querycard.AoCardService;
import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 卡服务
 *
 * @author GengZhuozhuo
 * @date 2019-04-23
 */
@Service
@Slf4j
public class AoCardServiceImpl implements AoCardService {

    @Autowired
    private AoCardQueryHBCardService aoCardQueryHBCardService;

    @Autowired
    private Configs configs;

    @Autowired
    private ManualDeductionRpcService manualDeductionRpcService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private CardCommonService cardCommonService;

    @Override
    public List<QueryCardOut> getAllDebitCard(QueryCardInput cardQueryInput) {

        // 入参校验
        if (cardQueryInput == null || StringUtils.isBlank(cardQueryInput.getUid())) {
            return null;
        }
        // 从还呗卡系统查询卡信息
        List<QueryCardOut> allDebitCards = aoCardQueryHBCardService.getAllDebitCards(cardQueryInput.getUid(), cardQueryInput.getChannel());
        if (allDebitCards == null || CollectionUtils.isEmpty(allDebitCards)) {
            // 没有借记卡信息
            log.info("从还呗卡系统查询卡信息, 没有借记卡信息");
            return null;
        }

        // 过滤并设置BankGateway支持的卡信息
        List<QueryCardOut> supportCards = filterBankGatewaySupportCards(cardQueryInput.getAssetBank(), allDebitCards);

        // 获取并设定默认还款卡信息
        if(configs.getManualDeductConfigBo().isGrayDefaultCard()){
            setDefaultCard(supportCards, cardCommonService.getDefaultDebitCardV2(cardQueryInput.getUid(), cardQueryInput.getBusinessType(), null, cardQueryInput.getChannel()));
        }else {
            setDefaultCard(supportCards, manualDeductionRpcService.getFundsDebitCardResp(cardQueryInput.getUid(), cardQueryInput.getAssetBank().name(), cardQueryInput.getChannel()));
        }

        // 卡号脱敏处理
        maskAllCardNo(supportCards);

        return supportCards;
    }

    /**
     * 过滤并设置BankGateway支持的卡信息
     *
     * @param bank
     * @param debitHBCards
     */
    private List<QueryCardOut> filterBankGatewaySupportCards(BankEnum bank, List<QueryCardOut> debitHBCards) {

        bank = (null == bank) ? BankEnum.SELF : bank;
        if (!isOut(bank)) {
            log.info("不走bankgateway");
            return debitHBCards;
        }

        // 获取BankGateway支持的卡信息
        List<QuerySupportBankResp.SupportBank> supportBanks = getBankGatewaySupportBanks(
                getCardBoList(debitHBCards), bank);

        // 过滤出资方支持的卡
        return filterSupportCards(supportBanks, debitHBCards);

    }

    /**
     * 判断是否是走bankgateway
     *
     * @param bank
     * @return
     */
    private boolean isOut(BankEnum bank) {
        if (bank == null)
            return false;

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
            log.error("call querySupportBank from bankGatewayProxyService failed.");

            throw new CjjClientException(5002, Constants.Error.Client.CHECK_CARD_INFO);
        }

        return querySupportBankResp.getSupportBanks();
    }

    /**
     * QueryCardOut -> CardBo
     *
     * @param debitHBCards
     * @return
     */
    private static List<CardBo> getCardBoList(List<QueryCardOut> debitHBCards) {
        List<CardBo> cardBos = Lists.newArrayList(Collections2.transform(debitHBCards,
                (QueryCardOut cardOut) -> CardBo.builder()
                        .cardType(CardType.DEBIT)
                        .bankName(cardOut.getBankName())
                        .cardNo(cardOut.getCardNo())
                        .build()
        ));

        return cardBos;
    }

    /**
     * 过滤出支持的卡
     *
     * @param supportBanks
     * @param debitHBCards
     */
    private static List<QueryCardOut> filterSupportCards(List<QuerySupportBankResp.SupportBank> supportBanks, List<QueryCardOut> debitHBCards) {

        // 支持的卡号
        List<String> supportCardNos = supportBanks.stream()
                .filter(QuerySupportBankResp.SupportBank::getIsSupport)
                .map(QuerySupportBankResp.SupportBank::getCardNo)
                .collect(Collectors.toList());

        return debitHBCards.stream()
                .filter(cardOut -> {
                    // 支持的卡
                    return supportCardNos.contains(cardOut.getCardNo());

                })
                .collect(Collectors.toList());

    }

    /**
     * 设置默认卡信息
     *
     * @param cards
     * @param defaultDebitCardResp
     */
    private static void setDefaultCard(List<QueryCardOut> cards, DefaultDebitCardResp defaultDebitCardResp) {
        if (null == defaultDebitCardResp) {
            return;
        }

        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).getCardNo().equals(defaultDebitCardResp.getCardNo())) {
                // 设置默认卡

                cards.get(i).setIsDefault(true);

                if (i != 0) {
                    // 将默认卡放在首位

                    QueryCardOut cardTmp = cards.get(0);
                    cards.set(0, cards.get(i));
                    cards.set(i, cardTmp);
                }
            }
        }

    }

    /**
     * 设置默认卡信息
     *
     * @param cards
     * @param debitCardBo
     */
    private static void setDefaultCard(List<QueryCardOut> cards, DefaultDebitCardBo debitCardBo) {
        if (null == debitCardBo) {
            return;
        }

        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i).getCardNo().equals(debitCardBo.getCardNo())) {
                // 设置默认卡

                cards.get(i).setIsDefault(true);

                if (i != 0) {
                    // 将默认卡放在首位

                    QueryCardOut cardTmp = cards.get(0);
                    cards.set(0, cards.get(i));
                    cards.set(i, cardTmp);
                }
            }
        }

    }

    /**
     * 返回的所有卡号脱敏处理
     *
     * @param cards
     */
    private static void maskAllCardNo(List<QueryCardOut> cards) {
        for (QueryCardOut debitCard : cards) {
            debitCard.setCardNo(maskCardNo(debitCard.getCardNo()));
        }

    }

    /**
     * 卡号脱敏（保留前6后4）
     *
     * @param cardNo
     * @return
     */
    public static String maskCardNo(String cardNo) {
        if (org.apache.commons.lang.StringUtils.isEmpty(cardNo) || cardNo.length() <= 10) {
            return cardNo;
        }
        // 卡号，展示后四位
        return StringUtils.leftPad(StringUtils.right(cardNo, 4), StringUtils.length(cardNo), "*");
//        return org.apache.commons.lang.StringUtils.left(cardNo, 6).concat(
//                org.apache.commons.lang.StringUtils.removeStart(
//                        org.apache.commons.lang.StringUtils.leftPad(org.apache.commons.lang.StringUtils.right(cardNo, 4),
//                                org.apache.commons.lang.StringUtils.length(cardNo), "*"),
//                        "******"));
    }
}
