package cn.caijiajia.payment.service.paychannel.baofoopayzl;

import java.util.Date;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.ITransLogRepository;
import cn.caijiajia.payment.service.configuration.Configs;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BaofooZLContractPayImplTest {

    @InjectMocks
    private BaofooZLContractPayImpl baofooZLContractPay;

    @Mock
    private Configs configs;

    @Mock
    private IPaymentTransRepository paymentTransRepository;

    @Mock
    private ITransLogRepository transLogRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testIsSupportV2_FailedCountExceedsLimit() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setCardNo("1234567890");

        when(configs.getBfpayCount()).thenReturn(3);
        when(transLogRepository.countTransLog(
                eq(ThirdPartyChannel.BAOFOOPAYZL.toString()),
                eq("1234567890"),
                eq(TransResultStatus.FAILED.toString()),
                any(Date.class)
        )).thenReturn(4);

        // Act
        boolean result = baofooZLContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
        verify(transLogRepository, times(1)).countTransLog(
                eq(ThirdPartyChannel.BAOFOOPAYZL.toString()),
                eq("1234567890"),
                eq(TransResultStatus.FAILED.toString()),
                any(Date.class)
        );
    }

    @Test
    void testIsSupportV2_NoSignContractRecord() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("user123");
        form.setCardNo("1234567890");

        when(configs.getBfpayCount()).thenReturn(3);
        when(transLogRepository.countTransLog(
                eq(ThirdPartyChannel.BAOFOOPAYZL.toString()),
                eq("1234567890"),
                eq(TransResultStatus.FAILED.toString()),
                any(Date.class)
        )).thenReturn(2);

        when(paymentTransRepository.getSignContractNoLog(
                eq("user123"),
                eq("1234567890"),
                eq(ThirdPartyChannel.BAOFOOPAYZL),
                eq(TransResultStatus.SUCCESS)
        )).thenReturn(Optional.empty());

        // Act
        boolean result = baofooZLContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
        verify(paymentTransRepository, times(1)).getSignContractNoLog(
                eq("user123"),
                eq("1234567890"),
                eq(ThirdPartyChannel.BAOFOOPAYZL),
                eq(TransResultStatus.SUCCESS)
        );
    }

    @Test
    void testIsSupportV2_InvalidSignContractRecord() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("user123");
        form.setCardNo("1234567890");

        PaymentTransInfo paymentTransInfo = mock(PaymentTransInfo.class);
        PaymentTransInfo.Extend extend = mock(PaymentTransInfo.Extend.class);
        PaymentTransInfo.SignContractNoLog signContractNoLog = mock(PaymentTransInfo.SignContractNoLog.class);

        when(configs.getBfpayCount()).thenReturn(3);
        when(transLogRepository.countTransLog(
                eq(ThirdPartyChannel.BAOFOOPAYZL.toString()),
                eq("1234567890"),
                eq(TransResultStatus.FAILED.toString()),
                any(Date.class)
        )).thenReturn(2);

        when(paymentTransRepository.getSignContractNoLog(
                eq("user123"),
                eq("1234567890"),
                eq(ThirdPartyChannel.BAOFOOPAYZL),
                eq(TransResultStatus.SUCCESS)
        )).thenReturn(Optional.of(paymentTransInfo));

        when(paymentTransInfo.fetchExtend()).thenReturn(extend);
        when(extend.getSignContractNoLog()).thenReturn(signContractNoLog);
        when(signContractNoLog.getContractNo()).thenReturn("");

        // Act
        boolean result = baofooZLContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
    }

    @Test
    void testIsSupportV2_SuccessfulCase() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("user123");
        form.setCardNo("1234567890");

        PaymentTransInfo paymentTransInfo = mock(PaymentTransInfo.class);
        PaymentTransInfo.Extend extend = mock(PaymentTransInfo.Extend.class);
        PaymentTransInfo.SignContractNoLog signContractNoLog = mock(PaymentTransInfo.SignContractNoLog.class);

        when(configs.getBfpayCount()).thenReturn(3);
        when(transLogRepository.countTransLog(
                eq(ThirdPartyChannel.BAOFOOPAYZL.toString()),
                eq("1234567890"),
                eq(TransResultStatus.FAILED.toString()),
                any(Date.class)
        )).thenReturn(2);

        when(paymentTransRepository.getSignContractNoLog(
                eq("user123"),
                eq("1234567890"),
                eq(ThirdPartyChannel.BAOFOOPAYZL),
                eq(TransResultStatus.SUCCESS)
        )).thenReturn(Optional.of(paymentTransInfo));

        when(paymentTransInfo.fetchExtend()).thenReturn(extend);
        when(extend.getSignContractNoLog()).thenReturn(signContractNoLog);
        when(signContractNoLog.getContractNo()).thenReturn("valid-contract-no");

        // Act
        boolean result = baofooZLContractPay.isSupportV2(form);

        // Assert
        assertTrue(result);
        verify(paymentTransInfo, times(1)).fetchExtend();
        verify(extend, times(1)).getSignContractNoLog();
        verify(signContractNoLog, times(1)).getContractNo();
    }
}
