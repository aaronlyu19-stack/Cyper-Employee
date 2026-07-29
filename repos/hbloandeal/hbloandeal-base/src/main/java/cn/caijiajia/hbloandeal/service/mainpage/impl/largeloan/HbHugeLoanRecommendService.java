package cn.caijiajia.hbloandeal.service.mainpage.impl.largeloan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanCardTypeConst;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/1/18
 */
@Service("hbHugeLoanRecommendService")
public class HbHugeLoanRecommendService extends LargeLoanService {
    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        String uid= ParameterThreadLocal.getUid();
        LargeLoanChannelInfo largeLoanInfo = getLargeLoanInfo(uid, bizTypeLimit);
        if(largeLoanInfo!=null&&largeLoanInfo.getCardType()!=null&& LargeLoanCardTypeConst.HUGE_LOAN_RECOMMEND.equals(largeLoanInfo.getCardType())){
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo())
                .url(appCardTemplate.getUrl())
                .imageUrl(appCardTemplate.getImageUrl())
                .build();
    }
}
