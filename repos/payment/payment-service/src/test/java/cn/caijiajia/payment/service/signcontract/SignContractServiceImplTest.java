package cn.caijiajia.payment.service.signcontract;

import cn.caijiajia.payment.client.feign.CardDelegator;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.ReContractSignInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.signcontract.impl.SignContractRepositoryImpl;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.common.impl.PaymentTransServiceImpl;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.signcontract.impl.SignContractServiceImpl;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class SignContractServiceImplTest {

    @Mock
    private SignContractRepositoryImpl signContractRepository;

    @InjectMocks
    private SignContractServiceImpl signContractService;

    @Mock
    private PaymentTransServiceImpl paymentTransService;

    @Mock
    private DecisionServiceFactory decisionServiceFactory;

    @Mock
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Mock
    private CardDelegator cardDelegator;
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testListHbLastUidCardNoSuccess_EmptyResult() {
        // Given
        String uid = "user123";
        String cardNo = "card456";
        when(signContractRepository.listDescLimit(any(QuerySignContractInfoInput.class)))
                .thenReturn(Collections.emptyList());

        // When
        List<SignContractInfoBo> result = signContractService.listHbLastUidCardNoSuccess(uid, cardNo);

        // Then
        assertTrue(CollectionUtils.isEmpty(result));
        verify(signContractRepository).listDescLimit(argThat(input ->
                input.getUid().equals(uid) &&
                        input.getCardNo().equals(cardNo) &&
                        input.getTransResultStatusEnum() == TransResultStatus.SUCCESS
        ));
    }

    @Test
    void testListHbLastUidCardNoSuccess_WithSharedFund() {
        // Given
        String uid = "user123";
        String cardNo = "card456";
        PaymentTransInfo transWithSharedFund = mock(PaymentTransInfo.class);
        PaymentTransInfo.Extend extend = mock(PaymentTransInfo.Extend.class);
        PaymentTransInfo.SignContractNoLog log = mock(PaymentTransInfo.SignContractNoLog.class);

        when(transWithSharedFund.getExtend()).thenReturn(extend);
        when(extend.getSignContractNoLog()).thenReturn(log);
        when(log.getShareFund()).thenReturn("shared");
        when(signContractRepository.listDescLimit(any(QuerySignContractInfoInput.class)))
                .thenReturn(Arrays.asList(transWithSharedFund));

        // When
        List<SignContractInfoBo> result = signContractService.listHbLastUidCardNoSuccess(uid, cardNo);

        // Then
        assertTrue(CollectionUtils.isEmpty(result));
    }

    @Test
    void testListHbLastUidCardNoSuccess_ExceptionHandling() {
        // Given
        String uid = "user123";
        String cardNo = "card456";

        PaymentTransInfo errorTrans = mock(PaymentTransInfo.class);
        when(errorTrans.getExtend()).thenThrow(new RuntimeException("Test exception"));
        when(errorTrans.getOrderNo()).thenReturn("errorOrder");
        when(signContractRepository.listDescLimit(any(QuerySignContractInfoInput.class)))
                .thenReturn(Arrays.asList(errorTrans));

        // When
        List<SignContractInfoBo> result = signContractService.listHbLastUidCardNoSuccess(uid, cardNo);

        // Then
        assertTrue(CollectionUtils.isEmpty(result));
    }

    @Test
    void addReContractSignFlag_WhenPaymentTransInfoIsNull_ShouldDoNothing() {
        // Arrange
        ReContractSignInput input = new ReContractSignInput();
        input.setSignContractOrderNo("order123");
        when(paymentTransService.getByOrderNo("order123")).thenReturn(null);

        // Act
        signContractService.addReContractSignFlag(input);

        // Assert
        verify(paymentTransService, times(1)).getByOrderNo("order123");
        verifyNoMoreInteractions(paymentTransService);
        verifyNoInteractions(decisionServiceFactory);
    }

    @Test
    void getUidCardNoChannelStatus_WhenXdDataTable_ReturnsMappedInfo() {
        // Arrange
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        String uid = "user123";
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.ALIPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        PaymentTransInfo mockTransInfo = new PaymentTransInfo();
        PaymentTransInfo.Extend extend = new PaymentTransInfo.Extend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        extend.setSignContractNoLog(signContractNoLog);
        mockTransInfo.setExtend(extend);

        when(mulEntityDataShardingTableService.useXdDataTable(entityType)).thenReturn(true);
        when(signContractRepository.getUidCardNoChannelStatus(null, cardNo, channel, status))
                .thenReturn(mockTransInfo);

        // Act
        SignContractInfoBo result = signContractService.getUidCardNoChannelStatus(
                entityType, uid, cardNo, channel, status);

        // Assert
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        verify(signContractRepository).getUidCardNoChannelStatus(null, cardNo, channel, status);
    }

    @Test
    void getUidCardNoChannelStatus_WhenNotXdDataTable_ReturnsMappedInfo() {
        // Arrange
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        String uid = "user123";
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.ALIPAY;
        TransResultStatus status = TransResultStatus.UNKNOWN;

        PaymentTransInfo mockTransInfo = new PaymentTransInfo();
        PaymentTransInfo.Extend extend = new PaymentTransInfo.Extend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        extend.setSignContractNoLog(signContractNoLog);
        mockTransInfo.setExtend(extend);

        when(mulEntityDataShardingTableService.useXdDataTable(entityType)).thenReturn(false);
        when(signContractRepository.getUidCardNoChannelStatus(uid, cardNo, channel, status))
                .thenReturn(mockTransInfo);

        // Act
        SignContractInfoBo result = signContractService.getUidCardNoChannelStatus(
                entityType, uid, cardNo, channel, status);

        // Assert
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        verify(signContractRepository).getUidCardNoChannelStatus(uid, cardNo, channel, status);
    }

    @Test
    void getUidCardNoChannelStatus_WhenNoTransInfoFound_ReturnsNull() {
        // Arrange
        EntityTypeEnum entityType = EntityTypeEnum.XD;
        String uid = "user123";
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.ALLINPAY;
        TransResultStatus status = TransResultStatus.FAILED;

        when(mulEntityDataShardingTableService.useXdDataTable(entityType)).thenReturn(false);
        when(signContractRepository.getUidCardNoChannelStatus(uid, cardNo, channel, status))
                .thenReturn(null);

        // Act
        SignContractInfoBo result = signContractService.getUidCardNoChannelStatus(
                entityType, uid, cardNo, channel, status);

        // Assert
        assertNull(result);
    }

    @Test
    void testSort() {
        Date today = new Date();
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setCreatedAt(today);
        paymentTransInfo.setId(1L);
        PaymentTransInfo paymentTransInfo2 = new PaymentTransInfo();
        paymentTransInfo2.setCreatedAt(DateUtils.addHours(today, 1));
        paymentTransInfo2.setId(2L);
        PaymentTransInfo paymentTransInfo3 = new PaymentTransInfo();
        paymentTransInfo3.setCreatedAt(DateUtils.addDays(today, -1));
        paymentTransInfo3.setId(3L);

        List<PaymentTransInfo> paymentTransInfos = Lists.newArrayList(paymentTransInfo, paymentTransInfo2, paymentTransInfo3);
        System.out.println(JSONObject.toJSONString(paymentTransInfos));
        paymentTransInfos = paymentTransInfos.stream()
                .sorted(Comparator.comparing(PaymentTransInfo::getCreatedAt).reversed())
                .collect(Collectors.toList());
        System.out.println(JSONObject.toJSONString(paymentTransInfos));

        assertEquals(2, paymentTransInfos.get(0).getId());
    }

}
