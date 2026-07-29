package cn.caijiajia.channelcore.service.bo.common;

import com.google.common.collect.Lists;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * <pre>
 * 流程API策略化改造灰度配置
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/9/19
 */
@Getter
@Setter
public class ChannelCardSignGrayConfig {

    /**
     * 绑卡签约切换paymentengine灰度开关
     */
    private boolean paymentCardSignGray = false;
    /**
     * 绑卡签约切换paymentengine灰度开关日志
     */
    private boolean paymentCardSignGrayLog = false;
    /**
     * 绑卡签约切换paymentengine灰度前缀（uid）
     */
    private List<String> cardSignGrayUid = Lists.newArrayList();
    /**
     * 绑卡签约切换paymentengine灰度渠道
     */
    private List<String> cardSignGrayChannel = Lists.newArrayList();

    /**
     * 按渠道单独灰度配置
     */
    private List<CardSignGrayConfig> cardSignGrayConfigs = Lists.newArrayList();

    @Getter
    @Setter
    public static class CardSignGrayConfig {
        /**
         * 渠道
         */
        private String channel;
        /**
         * 绑卡签约切换paymentengine灰度开关
         */
        private boolean paymentCardSignGray = false;
        /**
         * 绑卡签约切换paymentengine灰度开关日志
         */
        private boolean paymentCardSignGrayLog = false;
        /**
         * 绑卡签约切换paymentengine灰度前缀（uid）
         */
        private List<String> cardSignGrayUid = Lists.newArrayList();
    }
}
