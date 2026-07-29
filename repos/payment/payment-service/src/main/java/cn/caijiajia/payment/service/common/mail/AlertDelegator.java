package cn.caijiajia.payment.service.common.mail;

import cn.caijiajia.alertplus.feignclient.AlertFeignClient;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author limingliang
 * @deprecated 请直接使用 PaymentEmailService
 */
@Slf4j
@Component
@Deprecated
public class AlertDelegator {

    private final PaymentEmailService paymentEmailService;

    public AlertDelegator(AlertFeignClient alertFeignClient, PaymentConfigFunctions configFunctions, PaymentEmailService paymentEmailService) {
        this.paymentEmailService = paymentEmailService;
    }

    public void sendEmail(List<String> userEmails, String title, String content) {
        paymentEmailService.sendEmail(userEmails, title, content);
    }

}
