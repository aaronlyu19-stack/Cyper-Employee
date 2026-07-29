package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.collections4.ListUtils;

import java.util.*;

/**
 * InterfaceSwitchGrayscaleConfig
 *
 * @author Chongming Zhou
 */
@Getter
@Setter
@ToString
public class InterfaceSwitchGrayscaleConfig {

    /**
     * uid 前缀列表
     */
    private List<String> uidPrefixes = Collections.emptyList();

    /**
     * 全量开关，默认关闭，即不全开
     */
    private Boolean mainSwitch = false;

    /**
     * 支付渠道
     */
    private String payChannel = ThirdPartyChannel.WYZXPAY.name();

    /**
     * 真实支付渠道
     */
    private String realChannel = ThirdPartyChannel.WYZXCONTRACTPAY.name();

    /**
     * 支付网关配置
     */
    private Map<String, UserPayConfigV2.PayGwConfig> payGwConfigMap = Collections.emptyMap();


    /**
     * 是否匹配灰度
     *
     * @param uid        用户 id
     * @param payChannel 支付渠道
     * @return 命中灰度：true，未命中：false
     */
    public boolean matchGrayscaleInput(String uid, String payChannel) {
        return this.matchGrayscaleChannel(uid, payChannel, this.payChannel);
    }

    /**
     * 是否匹配灰度
     *
     * @param uid         用户 id
     * @param realChannel 支付渠道
     * @return 命中灰度：true，未命中：false
     */
    public boolean matchGrayscale(String uid, String realChannel) {
        return this.matchGrayscaleChannel(uid, realChannel, this.realChannel);
    }

    private boolean matchGrayscaleChannel(String uid, String channel, String grayscaleChannel) {
        if (uid == null || channel == null) {
            return false;
        }

        // 渠道匹配
        if (!Objects.equals(grayscaleChannel, channel)) {
            return false;
        }

        // 全量开关打开
        if (Boolean.TRUE == mainSwitch) return true;

        // 匹配 uid 前缀
        return ListUtils.emptyIfNull(uidPrefixes).parallelStream().anyMatch(uid::startsWith);
    }

    /**
     * 获取支付网关配置
     *
     * @param uid        用户 id
     * @param payChannel 支付渠道
     * @param step       支付步骤
     * @return 支付网关配置
     */
    public Optional<UserPayConfigV2.PayGwConfig> getPayGwConfig(String uid, String payChannel, String step) {
        boolean matched = this.matchGrayscale(uid, payChannel);
        if (!matched) {
            return Optional.empty();
        }

        UserPayConfigV2.PayGwConfig payGwConfig = payGwConfigMap.get(step);

        if (payGwConfig != null && payGwConfig.getAppId() != null && payGwConfig.getInterfaceId() != null) {
            return Optional.of(payGwConfig);
        }

        return Optional.empty();
    }

}
