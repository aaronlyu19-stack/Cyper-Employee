package cn.caijiajia.hbloandeal.service.card.query;


import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;
import cn.caijiajia.hbloandeal.bo.card.CardView;
import cn.caijiajia.hbloandeal.common.constant.HbloandealConstants;
import cn.caijiajia.hbloandeal.service.CustomerSdkSupportService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * Created by chencheng on 2018/3/19.
 */
@Slf4j
@Service
public class CardV2QueryService {

    @Autowired
    private CardQueryService cardQueryService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Resource
    private CustomerSdkSupportService customerSdk;

    private static final String DEFAULT = "default";


    public CardQueryResultBo queryCardList(String uid, String key, String bank, String assetId, String productType, String queryScene) throws Exception {
        CardQueryBo cardQueryBo = CardQueryBo.builder()
                .uid(uid)
                .bank(bank)
                .assetId(assetId)
                .resultBo(new CardQueryResultBo())
                .productType(productType)
                .queryScene(queryScene)
                .build();
        return cardQueryService.queryCard(cardQueryBo, key);
    }

    public CardQueryResultBo queryUserCardList(String uid, String key) throws Exception {

        CardQueryBo cardQueryBo = CardQueryBo.builder()
                .uid(uid)
                .resultBo(new CardQueryResultBo())
                .build();
        return cardQueryService.queryCard(cardQueryBo, key);
    }

    public String getBankLogo(String bankName, Map<String, CardView> cardViewSettings) {
        try {
            if (null == cardViewSettings.get(bankName)) {
                return cardViewSettings.get(DEFAULT).getLogo();
            }
            return cardViewSettings.get(bankName).getLogo();
        } catch (Exception e) {
            log.error("读取BankLogo异常", e);
            return cardViewSettings.get(DEFAULT).getLogo();
        }
    }

    public String getStartColor(String bankName, Map<String, CardView> cardViewSettings) {
        try {
            if (null == cardViewSettings.get(bankName)) {
                return cardViewSettings.get(DEFAULT).getStartColor();
            }
            return cardViewSettings.get(bankName).getStartColor();
        } catch (Exception e) {
            log.error("读取StartColor异常", e);
            return cardViewSettings.get(DEFAULT).getStartColor();
        }
    }

    public String getEndColor(String bankName, Map<String, CardView> cardViewSettings) {
        try {
            if (null == cardViewSettings.get(bankName)) {
                return cardViewSettings.get(DEFAULT).getEndColor();
            }
            return cardViewSettings.get(bankName).getEndColor();
        } catch (Exception e) {
            log.error("读取EndColor异常", e);
            return cardViewSettings.get(DEFAULT).getEndColor();
        }
    }


    /**
     * 从卡系统查询用户已绑定的还呗储蓄卡和信用卡
     * 没有卡时返回空列表
     *
     * @param uid
     * @return
     */
    public List<CardBriefsResp.CardBrief> getCardBriefListFromCard(String uid, String queryScene) {
        // 客户中心sdk迁移
        CardBriefsResp cardBriefsResp = customerSdk.getCardBriefs(uid);
        List<CardBriefsResp.CardBrief> cardBriefs = Lists.newArrayList();
        if (null != cardBriefsResp && !CollectionUtils.isEmpty(cardBriefsResp.getCardBriefs())) {
            for (CardBriefsResp.CardBrief cardBrief : cardBriefsResp.getCardBriefs()) {
                if (cardBrief.isPrebound()) {
                    cardBriefs.add(cardBrief);
                } else {
                    if (null != cardBrief.getFunctions() && cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER)) {
                        cardBriefs.add(cardBrief);
                    }
                    boolean apiRepayCard = switchConfigService.apiRepayCardListHotFix()
                            && HbloandealConstants.CARD_QUEYR_REPAY.equals(queryScene)
                            && !CollectionUtils.isEmpty(cardBrief.getFunctions())
                            && !cardBrief.getFunctions().contains(Function.BALANCE_TRANSFER);
                    if (apiRepayCard) {
                        cardBriefs.add(cardBrief);
                    }
                }
            }
        }
        return cardBriefs;
    }

}
