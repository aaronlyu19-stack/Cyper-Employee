package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.google.common.base.Enums;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019-07-03
 */
@Service
public class PaymentPayConfigFunctions {

    @Autowired
    private PaymentConfigs paymentConfigs;

    public Optional<Pair<PayChannelEnum, BizTypeEnum>> parseChannelForUserPay(ThirdPartyChannel channel) {
        Args.notNull(channel, "thirdPartyChannel 不能为空");

        BizTypeEnum bizType = payChannelBizType(channel);
        PayChannelEnum payChannel = null;
        if (bizType == BizTypeEnum.WITHHOLD) {
            payChannel = safetyToPayChannel(channel);
        } else {
            Map<String, String> map = paymentConfigs.getFlagChannelMap();
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (channel == Enums.getIfPresent(ThirdPartyChannel.class, entry.getValue()).orNull()) {
                    payChannel = Enums.getIfPresent(PayChannelEnum.class, StringUtils.split(entry.getKey(), "_")[0]).orNull();
                    break;
                }
            }
        }
        if (payChannel == null || bizType == null) {
            return Optional.empty();
        }
        return Optional.of(Pair.of(payChannel, bizType));
    }

    public Optional<ThirdPartyChannel> parseChannelForUserPay(PayChannelEnum payChannel, BizTypeEnum bizType) {
        ThirdPartyChannel channel = Enums.getIfPresent(ThirdPartyChannel.class, payChannel.name()).orNull();
        if (channel != null && bizType == BizTypeEnum.CONTRACT_WITHHOLD) {
            String bizChannelFlag = String.format("%s_%s", payChannel.name(), "1");
            String realChannel = paymentConfigs.getFlagChannelMap().get(bizChannelFlag);
            Args.notNull(realChannel, "配置 payment_flag_channels_config 中缺失 " + bizChannelFlag + " 映射！");
            channel = Enums.getIfPresent(ThirdPartyChannel.class, realChannel).orNull();
        }
        return Optional.ofNullable(channel);
    }

    /**
     * 通过支付渠道获取签约渠道
     *
     * @param payChannel 支付渠道
     * @param bizType    业务类型
     * @return 签约渠道
     */
    public Optional<ThirdPartyChannel> parseChannelForUserPayWithDefault(PayChannelEnum payChannel, BizTypeEnum bizType) {
        Optional<ThirdPartyChannel> thirdPartyChannel = parseChannelForUserPay(payChannel, bizType);
        if (thirdPartyChannel.isPresent()) {
            return thirdPartyChannel;
        }

        if (PayChannelEnum.ALIPAY == payChannel) return Optional.of(ThirdPartyChannel.ALIPAY);
        else if (PayChannelEnum.WEIXINPAY == payChannel) return Optional.of(ThirdPartyChannel.WEIXINPAY);
        return Optional.empty();
    }

    private BizTypeEnum payChannelBizType(ThirdPartyChannel realChannel) {
        if (realChannel == null) {
            return BizTypeEnum.WITHHOLD;
        }
        if (realChannel.getFlag() == 1) {
            return BizTypeEnum.CONTRACT_WITHHOLD;
        }
        return BizTypeEnum.WITHHOLD;
    }

    public boolean cacheDisabled() {
        ChannelConfigOptimize optimizeSwitch = paymentConfigs.getChannelConfigOptimizeSwitch();
        if (optimizeSwitch == null) {
            return false;
        }
        return BooleanUtils.isTrue(optimizeSwitch.getCacheDisabled());
    }

    private static PayChannelEnum safetyToPayChannel(ThirdPartyChannel channel) {
        Args.notNull(channel, "ThirdPartyChannel 不能为空");
        PayChannelEnum payChannel = Enums.getIfPresent(PayChannelEnum.class, channel.name()).orNull();
        if (Objects.isNull(payChannel)) {
            payChannel = Enums.getIfPresent(PayChannelEnum.class, channel.getChannelCode().name()).orNull();
        }
        return Objects.requireNonNull(payChannel);
    }
}
