package cn.caijiajia.payment.service.paychannel.suningpay;


import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.SingContractProtocolInfo;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SuNingContractPayImplTest {

    @Mock
    private ISignContractService signContractService;

    @InjectMocks
    private SuNingContractPayImpl suNingContractPay;

    @Test
    void isSupportV2_WhenSignContractInfoBoIsNull_ShouldReturnFalse() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("123");
        form.setEntityTypeEnum(EntityTypeEnum.SH);
        form.setCardNo("1234567890");

        when(signContractService.getUidCardNoChannelStatus(
                any(EntityTypeEnum.class),
                anyString(),
                anyString(),
                eq(ThirdPartyChannel.SUNINGPAY),
                eq(TransResultStatus.SUCCESS)))
                .thenReturn(null);

        // Act
        boolean result = suNingContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
        verify(signContractService).getUidCardNoChannelStatus(
                form.getEntityTypeEnum(),
                form.getUid(),
                form.getCardNo(),
                ThirdPartyChannel.SUNINGPAY,
                TransResultStatus.SUCCESS);
    }

    @Test
    void isSupportV2_WhenContractNoIsBlank_ShouldReturnFalse() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("123");
        form.setEntityTypeEnum(EntityTypeEnum.SH);
        form.setCardNo("1234567890");

        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        signContractNoLog.setContractNo("");
        signContractNoLog.setSingContractProtocolInfoList(Collections.emptyList());
        signContractInfoBo.setSignContractNoLog(signContractNoLog);

        when(signContractService.getUidCardNoChannelStatus(
                any(EntityTypeEnum.class),
                anyString(),
                anyString(),
                eq(ThirdPartyChannel.SUNINGPAY),
                eq(TransResultStatus.SUCCESS)))
                .thenReturn(signContractInfoBo);

        // Act
        boolean result = suNingContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
    }

    @Test
    void isSupportV2_WhenProtocolInfoListIsEmpty_ShouldReturnFalse() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("123");
        form.setEntityTypeEnum(EntityTypeEnum.SH);
        form.setCardNo("1234567890");

        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        signContractNoLog.setContractNo("CONTRACT123");
        signContractNoLog.setSingContractProtocolInfoList(Collections.emptyList());
        signContractInfoBo.setSignContractNoLog(signContractNoLog);

        when(signContractService.getUidCardNoChannelStatus(
                any(EntityTypeEnum.class),
                anyString(),
                anyString(),
                eq(ThirdPartyChannel.SUNINGPAY),
                eq(TransResultStatus.SUCCESS)))
                .thenReturn(signContractInfoBo);

        // Act
        boolean result = suNingContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
    }

    @Test
    void isSupportV2_WhenSignContractNoLogIsNull_ShouldReturnFalse() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("123");
        form.setEntityTypeEnum(EntityTypeEnum.SH);
        form.setCardNo("1234567890");

        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();
        signContractInfoBo.setSignContractNoLog(null);

        when(signContractService.getUidCardNoChannelStatus(
                any(EntityTypeEnum.class),
                anyString(),
                anyString(),
                eq(ThirdPartyChannel.SUNINGPAY),
                eq(TransResultStatus.SUCCESS)))
                .thenReturn(signContractInfoBo);

        // Act
        boolean result = suNingContractPay.isSupportV2(form);

        // Assert
        assertFalse(result);
    }

    @Test
    void isSupportV2_WhenAllConditionsMet_ShouldReturnTrue() {
        // Arrange
        UserPayForm form = new UserPayForm();
        form.setUid("123");
        form.setEntityTypeEnum(EntityTypeEnum.SH);
        form.setCardNo("1234567890");

        SignContractInfoBo signContractInfoBo = new SignContractInfoBo();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        signContractNoLog.setContractNo("CONTRACT123");
        signContractNoLog.setSingContractProtocolInfoList(Collections.singletonList(new SingContractProtocolInfo()));
        signContractInfoBo.setSignContractNoLog(signContractNoLog);

        when(signContractService.getUidCardNoChannelStatus(
                any(EntityTypeEnum.class),
                anyString(),
                anyString(),
                eq(ThirdPartyChannel.SUNINGPAY),
                eq(TransResultStatus.SUCCESS)))
                .thenReturn(signContractInfoBo);

        // Act
        boolean result = suNingContractPay.isSupportV2(form);

        // Assert
        assertTrue(result);
    }
}