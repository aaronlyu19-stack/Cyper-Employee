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
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 有JYD账户
 *
 */
@Slf4j
@Service("hbBusinessLoanHasAccount")
public class HbBusinessLoanHasAccountCardService implements IMainPageCardService {

    @Autowired
    private Configs configs;

    @Autowired
    private BusinessLoanSwitchService businessLoanSwitchService;

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        String uid = ParameterThreadLocal.getUid();
        Boolean businessSwitch = businessLoanSwitchService.businessLoanShowBySwitch(uid, bizTypeLimit);
        boolean isShowBusinessLoan = AppVersionConfig.supported(AppVersionEnum.BUSINESS_LOAN, configs);
        if (configs.getBusinessLoanSwitchConfig() == 0 && isShowBusinessLoan && businessSwitch && bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getLimit() >= 0) {
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String param = "";
        if (bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getAvailableLimit() != null) {
            param = TradeUtils.decimalFormatFromFen(bizTypeLimit.getTotalLimit().getAvailableLimit());
        }
        String content = appCardTemplate.getTag().getContent();

        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, param))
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
