package cn.caijiajia.payment.service.common.factory;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.service.common.SpringContextWrapper;
import cn.caijiajia.payment.service.validation.IValidattion;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LiLinZhi
 * @date 2018-04-12 下午5:59
 */
@Slf4j
@Component
public class ValidationFactory {

    private static final String CHANNEL_FLAG_FORMAT = "%s_%s";

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private SpringContextWrapper springContextWrapper;

    public IValidattion getValidationChannel(ValidationChannel channel, Byte channelFlag) {

        if (channelFlag == null) {
            return (IValidattion) springContextWrapper.getBeanByName(channel.getImplName());
        }

        if (0 == (int) channelFlag) {
            return (IValidattion) springContextWrapper.getBeanByName(channel.getImplName());
        }

        String bizChannelFlag = String.format(CHANNEL_FLAG_FORMAT, channel.toString(), channelFlag.toString());
        String realChannel = paymentConfigs.getFlagChannelMap().get(bizChannelFlag);

        if (StringUtils.isBlank(realChannel)) {
            log.error("渠道标识配置错误. bizChannelFlag:{}, config:{}", bizChannelFlag, JSON.toJSONString(paymentConfigs.getFlagChannelMap()));
        }

        return (IValidattion) springContextWrapper.getBeanByName(ValidationChannel.valueOf(realChannel).getImplName());
    }

}
