package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * ChannelPollingConfig
 *
 * @author kancy
 * @date 2020/11/12 14:49
 */
@Data
public class ChannelPollingConfig {

    /**
     * 协议签约轮询配置
     */
    private PollingConfig contractSign = new PollingConfig();
    /**
     * 银行卡鉴权轮询配置
     */
    private PollingConfig bankCardAuth = new PollingConfig();

    @Data
    public static class PollingConfig {
        /**
         * 最大重试次数，包含第一次
         */
        private int maxRetry = 3;

        /**
         * key : 渠道代码
         *   - retCode = value: 不支持重试的渠道返回码
         *   - statusOriginal = value: 不支持重试的渠道返回码
         *   - code = value: 不支持重试的渠道返回码
         */
        private Map<String, Map<String, Set<String>>> notSupportRetryResultCodeMap = Collections.emptyMap();
    }

}
