package cn.caijiajia.hbloandeal.service.mainpage.impl.balancetransfer;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.mainpage.memoization.RepayAnyConerMarkMemoizationService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 有BT账户
 *
 * @author wangtingting
 */
@Slf4j
@Service("hbBtHasAccount")
public class HbBtHasAccountCardService implements IMainPageCardService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Autowired
    private RepayAnyConerMarkMemoizationService repayAnyConerMarkMemoizationService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getLimit() >= 0) {
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String param = "";
        if (bizTypeLimit != null&&bizTypeLimit.getTotalLimit()!=null&&bizTypeLimit.getTotalLimit().getAvailableLimit()!=null) {
            param = TradeUtils.decimalFormatFromFen(bizTypeLimit.getTotalLimit().getAvailableLimit());
        }

        String uid = ParameterThreadLocal.getUid();
        String content = repayAnyConerMarkMemoizationService
                .get(RepayAnyConerMarkMemoizationService.Params
                        .builder()
                        .uid(uid)
                        .bizTypeCode(BizTypeCode.BALANCE_TRANSFER)
                        .placeholderTag(appCardTemplate.getTag().getContent())
                        .build());

        return AppMainPageInfo.Card.builder()
                .primaryInfo(appCardTemplate.getPrimaryInfo())
                .secondaryInfo(appCardTemplate.getSecondaryInfo().replace(CARD_CONFIG_PREFIX, param))
                .url(appCardTemplate.getUrl())
                .tag(AppMainPageInfo.Tag.builder()
                                .content(content)
                                .fontColor(appCardTemplate.getTag().getFontColor())
                                .backgroundColor(appCardTemplate.getTag().getBackgroundColor())
                                .build())
                .build();
    }
}
