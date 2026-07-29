package cn.caijiajia.payment.service.common.mail;

import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.domain.bo.common.mail.EmailMsg;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/1/14
 */
@Slf4j
@Service
public class PaymentEmailService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private PaymentProducer paymentProducer;

    @Autowired
    private PayPropertyValidator validator;

    public void sendEmail(List<String> addressList, String title, String content) {
        try {
            doSendEmail(addressList, title, content);
        } catch (Exception e) {
            PAY_LOG.error(e, "邮件发送失败");
        }
    }

    private void doSendEmail(List<String> addressList, String title, String content) {
        if (CollectionUtils.isEmpty(addressList)) {
            return;
        }

        addressList = addressList.stream()
            .filter(StringUtils::isNotBlank)
            .map(StringUtils::trim)
            .collect(Collectors.toList());
        addressList.forEach(email -> {
            EmailMsg emailMsg = new EmailMsg();
            emailMsg.setEmail(email);
            emailMsg.setTitle(title);
            emailMsg.setContent(content);
            validator.validate(emailMsg);
            paymentProducer.sendEmail(emailMsg);
        });
        PAY_LOG.info(LogPayLoad.of("邮件已发送至以下收件人", addressList));
    }
}
