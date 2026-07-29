package cn.caijiajia.hbloandeal.service.cardtemplate.impl;

import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.CardTemplateVo;
import cn.caijiajia.hbloandeal.service.cardtemplate.IMainPageCardService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 有BT账户
 *
 * @author wangtingting
 */
@Slf4j
@Service("btHasAccount")
public class BtHasAccountCardService implements IMainPageCardService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";


    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        return bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getLimit() >= 0;
    }

    @Override
    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card fillCard(CardTemplateVo cardTemplateVo, BizTypeLimit bizTypeLimit) {
        String param = "";
        if (bizTypeLimit != null&&bizTypeLimit.getTotalLimit()!=null&&bizTypeLimit.getTotalLimit().getAvailableLimit()!=null) {
            param = TradeUtils.decimalFormatFromFen(bizTypeLimit.getTotalLimit().getAvailableLimit());
        }
        return EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card.builder()
                .title(cardTemplateVo.getPrimaryInfo())
                .desc(cardTemplateVo.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, param))
                .actionUrl(cardTemplateVo.getUrl())
                .logoUrl(cardTemplateVo.getImageUrl())
                .backgroundColor(cardTemplateVo.getBackgroundColor())
                .borderColor(cardTemplateVo.getBorderColor())
                .build();
    }
}
