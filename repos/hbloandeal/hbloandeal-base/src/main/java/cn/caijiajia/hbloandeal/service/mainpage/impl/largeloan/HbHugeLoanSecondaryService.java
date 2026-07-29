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
@Service("hbHugeLoanSecondaryService")
public class HbHugeLoanSecondaryService extends LargeLoanService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Autowired
    private Configs configs;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        String uid= ParameterThreadLocal.getUid();
        LargeLoanChannelInfo largeLoanInfo = getLargeLoanInfo(uid, bizTypeLimit);
        if(largeLoanInfo!=null
                && largeLoanInfo.getCardType()!=null
                && LargeLoanCardTypeConst.HUGE_LOAN_SECONDARY.equals(largeLoanInfo.getCardType())
                && largeLoanInfo.getAvailableLimit() >= configs.getCardHugeLoanLimit()){
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String param="";
        if(bizTypeLimit!=null&&bizTypeLimit.getHeavyLimit()!=null&&bizTypeLimit.getHeavyLimit().getLimit()!=null&&bizTypeLimit.getHeavyLimit().getLimit()>0){
            Integer availableLimit=bizTypeLimit.getHeavyLimit().getAvailableLimit()!=null? Math.max(bizTypeLimit.getHeavyLimit().getAvailableLimit(),0):0;
            param = TradeUtils.decimalFormatFromFen(availableLimit);
        }
        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo().replace(CARD_CONFIG_PREFIX,param))
                .url(appCardTemplate.getUrl())
                .imageUrl(appCardTemplate.getImageUrl())
                .build();
    }
}
