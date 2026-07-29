package cn.caijiajia.channelcore.service.bo.common;

import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 通用灰度配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/30
 */
@Getter
@Setter
public class CommonGrayConfig {

    /**
     * 通用灰度配置
     *
     * @see CommonGraySwitch
     */
    private String grayConfigName;
    /**
     * 通用灰度配置
     *
     * @see CommonGraySwitch
     */
    private List<CommonChannelGrayConfig> commonChannelGrayConfigs = Lists.newArrayList();
    /**
     * 通用灰度日志
     */
    private boolean grayConfigLog = false;
    /**
     * 通用灰度总开关
     * 打开时不再读灰度配置
     */
    private boolean graySwitch = false;

    @Getter
    @Setter
    public static class CommonChannelGrayConfig {

        /**
         * 渠道
         */
        private String channel;
        /**
         * 灰度开关
         */
        private boolean graySwitch = false;
        /**
         * 灰度前缀（uid或其他）
         */
        private List<String> grayPrefix = Lists.newArrayList();
    }
}
