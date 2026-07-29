package cn.caijiajia.hbloandeal.service.cardtemplate.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.CardTemplateVo;
import cn.caijiajia.hbloandeal.service.cardtemplate.IMainPageCardService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 有cash账户
 *
 * @author wangtingting
 */
@Slf4j
@Service("cashHasAccount")
public class CashHasAccountCardService implements IMainPageCardService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getLimit() >= 0) {
            return true;
        }
        return false;
    }

    @Override
    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card fillCard(CardTemplateVo cardTemplateVo, BizTypeLimit bizTypeLimit) {
        String param = "";
        if (bizTypeLimit != null&&bizTypeLimit.getTotalLimit()!=null&&bizTypeLimit.getTotalLimit().getAvailableLimit()!=null) {
            param = TradeUtils.decimalFormatFromFen(bizTypeLimit.getTotalLimit().getAvailableLimit());
        }
        String uid = ParameterThreadLocal.getUid();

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
