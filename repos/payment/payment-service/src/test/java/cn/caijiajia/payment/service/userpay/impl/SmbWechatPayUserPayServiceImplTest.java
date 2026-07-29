
package cn.caijiajia.payment.service.userpay.impl;

import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeResponse;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCloseTradeResultBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.IUserPayRepository;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(SpringRunner.class)
public class SmbWechatPayUserPayServiceImplTest {

    @InjectMocks
    private SmbWechatPayUserPayServiceImpl smbWechatPayUserPayService;

    @Mock
    private PaymentSequenceService paymentSequenceService;

    @Mock
    private IUserPayRepository userPayRepository;

    @Mock
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Mock
    private ITransService transService;

    @Mock
    private IPaymentTransService paymentTransService;

    @Mock
    private PaymentProducer paymentProducer;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testCloseTrade_Success() {
        // Given
        TransLogInfo transLogInfo = createTransLogInfo();

        // Mock the methods called by hbTradeInfoClose
        when(transService.updateFinalResultByPrimaryKey(any(), eq(true))).thenReturn(1);
        when(paymentTransService.updateUnknownTradeBizSerialTransTypeChannel(
                any(TransType.class), any(ThirdPartyChannel.class), anyString(), any()))
                .thenReturn(1);

        // Mock the methods called by sendSdkUserPayMessage
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setResult(TransResultStatus.SUCCESS.name());
        when(paymentTransService.getByBizSerialTransType(anyString(), any(TransType.class)))
                .thenReturn(paymentTransInfo);

        // When
        UserPayCloseTradeResultBo result = smbWechatPayUserPayService.closeTrade(transLogInfo);

        // Then
        assertNotNull(result);
        assertEquals(BizResponseCodeEnum.BIZ_SUCCESS.getCode(), result.getThirdPartyCode());
        assertEquals("tradeClose-苏商微信支付主动关单", result.getThirdPartyMessage());
    }

    @Test
    public void testCloseTrade_Failure() {
        // Given
        TransLogInfo transLogInfo = createTransLogInfo();

        // Mock the methods called by hbTradeInfoClose to return 0 (failure)
        when(transService.updateFinalResultByPrimaryKey(any(), eq(true))).thenReturn(0);

        // When
        UserPayCloseTradeResultBo result = smbWechatPayUserPayService.closeTrade(transLogInfo);

        // Then
        assertNotNull(result);
        assertEquals(BizResponseCodeEnum.UPDATE_DATA_FAILED.getCode(), result.getThirdPartyCode());
        assertEquals(BizResponseCodeEnum.UPDATE_DATA_FAILED.getMessage(), result.getThirdPartyMessage());
    }

    private TransLogInfo createTransLogInfo() {
        TransLogInfo transLogInfo = new TransLogInfo();
        transLogInfo.setTransSerial("test-trans-serial");
        transLogInfo.setBizSerial("test-biz-serial");
        transLogInfo.setOrderNo("test-order-no");
        transLogInfo.setTransType(TransType.USER_PAY);
        transLogInfo.setBizCode("test-biz-code");
        transLogInfo.setAmount(10000);
        transLogInfo.setUid("test-uid");
        transLogInfo.setCardNo("test-card-no");
        transLogInfo.setThirdPartyChannel(ThirdPartyChannel.WEIXINSMBPAY.name());
        transLogInfo.setRealChannel(ThirdPartyChannel.WEIXINSMBPAY);
        transLogInfo.setCreatedAt(new Date());
        transLogInfo.setResult(TransResultStatus.UNKNOWN);
        transLogInfo.setMerchDate(new Date());
        transLogInfo.setThirdPartyPayTime(new Date());
        transLogInfo.setMerchId("test-merch-id");
        transLogInfo.setMerchSerial("test-merch-serial");
        return transLogInfo;
    }
}