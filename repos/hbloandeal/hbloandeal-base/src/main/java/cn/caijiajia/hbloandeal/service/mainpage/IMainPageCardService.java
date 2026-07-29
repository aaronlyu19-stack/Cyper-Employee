package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;

/**
 * 填写卡片信息
 *
 * @author wangtingting
 */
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
     * @param appCardTemplate
     * @return
     */
    AppMainPageInfo.Card fillCard(AppCardTemplate appCardTemplate, BizTypeLimit bizTypeLimit);
}
