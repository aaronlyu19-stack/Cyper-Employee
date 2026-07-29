package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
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
 * 代付业务相关配置
 */
@Setter
@Getter
public class MerchPayConfigV2 {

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
        private String bizflowKey = "Payment_MerchPay_V3.0.0";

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
         * ======================================================= 交易过程中时间相关配置参数-begin ================================================
         */
        /**
         * 交易失效时间间隔（渠道维度），单位：分，trans_log.created_at + notFoundRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方返回交易不存在，传给渠道方的订单有效期(相对申请时间)
         */
        private int notFoundRetryTimeInterval = 6000;

        /**
         * 交易失效时间间隔（渠道维度），单位：分，trans_log.created_at + unknownRetryTimeInterval < now()，超过这个时间的交易会当作 failed 处理
         * 适用场景：渠道方一直返回处理中，慎用
         */
        private int unknownRetryTimeInterval = 60000;

        /**
         * 申请限流时，休眠 queryRateLimitSleepTimeMS（毫秒）后重新获取令牌
         */
        private int applyRateLimitSleepTimeMS = 100;

        /**
         * 申请限流时，休眠重新获取令牌次数
         */
        private int applyRateLimitSleepTimes = 2;

        /**
         * 查询限流时，休眠 queryRateLimitSleepTimeMS（毫秒）后重新获取
         */
        private int queryRateLimitSleepTimeMS = 100;

        /**
         * 查询限流时，休眠重新获取令牌次数
         */
        private int queryRateLimitSleepTimes = 2;
        /**
         * ======================================================= 交易过程中时间相关配置参数-end ==================================================
         */

        /**
         * 银行code码翻译，转义为支付渠道码表
         */
        private boolean needTranslatePayeeBankCode = false;

        /**
         * 代付前是需要开户:true：需要,false：不需要
         */
        private boolean needOpenAccount = false;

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
         * 渠道方回调 url
         */
        private String notifyUrl;

        /**
         * 回调方式
         */
        private String notifyMethod;

        /**
         * 网关配置，key：步骤({@link MerchPayRealChannelStepEnum})，value：网关配置，枚举值 组装
         */
        Map<String, PayGwConfig> payGwConfigMap = Maps.newHashMap();

        /**
         * 代收成功后需要异步执行的任务
         */
        List<String> asyncBizFlowKey = Lists.newArrayList();

        /**
         * 需要同步渠道账户信息
         */
        private boolean needSyncChannelAccountInfo = false;

        /**
         * 不需要同步账户余额的商户号
         */
        private List<String> noNeedSyncAccountBalanceMerchId = Lists.newArrayList();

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
    public MerchPayConfigV2.ThirdPartyConfig getThirdPartyChannelConfig(ThirdPartyChannel thirdPartyChannel) {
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
    public MerchPayConfigV2.RealChannelConfig getRealChannelConfigMap(ThirdPartyChannel thirdPartyChannel, ThirdPartyChannel realChannel) {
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
     * @param merchPayRealChannelStepEnum
     * @return
     */
    public MerchPayConfigV2.PayGwConfig getPayGwConfig(ThirdPartyChannel thirdPartyChannel, ThirdPartyChannel realChannel, MerchPayRealChannelStepEnum merchPayRealChannelStepEnum) {
        RealChannelConfig realChannelConfig = getRealChannelConfigMap(thirdPartyChannel, realChannel);
        if (Objects.isNull(realChannelConfig)) {
            return null;
        }

        if (MapUtils.isEmpty(realChannelConfig.getPayGwConfigMap())) {
            return null;
        }

        return realChannelConfig.getPayGwConfigMap().get(merchPayRealChannelStepEnum.name());
    }

    /**
     * 通联渠道 ThirdPartyConfig.individualizationParamMap value 对应的 key
     */
    public static final String INDIVIDUALIZATION_PARAM_MAP_KEY_ALLINPAY_BUSINESSCODE = "businessCode";
}
