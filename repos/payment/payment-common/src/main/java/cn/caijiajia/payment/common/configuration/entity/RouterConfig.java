package cn.caijiajia.payment.common.configuration.entity;

import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.Map;

/**
 * 渠道选择相关配置
 */
@Setter
@Getter
public class RouterConfig {

    /**
     * 交易类型
     */
    private Map<String, TransTypeConfig> transTypeConfigMap = Maps.newHashMap();

    @Setter
    @Getter
    public static class TransTypeConfig {
        /**
         * bizflow 对应的业务流 key
         */
        private String bizFlowKey;
    }
}
