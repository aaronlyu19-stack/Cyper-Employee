package cn.caijiajia.hbloandeal.service.cardtemplate.impl;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.UserStatusBo;
import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.common.enums.UserStatusEnum;
import cn.caijiajia.hbloandeal.configuration.CardTemplateVo;
import cn.caijiajia.hbloandeal.service.EnjoyPayAppHomePageService;
import cn.caijiajia.hbloandeal.service.cardtemplate.IMainPageCardService;
import cn.caijiajia.hbloandeal.service.mainpage.UserStatusHandler;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * cash未过审：未审完、审核中、邀请重审 -> 申请流程
 *
 * @author gyk
 */
@Slf4j
@Service("cashNoApplyHasApply")
public class CashNoApplyHasApplyCardService implements IMainPageCardService {

    @Autowired
    private EnjoyPayAppHomePageService enjoyPayAppHomePageService;

    @Autowired
    private UserStatusHandler userStatusHandler;

    @Override
    public boolean canShowCard(BizTypeLimit bizTypeLimit) {
        UserStatusBo userStatusBo = userStatusHandler.getUserStatusResp(ParameterThreadLocal.getUid());
        UserStatusEnum userStatus = userStatusBo.getUserStatus();
        if ((bizTypeLimit == null || bizTypeLimit.getTotalLimit() == null || bizTypeLimit.getTotalLimit().getLimit() == 0)
                && enjoyPayAppHomePageService.switchUserStatus(userStatus)) {
            return true;
        }
        return false;
    }

    @Override
    public EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card fillCard(CardTemplateVo cardTemplateVo, BizTypeLimit bizTypeLimit) {

        return EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card.builder()
                .title(cardTemplateVo.getPrimaryInfo())
                .desc(cardTemplateVo.getSecondaryInfo())
                .actionUrl(cardTemplateVo.getUrl())
                .logoUrl(cardTemplateVo.getImageUrl())
                .backgroundColor(cardTemplateVo.getBackgroundColor())
                .borderColor(cardTemplateVo.getBorderColor())
                .build();
    }
}
