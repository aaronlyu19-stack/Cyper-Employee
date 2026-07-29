package cn.caijiajia.hbloandeal.service.mainpage.impl.largeloan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanCardTypeConst;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/1/18
 */
@Slf4j
@Service("hbDownGradingService")
public class HbDownGradingService extends LargeLoanService {

    @Autowired
    private Configs configs;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (configs.getLightLoanConfig() == 1) {
            String uid = ParameterThreadLocal.getUid();
            LargeLoanChannelInfo largeLoanInfo = getLargeLoanInfo(uid, bizTypeLimit);
            if (largeLoanInfo != null && largeLoanInfo.getCardType() != null && LargeLoanCardTypeConst.DOWNGRADING.equals(largeLoanInfo.getCardType())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        if (configs.getLightLoanConfig() == 1) {
            return AppMainPageInfo.Card.builder()
                    .primaryInfo(appCardTemplate.getPrimaryInfo())
                    .secondaryInfo(appCardTemplate.getSecondaryInfo())
                    .url(appCardTemplate.getUrl())
                    .imageUrl(appCardTemplate.getImageUrl())
                    .build();
        }
        return null;
    }
}
