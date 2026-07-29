package cn.caijiajia.hbloandeal.service.card.defaultDebitCard;

import cn.caijiajia.bankgateway.common.bo.CardBo;
import cn.caijiajia.bankgateway.common.bo.DefaultCardInfo;
import cn.caijiajia.bankgateway.common.bo.GetDefaultCard;
import cn.caijiajia.bankgateway.common.constant.CardInfo;
import cn.caijiajia.bankgateway.common.constant.QueryType;
import cn.caijiajia.bankgateway.common.req.QuerySupportBankReq;
import cn.caijiajia.bankgateway.common.resp.QuerySupportBankResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfo;
import cn.caijiajia.hbloandeal.bo.card.DefaultDebitCardInfoQueryBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 外部系统的默认卡 -- 轻资产外部资方系统里的默认卡 -- bankGatewayProxyService走docking去查
 *
 * @author chencheng
 * @date 2018/3/19
 */
@Slf4j
@Service
public class OutDefaultDebitCardImpl extends AbstractDefaultDebitCard {

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private Configs configs;

    @Resource
    private CustomerSdkSupportService customerSdk;

    @Override
    public DefaultDebitCardInfo queryDefaultDebitCard(DefaultDebitCardInfoQueryBo defaultDebitCardInfoQueryBo) {

        defaultDebitCardInfoQueryBo.setOuterAsset(true);
        log.info("去外部系统查询默认卡开始：defaultDebitCardInfoQueryBo{}", JSONObject.toJSONString(defaultDebitCardInfoQueryBo));
        GetDefaultCard getDefaultCard = GetDefaultCard.builder()
                .uid(defaultDebitCardInfoQueryBo.getUid())
                .bank(defaultDebitCardInfoQueryBo.getBank())
                .assetId(defaultDebitCardInfoQueryBo.getAssetId())
                .queryType(QueryType.REPAY)
                .build();
        try {
            DefaultCardInfo defaultCardInfo = bankGatewayProxyService.getDefalutCard(getDefaultCard);
            if (defaultCardInfo != null && defaultCardInfo.getCardInfoList() != null && !defaultCardInfo.getCardInfoList().isEmpty()) {
                CardInfo defaultCard = defaultCardInfo.getCardInfoList().get(0);
                String cardNo = defaultCard.getCardNo();
                String cardNo4Last = getCardInfo(cardNo);
                String bankName = defaultCard.getCardBank();
                String uid = StringUtil.isNullOrEmpty(defaultDebitCardInfoQueryBo.getUid())
                        ? ParameterThreadLocal.getUid() : defaultDebitCardInfoQueryBo.getUid();
                // 客户中心sdk迁移
                CardWrapper cardWrapper = customerSdk.getCardByCardNo(uid, cardNo);
                if (cardWrapper != null && cardWrapper.getCard() != null) {
                    String cardId = cardWrapper.getCard().getCardId();
                    DefaultDebitCardInfo defaultDebitCardInfo = new DefaultDebitCardInfo();
                    defaultDebitCardInfo.setBankName(bankName);
                    defaultDebitCardInfo.setCardNo(cardNo);
                    defaultDebitCardInfo.setCardId(cardId);
                    defaultDebitCardInfo.setShortCardNo(getCardNoLast4(cardNo));
                    defaultDebitCardInfo.setDebitCardName(bankName + cardNo4Last);
                    defaultDebitCardInfo.setDebitCardLogo(queryBankUrl(bankName));
                    defaultDebitCardInfo.setAssetDefaultCard(true);
                    return defaultDebitCardInfo;
                }
            }
        } catch (Exception e) {
            log.warn("uid :{} get OutDefaultDebitCardImpl have error {}", defaultDebitCardInfoQueryBo.getUid(), e.getMessage());
        }

        return null;
    }

    public boolean isSupport(String cardNo, String bankName, CardType cardType, String bank) {
        // 如果资方不合作了则返回false
        List<String> notCooperationAssetBanks = configs.getNotCooperationAssetBanks();
        if (notCooperationAssetBanks.contains(bank)) {
            return false;
        }
        List<CardBo> debitCardList = Lists.newArrayList();
        CardBo cardBo = CardBo.builder()
                .cardNo(cardNo).bankName(bankName).cardType(cardType)
                .build();
        debitCardList.add(cardBo);
        QuerySupportBankReq querySupportBankReq = QuerySupportBankReq.builder().bankEnum(BankEnum.valueOf(bank)).cardBos(debitCardList).build();
        QuerySupportBankResp debitSupport = bankGatewayProxyService.querySupportBank(querySupportBankReq);
        if (debitSupport != null) {
            for (QuerySupportBankResp.SupportBank supportBank : debitSupport.getSupportBanks()) {
                if (Boolean.TRUE.equals(supportBank.getIsSupport())) {
                    return true;
                }
            }
        }
        return false;
    }
}
