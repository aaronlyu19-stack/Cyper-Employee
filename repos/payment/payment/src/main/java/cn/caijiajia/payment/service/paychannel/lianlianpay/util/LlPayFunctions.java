package cn.caijiajia.payment.service.paychannel.lianlianpay.util;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.configuration.entity.PayChannelBaseConfig;
import cn.caijiajia.payment.service.manage.payconfig.impl.PayChannelConfigFunctions;
import cn.caijiajia.payment.util.PayLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
@Slf4j
@Component
public class LlPayFunctions {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private PayChannelConfigFunctions payChannelConfigFunctions;

    private LlPayFunctions() {
    }

    public PayStatus refreshStatusMakeFailure(PayStatus status, Date launchTime) {
        if (status != PayStatus.UNKNOWN) {
            return status;
        }
        PayChannelBaseConfig.LianLianPayBaseConfig config = payChannelConfigFunctions.safetyLianLianPayChannelBaseConfig();
        if (config.getTradeNotFoundMakeFailureMinutes() == null) {
            return status;
        }
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(launchTime.toInstant(), ZoneId.systemDefault());
        if (launchDateTime.plusMinutes(config.getTradeNotFoundMakeFailureMinutes()).isBefore(LocalDateTime.now())) {
            PAY_LOG.warn(null, "连连支付没有记录，超时置失败");
            return PayStatus.FAILED;
        }
        return status;
    }

}
