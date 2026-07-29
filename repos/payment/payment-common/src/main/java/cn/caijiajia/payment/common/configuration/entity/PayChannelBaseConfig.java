package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.configuration.entity.merchpay.FuQiBaoFooTempConfig;
import cn.caijiajia.payment.common.configuration.entity.merchpay.FuQiTempConfig;
import lombok.Data;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
@Data
public class PayChannelBaseConfig {

    private LianLianPayBaseConfig lianLianPay;

    private BaoFooPayBaseConfig baoFooPay;

    private NowPayBaseConfig nowPay;

    @Data
    public static class NowPayBaseConfig {

        /**
         * v3版本接口客户端版本控制
         */
        Map<String, Integer> versionControlV3;
    }

    @Data
    public static class BaoFooPayBaseConfig {

        /**
         * 福琪临时配置
         */
        private Map<String, FuQiBaoFooTempConfig> fuQiTempConfigMap;
    }

    @Data
    public static class LianLianPayBaseConfig {

        /**
         * 交易未找到置失败时间间隔「分钟」
         */
        private Integer tradeNotFoundMakeFailureMinutes;

        /**
         * 福琪临时配置
         */
        private FuQiTempConfig fuQiTempConfig;

        /**
         * 福琪临时配置
         */
        private Map<String, FuQiTempConfig> fuQiTempConfigMap;
    }
}
