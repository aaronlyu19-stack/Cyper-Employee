package cn.caijiajia.hbloandeal.service.mainpage.impl.imprest;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.imprest.ImpRestConfig;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.function.MagicQueryFunctions;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 备用金账户待激活
 *
 * @author wangtingting
 */
@Slf4j
@Service("hbImpRestToActivated")
public class HbImpRestToActivated implements IMainPageCardService {

    @Autowired
    private MagicQueryFunctions magicQueryFunctions;

    @Autowired
    private Configs configs;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        ImpRestConfig impRestConfig = configs.getImpRestConfig();
        //有额度，有叠加offer，活动未到期
        if (bizTypeLimit != null
                && magicQueryFunctions.userDataByMagic(ParameterThreadLocal.getUid(), impRestConfig.getImpRestEffectiveMagicKey())
                && magicQueryFunctions.userDataByMagic(ParameterThreadLocal.getUid(), impRestConfig.getToActiveImpRestMagicKey())) {
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String content = appCardTemplate.getTag().getContent();
        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo())
                .url(appCardTemplate.getUrl())
                .tag(AppMainPageInfo.Tag.builder()
                        .content(content)
                        .fontColor(appCardTemplate.getTag().getFontColor())
                        .backgroundColor(appCardTemplate.getTag().getBackgroundColor())
                        .build())
                .imageUrl(appCardTemplate.getImageUrl())
                .build();
    }

}
