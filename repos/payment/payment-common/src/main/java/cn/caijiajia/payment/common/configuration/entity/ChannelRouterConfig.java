package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * ChannelRouterConfig
 *
 * @author kancy
 * @date 2020/11/10 23:14
 */
@Data
public class ChannelRouterConfig {

    /**
     * 支付渠道兜底配置
     */
    private DefaultConfig pay = new DefaultConfig();

    /**
     * 银行卡鉴权渠道兜底配置
     */
    private DefaultConfig bankCardAuth = new DefaultConfig();

    /**
     * 协议签约渠道兜底配置
     */
    private DefaultConfig contractSign = new DefaultConfig();

    /**
     * 默认支持的银行名称列表
     * 工商银行,农业银行,中国银行,建设银行,邮政储蓄银行,邮储银行,招商银行,民生银行,光大银行,
     * 兴业银行,平安银行,广发银行,中信银行,交通银行,浦发银行,浦东发展银行,上海银行,华夏银行,北京银行
     */
    private List<String> defaultSupportBankNameList = Collections.emptyList();

    @Data
    public static class DefaultConfig {

        /**
         * 默认配置
         */
        private String defaultChannels;

        /**
         * key：银行名称
         * value：渠道列表，多个逗号分隔
         */
        private Map<String, String> specials = Collections.emptyMap();

        /**
         * 根据银行名称获取默认的渠道列表
         * @param bankName
         * @return
         */
        public String getDefaultChannelsByBankName(String bankName){
            if (specials.containsKey(bankName)){
                return specials.get(bankName);
            }
            return defaultChannels;
        }
    }
}
