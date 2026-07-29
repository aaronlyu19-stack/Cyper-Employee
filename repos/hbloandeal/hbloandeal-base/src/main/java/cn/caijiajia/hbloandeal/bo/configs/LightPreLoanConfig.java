package cn.caijiajia.hbloandeal.bo.configs;

import cn.caijiajia.hbloandeal.common.constant.LightPreLoanPromptEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 一键贷二期配置
 */
@Setter
@Getter
public class LightPreLoanConfig extends PreLoanConfig {

    /**
     * 一键贷二期 tryLend提示话术配置
     */
    private Map<LightPreLoanPromptEnum, LightPreLoanPromptConfig> tryLendPrompt;

}
