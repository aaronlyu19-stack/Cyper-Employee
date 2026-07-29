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
public class ApiDegradationConfig {

    /**
     * 渠道服务降级配置
     */
    private List<ChannelApiDegradationConfig> channelApiDegradationConfigs = Lists.newArrayList();
    /**
     * 接口降级响应
     */
    private String apiDegradationRes;

    /**
     * 渠道服务降级配置
     */
    @Getter
    @Setter
    public static class ChannelApiDegradationConfig {

        /**
         * 渠道
         */
        private String channel;
        /**
         * 需要降级的服务列表
         */
        private List<String> serviceIds = Lists.newArrayList();
    }
}
