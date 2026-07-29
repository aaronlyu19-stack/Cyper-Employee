package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 绑卡配置
 *
 * @version 1.0.0
 * @date 2021/11/12
 */
@Data
public class BindCardConfig {

    /**
     * 当前渠道绑卡类型业务的相关配置
     * key:支付渠道，value:支付渠道下的所有绑卡类型业务配置
     */
    private Map<String, List<BindTypeConfig>> bindTypeConfigsMap;

    /**
     * 绑卡类型业务交易关闭时间间隔（对所有渠道下所有绑卡业务均适用），单位：小时，trans_log.created_at + globeCloseTimeInterval < now()，超过这个时间的交易会当作
     * failed 处理
     * 适用场景：渠道方一直返回 UNKNOWN 状态，
     */
    private long globeCloseTimeInterval = 24;

    /**
     * 获取指定绑卡业务的回调地址
     *
     * @param bindType   绑卡类型
     * @param payChannel 支付渠道
     * @return 回调地址
     */
    public String getReturnUrl(SignCardTypeEnum bindType, PayChannelEnum payChannel) {
        BindTypeConfig bindTypeConfig = getBindTypeConfig(bindType, payChannel);
        if (bindTypeConfig != null) {
            return bindTypeConfig.getReturnUrl();
        }
        return null;
    }

    /**
     * 判断本次绑卡交易是否可关闭
     * 当绑卡申请时间距离当前时间超过或等于以下两个时间点任一个即可关闭：
     * 1.所有支付渠道的可关闭时间间隔 globeCloseTimeInterval
     * 2.支付渠道当前绑卡业务的可关闭时间间隔 closeTimeInterval
     *
     * @param createdAt  绑卡申请时间
     * @param bindType   绑卡类型
     * @param payChannel 支付渠道
     * @return 绑卡交易是否可关闭 true 可关闭 false 不可关闭
     */
    public boolean closeBindCardByTime(Date createdAt, SignCardTypeEnum bindType, PayChannelEnum payChannel) {
        BindTypeConfig bindTypeConfig = getBindTypeConfig(bindType, payChannel);
        if (bindTypeConfig == null || this.globeCloseTimeInterval <= 0) {
            return false;
        }
        long interval = Duration.between(createdAt.toInstant(), Instant.now()).toHours();
        return interval >= this.globeCloseTimeInterval || interval >= bindTypeConfig.closeTimeInterval;
    }

    /**
     * 获取支付渠道当前绑卡类型的相关配置
     *
     * @param bindType   绑卡类型
     * @param payChannel 支付渠道
     * @return 绑卡类型相关配置
     */
    public BindCardConfig.BindTypeConfig getBindTypeConfig(SignCardTypeEnum bindType, PayChannelEnum payChannel) {
        if (MapUtils.isEmpty(bindTypeConfigsMap) || bindType == null || payChannel == null) {
            return null;
        }
        List<BindTypeConfig> bindTypeConfigList = bindTypeConfigsMap.get(payChannel.name());
        if (CollectionUtils.isEmpty(bindTypeConfigList)) {
            return null;
        }
        for (BindTypeConfig bindTypeConfig : bindTypeConfigList) {
            if (bindTypeConfig != null && bindType == bindTypeConfig.bindType) {
                return bindTypeConfig;
            }
        }
        return null;
    }

    @Data
    private static class BindTypeConfig {

        /**
         * 绑卡类型
         */
        private SignCardTypeEnum bindType;

        /**
         * 渠道方回调地址
         */
        private String returnUrl;

        /**
         * 关闭绑卡时间间隔，单位：小时，payment_trans.created_at + closeTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方一直返回 UNKNOWN 状态，
         */
        private long closeTimeInterval;

    }
}
