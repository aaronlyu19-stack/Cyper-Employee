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
import java.util.stream.Collectors;

/**
 * 代扣业务相关配置
 *
 * @date 2021-09-28 16:00
 */
@Setter
@Getter
public class UserPayConfig {

    /**
     * 交易类型
     */
    private TransType transType = TransType.USER_PAY;

    /**
     * 代扣业务场景下交易关闭时间间隔（对所有渠道均适用），单位：小时，trans_log.created_at + unknownRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
     * 适用场景：渠道方一直返回 UNKNOWN 状态，
     */
    private int transactionCloseTimeInterval = 24;

    /**
     * 外部渠道相关配置
     */
    private List<ThirdPartyConfig> thirdPartyConfigList = Lists.newArrayList();

    @Setter
    @Getter
    public static class ThirdPartyConfig {

        /**
         * 渠道编码
         */
        private ThirdPartyChannel thirdPartyChannel;

        /**
         * ======================================================= 交易过程中时间相关配置参数-begin ===============================================
         */
        /**
         * 订单过期时间，单位：分钟，trans_log.created_at + orderExpiryTimeMinute < now()
         *  注意：订单相对超时时间、交易失效时间间隔、交易关闭时间间隔 三者关系
         *      订单过期时间 < 交易失效时间间隔 < 交易关闭时间间隔
         *  使用场景：支付渠道接口若需要传入订单有效期时可使用此字段
         */
        private int timeoutTimeInterval = 15;

        /**
         * 交易失效时间间隔（渠道维度），单位：分，trans_log.created_at + notFoundRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方返回交易不存在，传给渠道方的订单有效期(相对申请时间)
         */
        private int notFoundRetryTimeInterval;

        /**
         * 交易关闭时间间隔，单位：分，trans_log.created_at + unknownRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方一直返回 UNKNOWN 状态，当交易申请时间超过和渠道方约定的关单时间时可以当作 failed 处理
         */
        private int unknownRetryTimeInterval;

        /**
         * 关闭分账功能的bizCode，临时功能
         */
        private List<String> closeProfitSharingBizCodeTmp = Lists.newArrayList();
        /**
         * ======================================================= 交易过程中时间相关配置参数-end ==================================================
         */

        /**
         * 查询结果 event 执行延迟时间，单位秒
         */
        private int nextHandleTimeDelayTime;

        /**
         * 渠道方回调 url
         */
        private String notifyUrl;

        /**
         * 回跳 url
         */
        private String returnUrl;

        /**
         * 回调对应的 paygw interface id
         */
        private String callBackInterfaceId;

        /**
         * 私钥
         */
        private String priKey;

        /**
         * ======================================================= 动作类配置-begin ==================================================
         */
        /**
         * unknown 超时置失败前，是否调用关单接口开关，true：调用，false：不调用
         */
        private boolean unknownTimeOutCloseTradeSwitch = false;

        /**
         * tradeCloseNotFoundDetailAction枚举值：调用支付渠道关单接口若返回交易不存在时对应处理动作枚举-失败，hb 交易信息同步更新为失败
         */
        public static final String TRADE_CLOSE_NOT_FOUND_DETAIL_ACTION_FAILED = "FAILED";
        /**
         * 调用支付渠道关单接口若返回交易不存在时对应处理动作
         */
        private String tradeCloseNotFoundDetailAction;

        /**
         * ======================================================= 动作类配置-end ====================================================
         */

        /**
         * ======================================================= 渠道维度个性化配置-begin ==================================================
         */
        private Map<String, String> individualizationParamMap = Maps.newHashMap();
        /**
         * ======================================================= 渠道维度个性化配置-end ==================================================
         */
    }

    /**
     * 根据渠道 和 交易类型 获取对应配置
     *
     * @param thirdPartyChannel
     * @return
     */
    public ThirdPartyConfig getThirdPartyChannelConfig(ThirdPartyChannel thirdPartyChannel) {
        if (CollectionUtils.isEmpty(thirdPartyConfigList)) {
            return null;
        }
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        List<ThirdPartyConfig> channelConfigList = thirdPartyConfigList.stream()
                .filter(config -> thirdPartyChannel.equals(config.getThirdPartyChannel()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(channelConfigList)) {
            return null;
        }
        return channelConfigList.get(0);
    }

    /**
     * 通联渠道
     */
    public static final String INDIVIDUALIZATION_PARAM_MAP_KEY_ALLINPAY_BUSINESSCODE = "businessCode";
}
