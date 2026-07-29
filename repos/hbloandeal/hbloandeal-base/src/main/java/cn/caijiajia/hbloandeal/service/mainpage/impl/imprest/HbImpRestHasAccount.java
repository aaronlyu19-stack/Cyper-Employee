package cn.caijiajia.hbloandeal.service.mainpage.impl.imprest;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.service.mainpage.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountShiftService;
import cn.caijiajia.hbloandeal.util.LoandealUtils;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 有备用金账户
 *
 * @author wangtingting
 */
@Slf4j
@Service("hbImpRestHasAccount")
public class HbImpRestHasAccount implements IMainPageCardService {

    private static final String CARD_CONFIG_PREFIX = "#availableLimit#";

    @Autowired
    private AccountShiftService accountShiftService;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getLimit() >= 0) {
            if (bizTypeLimit.getTotalLimit().getAvailableLimit() == 0) {
                List<GetLimitResp> getLimitResps = accountShiftService.limitInfo(ParameterThreadLocal.getUid(), Lists.newArrayList(BizTypeCode.HB_IMPREST.name()));
                if (CollectionUtils.isNotEmpty(getLimitResps) && LoandealUtils.getDiffDays(new Date(), getLimitResps.get(0).getExpireDate()) < 0) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        String param = "";
        if (bizTypeLimit != null && bizTypeLimit.getTotalLimit() != null && bizTypeLimit.getTotalLimit().getAvailableLimit() != null) {
            List<GetLimitResp> getLimitResps = accountShiftService.limitInfo(ParameterThreadLocal.getUid(), Lists.newArrayList(BizTypeCode.HB_IMPREST.name()));
            param = TradeUtils.decimalFormatFromFen(0);
            if (CollectionUtils.isNotEmpty(getLimitResps)) {
                if (getLimitResps.get(0).getAvailableLimit() < 0) {
                    param = TradeUtils.decimalFormatFromFen(0);
                } else {
                    param = TradeUtils.decimalFormatFromFen(getLimitResps.get(0).getAvailableLimit());
                }
            }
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
