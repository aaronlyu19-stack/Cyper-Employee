package cn.caijiajia.customercenter.base.service;

import cn.caijiajia.confplus.starter.ConfClient;
import cn.caijiajia.confplus.starter.beans.AppConfigVersion;
import cn.caijiajia.confplus.starter.global.ConfVersionType;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * confplus 配置
 *
 * @author 付晓飞
 * @date 2023/3/3 3:17 下午
 */
@Slf4j
@Service
public class ConfPlusService {

    @Autowired
    private ConfClient confClient;

    /**
     * 配置推送
     * @param keyName               配置名
     * @param value                 配置值
     * @param confVersionType       配置类型
     */
    public void sendConfig(String keyName, Object value, ConfVersionType confVersionType) {
        try {
            AppConfigVersion appConfigVersion = AppConfigVersion.builder()
                    .type(confVersionType)
                    .value(value)
                    .build();
            ArrayList<AppConfigVersion> appConfigVersions = Lists.newArrayList(appConfigVersion);
            confClient.saveAppConfig("customercenter", keyName, appConfigVersions);
        } catch (Exception ex) {
            log.warn("配置推送异常, key:{}, value:{}", keyName, JSON.toJSONString(value));
        }
    }

}
