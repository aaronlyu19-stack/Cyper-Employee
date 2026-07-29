package cn.caijiajia.hbloandeal.service.mainpage.impl.largeloan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanCardTypeConst;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/1/18
 */
@Service("hbLargeLoanSecondaryService")
public class HbLargeLoanSecondaryService extends LargeLoanService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Autowired
    private Configs configs;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (configs.getLightLoanConfig() == 1) {
            String uid = ParameterThreadLocal.getUid();
            LargeLoanChannelInfo largeLoanInfo = getLargeLoanInfo(uid, bizTypeLimit);
            if (largeLoanInfo != null && largeLoanInfo.getCardType() != null && LargeLoanCardTypeConst.LARGE_LOAN_SECONDARY.equals(largeLoanInfo.getCardType())) {
                return true;
            }
        }
        //TODO 删除整个类
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        if (configs.getLightLoanConfig() == 1) {
            String param = "";
            if (bizTypeLimit != null && bizTypeLimit.getLightLimit() != null && bizTypeLimit.getLightLimit().getLimit() != null && bizTypeLimit.getLightLimit().getLimit() > 0) {
                Integer availableLimit = bizTypeLimit.getLightLimit().getAvailableLimit() != null ? Math.max(bizTypeLimit.getLightLimit().getAvailableLimit(), 0) : 0;
                param = TradeUtils.decimalFormatFromFen(availableLimit);
            }
            return AppMainPageInfo.Card.builder()
                    .primaryInfo(appCardTemplate.getPrimaryInfo())
                    .secondaryInfo(appCardTemplate.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, param))
                    .url(appCardTemplate.getUrl())
                    .imageUrl(appCardTemplate.getImageUrl())
                    .build();
        }
        return null;
    }
}
