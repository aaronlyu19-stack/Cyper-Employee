package cn.caijiajia.hbloandeal.vo.configs;

import cn.caijiajia.hbloandeal.bo.mainpage.AppCardTemplate;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/3
 */
@Setter
@Getter
public class AppTemplateConfig {

    String bizType;

    List<AppCardConfig> cardConfigs;

    @Setter
    @Getter
    public static class AppCardConfig {
        String service;

        AppCardTemplate template;
    }
}
