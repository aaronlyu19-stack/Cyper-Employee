package cn.caijiajia.hbloandeal.bo.configs;

import lombok.Getter;
import lombok.Setter;

/**
 * @ClassName LendInfoConfig
 * @Description 借还详情配置
 * @Author wangzhenbin
 * @Date 2019/7/2 4:07 PM
 * @Version 1.0
 **/
@Setter
@Getter
public class LendInfoConfig {

    private String lendFailPrompt;

    private String lendDeniedPrompt;

    private String downgradingPrompt;
}
