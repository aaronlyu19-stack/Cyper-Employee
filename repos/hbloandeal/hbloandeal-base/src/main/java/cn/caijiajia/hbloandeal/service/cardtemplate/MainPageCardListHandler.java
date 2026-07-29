package cn.caijiajia.hbloandeal.service.cardtemplate;

import cn.caijiajia.hbloandeal.common.bo.EnjoyPayAppHomePageInfo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.TemplateConfig;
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

@Service
public class MainPageCardListHandler implements ApplicationContextAware {

    @Autowired
    private Configs configs;

    private ApplicationContext applicationContext;

    public List<EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card> cardFillHandler(Map<String, BizTypeLimit> bizTypeLimitMap) {
        List<EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card> cardList = Lists.newArrayList();
        for (TemplateConfig templateConfig : configs.getEnjoyPayCardTemplateConfig()) {
            BizTypeLimit bizTypeLimit;
            if (MapUtils.isEmpty(bizTypeLimitMap)) {
                bizTypeLimit = null;
            } else {
                bizTypeLimit = bizTypeLimitMap.get(templateConfig.getBizType());
            }
            EnjoyPayAppHomePageInfo.SecondaryCardsInfo.Card card = null;
            for (TemplateConfig.CardConfig cardConfig : templateConfig.getCardConfigs()) {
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
