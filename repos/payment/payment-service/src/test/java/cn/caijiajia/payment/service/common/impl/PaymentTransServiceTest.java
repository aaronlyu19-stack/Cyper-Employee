package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.PaymentTransService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentTransServiceTest {

    @Mock
    private HbCodeConvertService hbCodeConvertService;

    @Mock
    private PaymentTransMapper paymentTransMapper;

    @InjectMocks
    private PaymentTransService paymentTransService;

    @Test
    public void testFreshPaymentTransHbCode_WhenPaymentTransIsNull() {
        // Arrange
        PaymentTrans paymentTrans = null;

        // Act
        paymentTransService.freshPaymentTransHbCode(paymentTrans);

        // Assert
        verifyNoInteractions(hbCodeConvertService);
        verifyNoInteractions(paymentTransMapper);
    }

    @Test
    public void testFreshPaymentTransHbCode_WhenHbCodeIsNotNull() {
        // Arrange
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setHbCode(100);
        paymentTrans.setResult("SUCCESS");

        // Act
        paymentTransService.freshPaymentTransHbCode(paymentTrans);

        // Assert
        verifyNoInteractions(hbCodeConvertService);
        verifyNoInteractions(paymentTransMapper);
    }

    @Test
    public void testFreshPaymentTransHbCode_WhenResultIsBlank() {
        // Arrange
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setHbCode(null);
        paymentTrans.setResult("");

        // Act
        paymentTransService.freshPaymentTransHbCode(paymentTrans);

        // Assert
        verifyNoInteractions(hbCodeConvertService);
        verifyNoInteractions(paymentTransMapper);
    }

    @Test
    public void testFreshPaymentTransHbCode_WhenSuccessResultAndHbCodeNotNull() {
        // Arrange
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setHbCode(null);
        paymentTrans.setResult("SUCCESS");
        paymentTrans.setThirdPartyMessage("message");
        paymentTrans.setUid("uid");
        paymentTrans.setBizSerial("serial");
        paymentTrans.setThirdPartyChannel("channel");

        when(hbCodeConvertService.getHbCodeByThirdPartyMessage(
                TransResultStatus.SUCCESS, "message", "uid", "serial", "channel"))
                .thenReturn(200);

        // Act
        paymentTransService.freshPaymentTransHbCode(paymentTrans);

        // Assert
        assertEquals(200, paymentTrans.getHbCode());
        verify(paymentTransMapper, never()).updateByPrimaryKeySelective(any());
    }

    @Test
    public void testFreshPaymentTransHbCode_WhenFailedResultAndHbCodeNotNull() {
        // Arrange
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setHbCode(null);
        paymentTrans.setResult("FAILED");
        paymentTrans.setThirdPartyMessage("message");
        paymentTrans.setUid("uid");
        paymentTrans.setBizSerial("serial");
        paymentTrans.setThirdPartyChannel("channel");

        when(hbCodeConvertService.getHbCodeByThirdPartyMessage(
                TransResultStatus.FAILED, "message", "uid", "serial", "channel"))
                .thenReturn(500);

        // Act
        paymentTransService.freshPaymentTransHbCode(paymentTrans);

        // Assert
        assertEquals(500, paymentTrans.getHbCode());
        verify(paymentTransMapper).updateByPrimaryKeySelective(paymentTrans);
    }

    @Test
    public void testFreshPaymentTransHbCode_WhenFailedResultAndHbCodeNull() {
        // Arrange
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setHbCode(null);
        paymentTrans.setResult("FAILED");
        paymentTrans.setThirdPartyMessage("message");
        paymentTrans.setUid("uid");
        paymentTrans.setBizSerial("serial");
        paymentTrans.setThirdPartyChannel("channel");

        when(hbCodeConvertService.getHbCodeByThirdPartyMessage(
                TransResultStatus.FAILED, "message", "uid", "serial", "channel"))
                .thenReturn(null);

        // Act
        paymentTransService.freshPaymentTransHbCode(paymentTrans);

        // Assert
        assertNull(paymentTrans.getHbCode());
        verify(paymentTransMapper, never()).updateByPrimaryKeySelective(any());
    }
}
