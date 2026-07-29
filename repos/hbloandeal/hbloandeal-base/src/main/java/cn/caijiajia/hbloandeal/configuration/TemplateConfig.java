package cn.caijiajia.hbloandeal.configuration;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class TemplateConfig {

    String bizType;

    List<CardConfig> cardConfigs;

    @Setter
    @Getter
    public static class CardConfig {
        String service;

        CardTemplateVo template;
    }
}
