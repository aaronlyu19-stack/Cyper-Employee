package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.MerchPayStatisticsEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.MapUtils;
import org.apache.http.util.Args;
import org.assertj.core.util.Lists;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * BizCode 扩展配置信息
 */
@Setter
@Getter
public class BizCodeInfoConfig {

    /**
     * bizCode 相关配置，key：交易类型
     */
    private Map<TransType, BizCodeConfig> transTypeBizCodeConfigMap = Maps.newHashMap();

    /**
     * bizCode相关配置
     */
    @Setter
    @Getter
    public static class BizCodeConfig {

        /**
         * 合并出款规则，以下条件满足一个就会触发合并，bizCode配置中获取  ---- begin
         */
        private MergePayConfig mergePayConfig = new MergePayConfig();
        /**
         * 合并出款规则，以下条件满足一个就会触发合并  ---- end
         */

        /**
         * 统计信息
         */
        private List<StatisticsConfigInfo> statisticsConfigInfoList = Lists.newArrayList();

        /**
         * ======================================================= 渠道维度个性化配置-begin ==================================================
         */
        private Map<String, String> individualizationParamMap = Maps.newHashMap();
        /**
         * ======================================================= 渠道维度个性化配置-end ==================================================
         */

        /**
         * ======================================================= 渠道限流配置-begin =====================================================
         */
        private Map<ThirdPartyChannel, RateLimitConfig> channelRateLimitConfigMap = Maps.newHashMap();
        /**
         * ======================================================= 渠道限流配置-end =======================================================
         */

        /**
         * ======================================================= 接受钉钉消息uid-begin =====================================================
         */
        // 代付拦截
        private List<String> interceptNotifyUidList = Lists.newArrayList();
        /**
         * ======================================================= 接受钉钉消息uid-end =======================================================
         */

        /**
         * 是否返回 bpm 审批信息，false：不返回，true：返回
         */
        private boolean needReturnBpmTransInfo = false;
    }

    /**
     * 指标统计配置信息
     */
    @Setter
    @Getter
    public static class StatisticsConfigInfo {

        /**
         * 需要统计的指标 key，枚举值：{@link MerchPayStatisticsEnum}y
         */
        private MerchPayStatisticsEnum statisticsKeyEnum;

        /**
         * 累计时长，单位：自然日
         */
        private int timeOutDay = 1;

    }

    /**
     * 限流配置
     */
    @Setter
    @Getter
    public static class RateLimitConfig {
        /**
         * key：步骤，value：限流key
         */
        private Map<MerchPayRealChannelStepEnum, String> rateLimitKeyMap = Maps.newHashMap();

        /**
         * 不需要限流的代付方式
         */
        private List<String> noNeedRateLimitMerchPayWay = Lists.newArrayList();

    }

    /**
     * 合并出款相关配置
     */
    @Setter
    @Getter
    public static class MergePayConfig {

        /**
         * 合并规则：n表示对n分钟之内的交易需要进行合并一笔出款
         */
        private Integer timeIntervalLimitMinute = 10;

        /**
         * 补偿 job 捞取，合并规则：补偿job捞取数据规则，endDate = now - compensateJobEndTimeIntervalLimitMinute
         * 补偿 job 捞取 数据时间 要小于 bizflow 方式 merge_pay 的开始时间
         */
        private Integer compensateJobEndTimeIntervalLimitMinute = 60;

        /**
         * 补偿 job 捞取，数据捞取规则：n表示对n分钟之内的交易需要进行合并一笔出款
         */
        private Integer compensateJobTimeIntervalLimitMinute = 30;

        /**
         * 查询合并交易时间范围
         */
        private Integer crtTimeIntervalLimitMinute = 10;

        /**
         * 需要合并出款
         */
        private boolean needMergePay = true;

        /**
         * 合并规则：单笔出款笔数限制
         */
        private Integer numLimit = 500;

        /**
         * 合并规则：单笔出款金额限制
         */
        private Long amountLimit;

        /**
         * 指定收款信息
         */
        private boolean needAppointPayPayeeInfo = false;

        /**
         * 渠道收款信息配置
         * key：渠道编码{@link PayChannelEnum}
         */
        private Map<String, PayPayeeInfoConfig> channelPayPayeeInfoConfigMap;

        /**
         * 指定付款信息
         */
        private boolean needAppointPayPayInfo = false;
        /**
         * 渠道付款信息配置
         * key：渠道编码{@link PayChannelEnum}
         */
        private Map<String, PayPayInfoConfig> channelPayPayInfoConfigMap;

    }

    /**
     * 收款信息配置
     */
    @Setter
    @Getter
    public static class PayPayeeInfoConfig {
        /**
         * 卡类型
         */
        private CardTypeEnum payeeCardType;

        /**
         * 收款人姓名
         */
        private String payeeName;

        /**
         * 收款人卡号
         */
        private String payeeCardNo;

        /**
         * 收款人银行名称
         */
        private String payeeBank;

        /**
         * 收方开户行
         */
        private String payeeBankAssociatedCode;

        /**
         * 收方行号
         */
        private String payeeBrdnbr;

        /**
         * 收方行地址
         */
        private String payeeBankAddress;

        /**
         * 收方省份
         */
        private String payeeProvince;

        /**
         * 收方城市
         */
        private String payeeCity;
    }

    /**
     * 付款信息配置
     */
    @Setter
    @Getter
    public static class PayPayInfoConfig {
        /**
         * 付款账号
         */
        private String payAccountNo;

        /**
         * 付方开户地区代码
         */
        private String payDbtbbk;
    }

    /**
     * 根据渠道获取对应配置
     *
     * @param transType
     * @return
     */
    public static BizCodeInfoConfig.BizCodeConfig getTransTypeBizCodeConfig(Map<String, BizCodeInfoConfig> bizCodeConfigMap, String bizCode, TransType transType) {
        if (MapUtils.isEmpty(bizCodeConfigMap)) {
            return null;
        }
        Args.notBlank(bizCode, "bizCode");
        Args.notNull(transType, "transType");

        BizCodeInfoConfig bizCodeInfoConfig = bizCodeConfigMap.get(bizCode);
        if (Objects.isNull(bizCodeInfoConfig)) {
            return null;
        }

        Map<TransType, BizCodeConfig> transTypeBizCodeConfigMap = bizCodeInfoConfig.getTransTypeBizCodeConfigMap();
        if (MapUtils.isEmpty(transTypeBizCodeConfigMap)) {
            return null;
        }

        return transTypeBizCodeConfigMap.get(transType);
    }

    /**
     * 根据渠道限流配置
     *
     * @param bizCodeConfigMap
     * @param bizCode
     * @param thirdPartyChannel
     * @return
     */
    public static BizCodeInfoConfig.RateLimitConfig getRateLimitConfig(Map<String, BizCodeInfoConfig> bizCodeConfigMap, String bizCode, ThirdPartyChannel thirdPartyChannel, TransType transType) {
        if (MapUtils.isEmpty(bizCodeConfigMap)) {
            return null;
        }
        Args.notBlank(bizCode, "bizCode");
        Args.notNull(thirdPartyChannel, "thirdPartyChannel");

        BizCodeConfig transTypeBizCodeConfig = getTransTypeBizCodeConfig(bizCodeConfigMap, bizCode, transType);
        if (Objects.isNull(transTypeBizCodeConfig)) {
            return null;
        }

        Map<ThirdPartyChannel, BizCodeInfoConfig.RateLimitConfig> channelRateLimitConfigMap = transTypeBizCodeConfig.getChannelRateLimitConfigMap();
        if (MapUtils.isEmpty(channelRateLimitConfigMap)
                || Objects.isNull(channelRateLimitConfigMap.get(thirdPartyChannel))) {
            return null;
        }

        BizCodeInfoConfig.RateLimitConfig rateLimitConfig = channelRateLimitConfigMap.get(thirdPartyChannel);
        return rateLimitConfig;
    }

}
