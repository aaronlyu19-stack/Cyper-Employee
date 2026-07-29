package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.SyncFlowConfig;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizStageEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 配置工具类
 *
 * @Author wangjingyuan
 * @Date 2019-07-17 16:03
 * @Version 1.0
 **/
@Slf4j
@Service
public class ConfigUtils {

    @Autowired
    private Configs configs;

    /**
     * 获取阶段性配置
     *
     * @param bank
     * @param bizStage
     * @return
     */
    public SyncFlowConfig getSyncFlowConfig(String bank, BizStageEnum bizStage) {

        String configKey = new StringBuilder(bank).append(".").append(bizStage).toString().toLowerCase();
        // 循环获取，有相关阶段配置则取相关阶段的配置，无则使用资方配置
        SyncFlowConfig config = configs.getSyncFlowConfig().get(configKey);
        if (config == null) {
            config = configs.getSyncFlowConfig().get(bank.toLowerCase());
        }
        return config;
    }

}
