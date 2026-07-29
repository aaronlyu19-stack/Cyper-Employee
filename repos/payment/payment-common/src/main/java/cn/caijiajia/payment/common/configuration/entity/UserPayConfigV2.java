package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.UserPayRealChannelStepEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.util.Args;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 代扣业务相关配置
 *
 * @date 2021-09-28 16:00
 */
@Setter
@Getter
public class UserPayConfigV2 {

    /**
     * 代扣业务场景下交易关闭时间间隔（对所有渠道均适用），单位：小时，trans_log.created_at + unknownRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
     * 适用场景：渠道方一直返回 UNKNOWN 状态，
     */
    private int transactionCloseTimeInterval = 24;

    /**
     * 业务流相关配置
     */
    private BizFlowConfig bizFlowConfig = new BizFlowConfig();

    /**
     * 线程池相关配置
     */
    private ThreadPoolConfig threadPoolConfig = new ThreadPoolConfig();

    /**
     * 渠道相关配置，key：支付渠道code（非业务场景的渠道code，比如 ALLINPAY 渠道下细分为通联代扣(ALLINPAY)，通联协议支付(ALLINCONTRACTPAY)）
     */
    private Map<String, ThirdPartyConfig> thirdPartyConfigMap = Maps.newHashMap();


    /**
     * bizflow 相关配置
     */
    @Setter
    @Getter

    public static class BizFlowConfig {

        /**
         * 业务流key
         */
        private String bizflowKey = "Payment_ChannelRouter_V1.0.0";

    }

    /**
     * 线程池相关配置
     */
    @Setter
    @Getter
    public static class ThreadPoolConfig {

        /**
         * 核心线程池数量
         */
        private int corePoolSize = 20;

        /**
         * 最大线程池数量
         */
        private int maxPoolSize = 200;

        /**
         * 线程空闲时间
         */
        private int keepAliveSeconds = 300;

        /**
         * 任务队列容量
         */
        private int queueCapacity = 2000;

    }

    /**
     * 渠道相关配置
     */
    @Setter
    @Getter
    public static class ThirdPartyConfig {

        /**
         * ======================================================= 交易过程中时间相关配置参数-begin ===============================================
         */
        /**
         * 订单过期时间，单位：分钟，trans_log.created_at + orderExpiryTimeMinute < now()
         * 注意：订单相对超时时间、交易失效时间间隔、交易关闭时间间隔 三者关系
         * 订单过期时间 < 交易失效时间间隔 < 交易关闭时间间隔
         * 使用场景：支付渠道接口若需要传入订单有效期时可使用此字段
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
         * ======================================================= 交易过程中时间相关配置参数-end ==================================================
         */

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
         * 交易结果回调差异处理开关，还呗单边，即 hb 交易状态为失败，支付渠道回调结果为成功
         * false：不执行差异处理
         * true：执行差异处理
         */
        private boolean callBackResultDiffHandleSwitch = false;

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

        /**
         * 真实渠道配置，key：业务场景的渠道code，比如 通联（支付渠道编码：ALLINPAY） 渠道下根据业务场景细分为通联代扣(ALLINPAY)，通联协议支付(ALLINCONTRACTPAY)
         */
        private Map<String, RealChannelConfig> realChannelConfigMap = Maps.newHashMap();

    }

    /**
     * 真实渠道配置
     */
    @Setter
    @Getter
    public static class RealChannelConfig {

        /**
         * requestChannelConfigMap，默认配置，requestChannel为空时使用
         */
        public static final String REQUEST_CHANNEL_DEFAULT_CONFIG_KEY = "default";

        /**
         * 渠道方回调 url
         */
        private String notifyUrl;

        /**
         * 协议支付标记
         */
        private boolean contractPayFlag = false;

        /**
         * 代收前是否需要进行代签
         */
        private boolean needSignFlag = false;

        /**
         * 异步分账
         */
        private boolean asyncLedgerAccount = false;

        /**
         * 网关配置，key：步骤(申请，查询)，value：网关配置，枚举值 组装
         */
        Map<String, PayGwConfig> payGwConfigMap = Maps.newHashMap();

        /**
         * 代收成功后需要异步执行的任务
         */
        List<String> asyncBizFlowKey = Lists.newArrayList();

        /**
         * 查询结果 event 执行延迟时间，单位秒
         */
        private int nextHandleTimeDelayTime = 10;

        /**
         * 交易来源个性化配置
         */
        private Map<String, RequestChannelConfig> requestChannelConfigMap = Maps.newHashMap();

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
     * requestChannel个性化配置
     */
    @Setter
    @Getter
    public static class RequestChannelConfig {

        /**
         * 应用id
         */
        private String appId;

        /**
         * 应用id
         */
        private String md5Key;

    }


    /**
     * 根据渠道获取对应配置
     *
     * @param thirdPartyChannel
     * @return
     */
    public UserPayConfigV2.ThirdPartyConfig getThirdPartyChannelConfig(ThirdPartyChannel thirdPartyChannel) {
        if (MapUtils.isEmpty(thirdPartyConfigMap)) {
            return null;
        }
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        ThirdPartyConfig thirdPartyConfig = thirdPartyConfigMap.get(thirdPartyChannel.name());

        return thirdPartyConfig;
    }

    /**
     * 根据渠道获取对应配置
     *
     * @param thirdPartyChannel
     * @return
     */
    public UserPayConfigV2.RealChannelConfig getRealChannelConfigMap(ThirdPartyChannel thirdPartyChannel, ThirdPartyChannel realChannel) {
        if (MapUtils.isEmpty(thirdPartyConfigMap)) {
            return null;
        }
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");
        Args.notNull(realChannel, "realChannel");

        ThirdPartyConfig thirdPartyConfig = getThirdPartyChannelConfig(thirdPartyChannel);
        if (Objects.isNull(thirdPartyConfig)) {
            return null;
        }

        return thirdPartyConfig.getRealChannelConfigMap().get(realChannel.name());
    }

    /**
     * 网关配置信息
     *
     * @param thirdPartyChannel
     * @param realChannel
     * @param userPayRealChannelStepEnum
     * @return
     */
    public UserPayConfigV2.PayGwConfig getPayGwConfig(ThirdPartyChannel thirdPartyChannel, ThirdPartyChannel realChannel, UserPayRealChannelStepEnum userPayRealChannelStepEnum) {
        RealChannelConfig realChannelConfig = getRealChannelConfigMap(thirdPartyChannel, realChannel);
        if (Objects.isNull(realChannelConfig)) {
            return null;
        }

        if (MapUtils.isEmpty(realChannelConfig.getPayGwConfigMap())) {
            return null;
        }

        return realChannelConfig.getPayGwConfigMap().get(userPayRealChannelStepEnum.name());
    }

    /**
     * 通联渠道 ThirdPartyConfig.individualizationParamMap value 对应的 key
     */
    public static final String INDIVIDUALIZATION_PARAM_MAP_KEY_ALLINPAY_BUSINESSCODE = "businessCode";
}
