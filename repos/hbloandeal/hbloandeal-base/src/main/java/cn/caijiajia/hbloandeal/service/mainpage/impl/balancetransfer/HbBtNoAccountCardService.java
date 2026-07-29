package cn.caijiajia.hbloandeal.service.mainpage.impl.balancetransfer;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.mainpage.common.LiftLimitTargetUrlService;
import cn.caijiajia.hbloandeal.service.mainpage.memoization.RepayAnyConerMarkMemoizationService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 未开通BT账户
 *
 * @author wangtingting
 */
@Slf4j
@Service("hbBtNoAccount")
public class HbBtNoAccountCardService implements IMainPageCardService {

    @Autowired
    private LiftLimitTargetUrlService liftLimitTargetUrlService;

    @Autowired
    private RepayAnyConerMarkMemoizationService repayAnyConerMarkMemoizationService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit == null) {
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit == null) {
            String uid = ParameterThreadLocal.getUid();
            String targetUrl = liftLimitTargetUrlService.getTargetUrl(uid, appCardTemplate);
            String content = repayAnyConerMarkMemoizationService
                    .get(RepayAnyConerMarkMemoizationService.Params
                            .builder()
                            .uid(uid)
                            .bizTypeCode(BizTypeCode.BALANCE_TRANSFER)
                            .placeholderTag(appCardTemplate.getTag().getContent())
                            .build());

            return AppMainPageInfo.Card.builder()
                    .primaryInfo(appCardTemplate.getPrimaryInfo())
                    .secondaryInfo(appCardTemplate.getSecondaryInfo())
                    .url(targetUrl)
                    .tag(AppMainPageInfo.Tag.builder()
                            .content(content)
                            .fontColor(appCardTemplate.getTag().getFontColor())
                            .backgroundColor(appCardTemplate.getTag().getBackgroundColor())
                            .build())
                    .build();
        }
        return null;
    }
}
