package cn.caijiajia.hbloandeal.service.cardtemplate;

import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.CardTemplateVo;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;

public interface IMainPageCardService {

    /**
     * 卡片是否显示
     *
     * @param bizTypeLimit
     * @return
     */
    boolean canShowCard(BizTypeLimit bizTypeLimit);

    /**
     * 卡片填写
     *
     * @param bizTypeLimit
     * @param cardTemplateVo
     * @return
     */
    EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card fillCard(CardTemplateVo cardTemplateVo, BizTypeLimit bizTypeLimit);
}
