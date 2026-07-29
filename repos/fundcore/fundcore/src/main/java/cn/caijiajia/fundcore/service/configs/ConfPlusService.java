package cn.caijiajia.fundcore.service.configs;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.beans.AppConfigVersion;
import cn.caijiajia.confplus.starter.global.ConfVersionType;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class ConfPlusService {

    @Autowired
    private ConfClient confClient;

    public void saveAppConfig(String application, String confplusKey, Object allRecord, ConfVersionType confVersionType) {
        AppConfigVersion appConfigVersion = AppConfigVersion.builder()
                .type(confVersionType)
                .value(allRecord)
                .build();
        ArrayList<AppConfigVersion> appConfigVersions = Lists.newArrayList(appConfigVersion);

        confClient.saveAppConfig(application, confplusKey, appConfigVersions);
    }

    /**
     * 关联配置项
     *
     * @param configKey 配置名
     * @param appName   应用名称
     * @return 返回AppConfResp
     */
    public void relateConfig(String configKey, String appName) {
        confClient.relateAppConfig(appName, configKey);
    }

}
