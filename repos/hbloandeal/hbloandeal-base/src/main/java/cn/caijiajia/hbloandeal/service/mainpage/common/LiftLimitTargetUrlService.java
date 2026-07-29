package cn.caijiajia.hbloandeal.service.mainpage.common;

import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.service.memoization.raisecredit.LimitLiftableMemoizationService;
import org.apache.commons.lang3.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Created by Terry on 2019/12/11.
 */
@Service
public class LiftLimitTargetUrlService {
    @Autowired
    private LimitLiftableMemoizationService limitLiftableMemoizationService;

    public String getTargetUrl(String uid, AppCardTemplate appCardTemplate) {
        Boolean upLimit = limitLiftableMemoizationService.get(uid);
        String targetUrl = "";
        String url = "";
        String tip = appCardTemplate.getExtInfo().getNoUpLimitTip();
        try {
            if (appCardTemplate.getExtInfo().isCanUpLimit() && upLimit != null && upLimit) {
                url = "&url=" + URLEncoder.encode(appCardTemplate.getExtInfo().getRaiseUrl(), CharEncoding.UTF_8);
                tip = appCardTemplate.getExtInfo().getCanUpLimitTip();
            }
            targetUrl = String.format(appCardTemplate.getUrl(), URLEncoder.encode(appCardTemplate.getExtInfo().getTitle(), CharEncoding.UTF_8),
                    URLEncoder.encode(appCardTemplate.getExtInfo().getPageImageUrl(), CharEncoding.UTF_8),
                    URLEncoder.encode(tip, CharEncoding.UTF_8), url);
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return targetUrl;
    }
}
