package cn.caijiajia.payment.service.middleware.mail;

import cn.caijiajia.payment.common.constant.WechatAlertEmailStatusEnum;
import cn.caijiajia.payment.repository.dto.WechatAlertHistory;
import cn.caijiajia.payment.repository.master.WechatAlertHistoryMapper;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Name: WechatAlertHistoryService<br>
 * Date: 2018/3/24<br>
 * Time: 下午9:20<br>
 * 微信退款告警
 *
 * @author yaocheng
 */
@Slf4j
@Service
public class WechatAlertHistoryService {

    @Autowired
    private Configs configs;
    @Autowired
    private WechatAlertHistoryMapper wechatAlertHistoryMapper;

    public Long saveEmailSentRecord(final String msg) {
        String uniqueKey = DateUtil.getNow("yyyyMMdd") + msg;
        final WechatAlertHistory history = new WechatAlertHistory(uniqueKey);
        wechatAlertHistoryMapper.insertSelective(history);
        return history.getId();
    }

    public boolean hasNoRecentEmailSent() {
        final Integer emailGapInMinutes = configs.getWeChatRefundLimitConfig().getEmailGapInMinutes();
        final long counts = wechatAlertHistoryMapper.
                countByCreatedAtAfterAndStatus(new DateTime().minusMinutes(emailGapInMinutes).toDate(),
                        WechatAlertEmailStatusEnum.SENT.toString());
        log.debug("current count {}", counts);
        return counts == 0L;
    }

    public void updateRecordStatus(Long id) {
        wechatAlertHistoryMapper.
                updateStatusById(WechatAlertEmailStatusEnum.SENT.toString(), id);
    }
}
