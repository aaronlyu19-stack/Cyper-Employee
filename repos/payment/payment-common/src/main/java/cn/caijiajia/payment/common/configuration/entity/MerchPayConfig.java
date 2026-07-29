package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import org.apache.http.util.Args;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * 代付相关配置
 *
 * @date 2021-09-29 11:03
 */
@Setter
@Getter
public class MerchPayConfig {

    /**
     * 配置类型 代付
     */
    private TransType transType = TransType.MERCH_PAY;

    /**
     * 使用代付渠道计算逻辑bizCode
     */
    private List<String> useCalculateMerchPayChannelBizCodeList = Lists.newArrayList();

    /**
     * 三方渠道配置
     */
    private Map<ThirdPartyChannel, ThirdPartyConfig> thirdPartyConfigMap = Maps.newHashMap();

    @Setter
    @Getter
    public static class ThirdPartyConfig {

        /**
         * 支付渠道
         */
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * 回调地址
         */
        private String notifyUrl;

        /**
         * 回调接口请求方式：GET or POST
         */
        private String notifyMethod;

        /**
         * 回调对应的 paygw interface id
         */
        private String callBackInterfaceId;

        /**
         * 交易失效时间间隔（渠道维度），单位：分，trans_log.created_at + notFoundRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方返回交易不存在，传给渠道方的订单有效期(相对申请时间)
         */
        private int notFoundRetryTimeIntervalMinute;
        
    }

    /**
     * 根据渠道 和 交易类型 获取对应配置
     *
     * @param thirdPartyChannel
     * @return
     */
    public MerchPayConfig.ThirdPartyConfig getThirdPartyChannelConfig(ThirdPartyChannel thirdPartyChannel) {
        if (CollectionUtils.isEmpty(thirdPartyConfigMap)) {
            return null;
        }
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        ThirdPartyConfig thirdPartyConfig = thirdPartyConfigMap.get(thirdPartyChannel);
        if (thirdPartyConfig == null) {
            return null;
        }
        return thirdPartyConfig;
    }

}
