package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.bo.configs.PreLoanConfig;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-31 10:47
 * @Description: 预借款配置获取工具类
 */
@Service
public class PreLoanConfigService {

    @Autowired
    private Configs configs;

    /**
     * 根据lendType获取预借款配置
     */
    public PreLoanConfig getPreLoanConfig(String lendType) {
        if (LendTypeEnum.PRELOAN.name().equals(lendType)) {
            return configs.getHeavyPreLoanConfig();
        }
        if (LendTypeEnum.LIGHT_PRELOAN.name().equals(lendType)) {
            return configs.getLightPreLoanConfig();
        }
        return null;
    }

}
