package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class NetworkProxyConfig {

    private static final Integer DEFAULT_TIMEOUT_SECOND = 100;
    private Boolean enabled;
    private Integer timeoutMilliseconds;

    public static NetworkProxyConfig fetchAndOptimise(NetworkProxyConfig config) {
        if (config == null) {
            config = new NetworkProxyConfig();
        }
        config.setEnabled(TradeUtils.nvl(config.getEnabled(), Boolean.FALSE));
        config.setTimeoutMilliseconds(TradeUtils.nvl(config.getTimeoutMilliseconds(), DEFAULT_TIMEOUT_SECOND));
        return config;
    }
}
