package cn.caijiajia.payment.service.middleware.mail;

import cn.caijiajia.payment.repository.master.WechatAlertHistoryMapper;
import cn.caijiajia.payment.service.common.mail.AlertDelegator;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.common.configuration.entity.WeChatRefundLimitConfig;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.mockito.Mockito.*;

/**
 * Name: EmailAlertServiceTest<br>
 * Date: 2018/3/23<br>
 * Time: 上午10:03<br>
 *
 * @author yaocheng
 */
@Ignore
@SuppressWarnings({"HardCodedStringLiteral", "DuplicateStringLiteralInspection"})
public class EmailAlertServiceTest {
    @Mock
    private
    AlertDelegator alertDelegator;
    @Mock
    private
    WechatAlertHistoryMapper wechatAlertHistoryMapper;
    @Mock
    private
    Configs configs;
    @InjectMocks
    private
    EmailAlertService emailAlertService;

    @SuppressWarnings("unused")
    @Mock
    private WechatAlertHistoryService wechatAlertHistoryService;
    @SuppressWarnings("unused")
    @Mock
    DistributedLock distributedLock;

    private final List<String> emails = Lists.newArrayList("yaocheng@lattebank.com");

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        final WeChatRefundLimitConfig refundLimitConfig = new WeChatRefundLimitConfig();
        refundLimitConfig.setWeChatRefundLimitAlertEmails(emails);
        when(configs.getWeChatRefundLimitConfig()).thenReturn(refundLimitConfig);
    }

    @Test
    public void testSendEmailWhenNoEmailSentYet() {
        when(wechatAlertHistoryService.hasNoRecentEmailSent()).thenReturn(true);
        emailAlertService.sendEmail("msg");
        verify(alertDelegator).sendEmail(emails, PaymentConstants.WECHAT_REFUND_LIMIT_TITLE, "msg");
        final ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(wechatAlertHistoryService).saveEmailSentRecord(captor.capture());
        Assert.assertEquals("msg", captor.getValue());
    }

    @Test
    public void whenEmailAlreadySent() {
        when(wechatAlertHistoryService.hasNoRecentEmailSent()).thenReturn(false);
        emailAlertService.sendEmail("msg");
        // never called when email already sent before
        verify(alertDelegator, never()).sendEmail(emails, PaymentConstants.WECHAT_REFUND_LIMIT_TITLE, "msg");
        verify(wechatAlertHistoryService).saveEmailSentRecord("msg");
    }
}

