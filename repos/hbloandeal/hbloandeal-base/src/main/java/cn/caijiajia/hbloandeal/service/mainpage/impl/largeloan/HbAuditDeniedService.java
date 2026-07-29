package cn.caijiajia.hbloandeal.service.mainpage.impl.largeloan;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanCardTypeConst;
import cn.caijiajia.hbloandeal.bo.largeloan.LargeLoanChannelInfo;
import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * @author shehong
 * @date 2019/1/18
 */
@Slf4j
@Service("hbAuditDeniedService")
public class HbAuditDeniedService extends LargeLoanService {

    @Autowired
    private Configs configs;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        if (configs.getLightLoanConfig() == 1) {
            String uid = ParameterThreadLocal.getUid();
            LargeLoanChannelInfo largeLoanInfo = getLargeLoanInfo(uid, bizTypeLimit);
            if (largeLoanInfo != null && largeLoanInfo.getCardType() != null && LargeLoanCardTypeConst.AUDIT_DENIED.equals(largeLoanInfo.getCardType())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit) {
        if (configs.getLightLoanConfig() == 1) {
            if (appCardTemplate == null) {
                return null;
            }
            String url = "";
            String targetUrl = "";
            String tip = appCardTemplate.getExtInfo().getNoUpLimitTip();
            try {
                if (appCardTemplate.getExtInfo().isCanUpLimit()) {
                    url = "&url=" + URLEncoder.encode(appCardTemplate.getExtInfo().getRaiseUrl(), CharEncoding.UTF_8);
                    tip = appCardTemplate.getExtInfo().getCanUpLimitTip();
                }
                targetUrl = String.format(appCardTemplate.getUrl(), URLEncoder.encode(appCardTemplate.getExtInfo().getTitle(), CharEncoding.UTF_8),
                        URLEncoder.encode(appCardTemplate.getExtInfo().getPageImageUrl(), CharEncoding.UTF_8),
                        URLEncoder.encode(tip, CharEncoding.UTF_8), url);
            } catch (UnsupportedEncodingException e) {
                log.error("不支持的Encode charset" + e);
            }
            return AppMainPageInfo.Card.builder()
                    .primaryInfo(appCardTemplate.getPrimaryInfo())
                    .secondaryInfo(appCardTemplate.getSecondaryInfo())
                    .url(targetUrl)
                    .imageUrl(appCardTemplate.getImageUrl())
                    .build();
        }
        return null;
    }
}
