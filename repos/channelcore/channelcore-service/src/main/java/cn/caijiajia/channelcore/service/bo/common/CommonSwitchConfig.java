package cn.caijiajia.channelcore.service.bo.common;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @description: 通用开关配置
 * @author: xiajiyun
 * @createDate: 2023-03-08 11:03 上午
 */
@Getter
@Setter
public class CommonSwitchConfig {

    /**
     * 场景
     */
    private String switchEnum;


    private List<CommonChannelGrayConfig>  commonChannelGrayConfigs;

    @Getter
    @Setter
    public static class CommonChannelGrayConfig {

        /**
         * 开关
         */
        private boolean graySwitch = false;

        /**
         * 渠道
         */
        private String channel;

        /**
         * 通用灰度日志
         */
        private Boolean grayConfigLog = false;

    }

}
