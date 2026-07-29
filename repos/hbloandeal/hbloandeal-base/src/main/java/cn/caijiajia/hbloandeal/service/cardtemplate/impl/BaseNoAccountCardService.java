package cn.caijiajia.hbloandeal.service.cardtemplate.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import cn.caijiajia.hbloandeal.configuration.CardTemplateVo;
import cn.caijiajia.hbloandeal.service.cardtemplate.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusHandler;
import cn.caijiajia.hbloandeal.service.memoization.raisecredit.LimitLiftableMemoizationService;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.CharEncoding;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Created by Terry on 2019/12/11.
 */
@Slf4j
public class BaseNoAccountCardService implements IMainPageCardService {

    @Autowired
    private LimitLiftableMemoizationService limitLiftableMemoizationService;

    @Autowired
    private UserStatusHandler userStatusHandler;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        UserStatusBo userStatusBo = userStatusHandler.getUserStatusResp(ParameterThreadLocal.getUid());
        return bizTypeLimit == null && userStatusBo.getUserStatus().equals(UserStatusEnum.AUDIT_ACCEPTED);
    }

    @Override
    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card fillCard(CardTemplateVo cardTemplateVo, BizTypeLimit bizTypeLimit) {
        if (bizTypeLimit == null) {
            String uid = ParameterThreadLocal.getUid();
            Boolean upLimit = limitLiftableMemoizationService.get(uid);
            String targetUrl = "";
            String url = "";
            String tip = cardTemplateVo.getExtInfo().getNoUpLimitTip();
            try {
                if (cardTemplateVo.getExtInfo().isCanUpLimit() && upLimit != null && upLimit) {
                    url = "&url=" + URLEncoder.encode(cardTemplateVo.getExtInfo().getRaiseUrl(), CharEncoding.UTF_8);
                    tip = cardTemplateVo.getExtInfo().getCanUpLimitTip();
                }
                targetUrl = String.format(cardTemplateVo.getUrl(), URLEncoder.encode(cardTemplateVo.getExtInfo().getTitle(), CharEncoding.UTF_8),
                        URLEncoder.encode(cardTemplateVo.getExtInfo().getPageImageUrl(), CharEncoding.UTF_8),
                        URLEncoder.encode(tip, CharEncoding.UTF_8), url);
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }


            return EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card.builder()
                    .title(cardTemplateVo.getPrimaryInfo())
                    .desc(cardTemplateVo.getSecondaryInfo())
                    .actionUrl(targetUrl)
                    .logoUrl(cardTemplateVo.getImageUrl())
                    .backgroundColor(cardTemplateVo.getBackgroundColor())
                    .borderColor(cardTemplateVo.getBorderColor())
                    .build();
        }
        return null;
    }
}
