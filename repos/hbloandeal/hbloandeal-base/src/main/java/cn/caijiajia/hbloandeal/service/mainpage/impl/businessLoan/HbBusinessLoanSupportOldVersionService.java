package cn.caijiajia.hbloandeal.service.mainpage.impl.businessLoan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.mainpage.BusinessLoanSwitchService;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author shehong
 * @date 2019/8/13
 */
@Slf4j
@Service("hbBusinessLoanSupportOldVersion")
public class HbBusinessLoanSupportOldVersionService implements IMainPageCardService {

    @Autowired
    private Configs configs;

    @Autowired
    private BusinessLoanSwitchService businessLoanSwitchService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        String uid = ParameterThreadLocal.getUid();
        boolean isShowBusinessLoan = AppVersionConfig.supported(AppVersionEnum.BUSINESS_LOAN, configs);
        Boolean businessSwitch = businessLoanSwitchService.businessLoanShowBySwitch(uid, bizTypeLimit);
        if(configs.getBusinessLoanSwitchConfig()== 0 //灰度
                && ! isShowBusinessLoan //旧版本
                && businessSwitch
        ){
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
