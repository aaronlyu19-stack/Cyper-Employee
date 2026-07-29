package cn.caijiajia.hbloandeal.service.mainpage.impl.enjoypay;

import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.springframework.stereotype.Service;

/**
 * 有还享花账户
 *
 * @author wangtingting
 */
@Service("hbEnjoyPayAccount")
public class HbEnjoyPayAccountCardService implements IMainPageCardService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getLimit() > 0) {
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String param = "";
        if (bizTypeLimit != null) {
            param = TradeUtils.decimalFormatFromFen(bizTypeLimit.getTotalLimit().getAvailableLimit());
        }
        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, param))
                .url(appCardTemplate.getUrl())
                .imageUrl(appCardTemplate.getImageUrl())
                .build();
    }
}
