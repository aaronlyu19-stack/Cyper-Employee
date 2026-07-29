package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.CommonGrayConfig;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 配置工具类
 *
 * @author liuchenglong
 * @date 2025-08-13 10:19
 */
@Slf4j
@Component
public class ConfigUtil {

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private ChannelApiConfigs channelApiConfigs;

    /**
     * 通用灰度判断
     *
     * @param commonGraySwitch 配置枚举
     * @param channel          渠道
     * @param prefix           前缀
     * @return true-命中灰度；false-未命中灰度
     */
    public boolean commonInGray(CommonGraySwitch commonGraySwitch, String channel, String prefix) {
        if (commonGraySwitch == null) {
            // 配置枚举不存在
            return false;
        }
        final List<CommonGrayConfig> commonGrayConfig = channelConfigService.getCommonGrayConfig();
        // 配置内容不存在
        if (CollectionUtils.isEmpty(commonGrayConfig)) {
            return false;
        }
        // 配置枚举转小写，匹配指定配置
        CommonGrayConfig grayConfig = commonGrayConfig.stream()
                .filter(config -> commonGraySwitch.name().toLowerCase().equals(config.getGrayConfigName()))
                .findFirst()
                .orElse(null);
        // 未匹配到指定配置
        if (grayConfig == null) {
            return false;
        }

        // 命中灰度
        if (isInGray(grayConfig, channel, prefix)) {
            if (grayConfig.isGrayConfigLog()) {
                // 需要打印通用灰度日志
                log.info("commonGraySwitch {} and channel {} and prefix {} in gray", commonGraySwitch.name(), channel, prefix);
            }
            return true;
        }

        // 默认--未命中灰度
        return false;
    }

    private boolean isInGray(@NonNull CommonGrayConfig config, String channel, String prefix) {
        if (config.isGraySwitch()) {
            return true;
        }
        return config.getCommonChannelGrayConfigs().stream()
                .filter(c -> c.getChannel().equals(channel))
                .anyMatch(c -> Boolean.TRUE.equals(c.isGraySwitch())
                        && uidGrayRule(c.getGrayPrefix(), prefix));
    }

    /**
     * uid灰度规则
     *
     * @param uidPrefixList uid前缀
     * @param uid           uid
     */
    public static boolean uidGrayRule(List<String> uidPrefixList, String uid) {
        if (CollectionUtils.isEmpty(uidPrefixList)) {
            return true;
        }
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        return uidPrefixList.stream().anyMatch(uid::startsWith);
    }
}
