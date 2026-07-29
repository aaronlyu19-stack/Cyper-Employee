package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.SignContractStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.util.Args;

import java.util.Map;
import java.util.Objects;

/**
 * 协议签约相关配置
 */
@Setter
@Getter
public class SignContractConfig {

    /**
     * 协议签约交易使用的bizCode
     */
    private String bizCode = "CCREPAY";

    /**
     * 可重复签约渠道
     */
    private String repeatSignContractChannel;

    /**
     * 渠道相关配置，key：支付渠道code
     */
    private Map<String, ThirdPartyConfig> thirdPartyConfigMap = Maps.newHashMap();

    /**
     * 渠道相关配置
     */
    @Setter
    @Getter
    public static class ThirdPartyConfig {

        /**
         * 结果回调url
         */
        private String resultNotifyUrl;

        /**
         * event 延迟执行时间
         */
        private int nextHandleTimeDelayTime;

        /**
         * 网关配置，key：步骤(申请，查询)，value：网关配置，枚举值 组装
         */
        Map<String, PayGwConfig> payGwConfigMap = Maps.newHashMap();

        /**
         * 结果回调使用v2处理逻辑
         */
        private boolean resultCallBackV2;

        /**
         * 交易失效时间间隔（渠道维度），单位：分，payment_trans.created_at + notFoundRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方返回交易不存在，传给渠道方的订单有效期(相对申请时间)
         */
        private int notFoundRetryTimeInterval;

        /**
         * 交易关闭时间间隔，单位：分，payment_trans.created_at + unknownRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方一直返回 UNKNOWN 状态，当交易申请时间超过和渠道方约定的关单时间时可以当作 failed 处理
         */
        private int unknownRetryTimeInterval;
    }

    /**
     * 网关相关配置
     */
    @Setter
    @Getter
    public static class PayGwConfig {

        /**
         * 应用id
         */
        private String appId;

        /**
         * 接口id
         */
        private String interfaceId;
    }


    /**
     * 根据渠道获取对应配置
     *
     * @param thirdPartyChannel
     * @return
     */
    public SignContractConfig.ThirdPartyConfig getThirdPartyChannelConfig(ThirdPartyChannel thirdPartyChannel) {
        if (MapUtils.isEmpty(thirdPartyConfigMap)) {
            return null;
        }
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        ThirdPartyConfig thirdPartyConfig = thirdPartyConfigMap.get(thirdPartyChannel.name());

        return thirdPartyConfig;
    }

    /**
     * 网关配置信息
     *
     * @param thirdPartyChannel
     * @param signContractStepEnum
     * @return
     */
    public SignContractConfig.PayGwConfig getPayGwConfig(ThirdPartyChannel thirdPartyChannel, SignContractStepEnum signContractStepEnum) {
        ThirdPartyConfig thirdPartyChannelConfig = getThirdPartyChannelConfig(thirdPartyChannel);
        if (Objects.isNull(thirdPartyChannelConfig)) {
            return null;
        }

        if (MapUtils.isEmpty(thirdPartyChannelConfig.getPayGwConfigMap())) {
            return null;
        }

        return thirdPartyChannelConfig.getPayGwConfigMap().get(signContractStepEnum.name());
    }

}
