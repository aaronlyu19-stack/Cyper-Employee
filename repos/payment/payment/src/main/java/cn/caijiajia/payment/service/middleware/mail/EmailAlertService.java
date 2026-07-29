package cn.caijiajia.payment.service.middleware.mail;

import cn.caijiajia.payment.service.common.mail.AlertDelegator;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * Name: EmailAlertService<br>
 * Date: 2018/3/22<br>
 * Time: 下午3:38<br>
 *
 * @author yaocheng
 */
@Slf4j
@Service
public class EmailAlertService {
    @Autowired
    private AlertDelegator alertDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private WechatAlertHistoryService wechatAlertHistoryService;

    public void sendEmail(String msg) {
        // 先插入后 count;
        // 利用唯一键保证并发安全
        try {
            final Long alertId = wechatAlertHistoryService.saveEmailSentRecord(msg);
            if (wechatAlertHistoryService.hasNoRecentEmailSent()) {
                sendEmailInternal(msg);
                wechatAlertHistoryService.updateRecordStatus(alertId);
            }
        } catch (DuplicateKeyException e) {
            log.debug("重复插入", e);
        }

    }


    private void sendEmailInternal(String msg) {
        alertDelegator.sendEmail(configs.getWeChatRefundLimitConfig().getWeChatRefundLimitAlertEmails(),
                PaymentConstants.WECHAT_REFUND_LIMIT_TITLE, msg);
    }

}
