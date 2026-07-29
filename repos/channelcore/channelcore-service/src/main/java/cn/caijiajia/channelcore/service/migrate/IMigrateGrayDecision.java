package cn.caijiajia.channelcore.service.migrate;

import cn.caijiajia.channelcore.entity.config.ChannelMigrateInterfaceGrayConfig;

import java.util.List;

/**
 * 灰度决策
 *
 * @author liuchenglong
 * @date 2025-06-27 11:07
 */
public interface IMigrateGrayDecision {

    /**
     * 支持的渠道
     *
     * @return 支持的渠道
     */
    List<String> supportChannels();

    /**
     * 是否在灰度中
     *
     * @param channel                    渠道
     * @param interfaceCode              接口code
     * @param requestBody                请求体（明文）
     * @param migrateInterfaceGrayConfig 灰度配置
     * @return true 在灰度中；false 不在灰度中
     */
    boolean inGray(String channel, String interfaceCode, String requestBody, ChannelMigrateInterfaceGrayConfig migrateInterfaceGrayConfig);


}
