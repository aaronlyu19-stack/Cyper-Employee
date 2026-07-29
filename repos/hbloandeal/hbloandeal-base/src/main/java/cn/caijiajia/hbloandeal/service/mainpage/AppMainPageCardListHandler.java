package cn.caijiajia.hbloandeal.service.mainpage;

import cn.caijiajia.hbloandeal.bo.mainpage.AppMainPageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.vo.configs.AppTemplateConfig;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import com.google.common.collect.Lists;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * 获取过审用户卡列表
 *
 * @author wangtingting
 */
@Service
public class AppMainPageCardListHandler implements ApplicationContextAware {

    @Autowired
    private Configs configs;

    private ApplicationContext applicationContext;

    public List<AppMainPageInfo.Card> cardFillHandler(Map<String, BizTypeLimit> bizTypeLimitMap) {

        List<AppMainPageInfo.Card> cardList = Lists.newArrayList();
        for (AppTemplateConfig templateConfig : configs.getAppCardTemplateConfig()) {
            BizTypeLimit bizTypeLimit;
            if (MapUtils.isEmpty(bizTypeLimitMap)) {
                bizTypeLimit = null;
            } else {
                bizTypeLimit = bizTypeLimitMap.get(templateConfig.getBizType());
            }
            AppMainPageInfo.Card card = null;
            for (AppTemplateConfig.AppCardConfig cardConfig : templateConfig.getCardConfigs()) {
                String serviceName = cardConfig.getService();
                IMainPageCardService mainPageCardService = applicationContext.getBean(serviceName, IMainPageCardService.class);
                if (mainPageCardService.canShowCard(bizTypeLimit)) {
                    card = mainPageCardService.fillCard(cardConfig.getTemplate(), bizTypeLimit);
                    break;
                }
            }
            if (card != null) {
                cardList.add(card);
            }
        }
        return cardList;
    }

    @Override
    public void setApplicationContext(@Nullable ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }
}
