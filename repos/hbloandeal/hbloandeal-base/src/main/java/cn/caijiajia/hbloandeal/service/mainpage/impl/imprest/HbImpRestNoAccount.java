package cn.caijiajia.hbloandeal.service.mainpage.impl.imprest;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.imprest.ImpRestConfig;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.function.EfuelFunctions;
import cn.caijiajia.hbloandeal.service.function.MagicQueryFunctions;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 备用金账户未开通
 *
 * @author wangtingting
 */
@Slf4j
@Service("hbImpRestNoAccount")
public class HbImpRestNoAccount implements IMainPageCardService {

    @Autowired
    private EfuelFunctions efuelFunctions;

    @Autowired
    private MagicQueryFunctions magicQueryFunctions;

    @Autowired
    private Configs configs;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        ImpRestConfig impRestConfig = configs.getImpRestConfig();
        if (bizTypeLimit == null
                && efuelFunctions.userQualified(ParameterThreadLocal.getUid(), impRestConfig.getImpRestQualifyTag())
                && magicQueryFunctions.userDataByMagic(ParameterThreadLocal.getUid(), impRestConfig.getImpRestEffectiveMagicKey())) {
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {

        if (bizTypeLimit == null) {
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
        return null;
    }
}
