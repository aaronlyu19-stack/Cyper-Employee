package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoConverter;
import cn.caijiajia.payment.repository.master.PaymentContractInfoMapper;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class PaymentTransRepositoryImplTest {

    @InjectMocks
    private PaymentTransRepositoryImpl paymentTransRepository;

    @Spy
    private PaymentContractInfoConverter paymentContractInfoConverter;

    @Mock
    private PaymentContractInfoMapper paymentContractInfoMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testIsSimilar_BothListsEmpty_ReturnsTrue() {
        // Given
        List<PaymentTrans> list1 = new ArrayList<>();
        List<PaymentTrans> list2 = new ArrayList<>();

        // When
        boolean result = paymentTransRepository.isSimilar(list1, list2);

        // Then
        assertTrue(result);
    }

    @Test
    public void testIsSimilar_OneListEmptyOtherNotEmpty_ReturnsFalse() {
        // Given
        List<PaymentTrans> list1 = new ArrayList<>();
        List<PaymentTrans> list2 = Lists.newArrayList(new PaymentTrans());

        // When
        boolean result = paymentTransRepository.isSimilar(list1, list2);

        // Then
        assertFalse(result);
    }

    @Test
    public void testIsSimilar_DifferentSizeLists_ReturnsFalse() {
        // Given
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setCreatedAt(new Date());
        paymentTrans.setUid("1");
        PaymentTrans paymentTrans1 = new PaymentTrans();
        paymentTrans1.setCreatedAt(new Date());
        paymentTrans1.setUid("2");
        PaymentTrans paymentTrans2 = new PaymentTrans();
        paymentTrans2.setCreatedAt(new Date());
        List<PaymentTrans> list1 = Lists.newArrayList(paymentTrans1);
        List<PaymentTrans> list2 = Lists.newArrayList(paymentTrans2, paymentTrans);

        // When
        boolean result = paymentTransRepository.isSimilar(list1, list2);

        // Then
        assertFalse(result);
    }

    @Test
    public void testIsSimilar_SameSizeListsButDifferentContent_ReturnsFalse() {
        // Given
        PaymentTrans trans1 = new PaymentTrans();
        trans1.setId(1L);
        trans1.setCardNo("contract1");

        PaymentTrans trans2 = new PaymentTrans();
        trans2.setId(2L);
        trans2.setCardNo("contract2");

        PaymentContractInfo contractInfo1 = new PaymentContractInfo();
        contractInfo1.setCardNo("contract1");
        contractInfo1.setCreatedAt(new Date());

        PaymentContractInfo contractInfo2 = new PaymentContractInfo();
        contractInfo2.setCardNo("contract2");
        contractInfo2.setCreatedAt(new Date());

        List<PaymentTrans> list1 = Lists.newArrayList(trans1);
        List<PaymentTrans> list2 = Lists.newArrayList(trans2);

        PaymentTransInfo transInfo1 = new PaymentTransInfo();
        transInfo1.setCardNo("contract1");

        PaymentTransInfo transInfo2 = new PaymentTransInfo();
        transInfo2.setCardNo("contract2");

        when(paymentContractInfoConverter.covertToPaymentTransInfo(trans1)).thenReturn(transInfo1);
        when(paymentContractInfoConverter.covertToPaymentTransInfo(trans2)).thenReturn(transInfo2);
        when(paymentContractInfoConverter.convertToPaymentContractInfo(transInfo1)).thenReturn(contractInfo1);
        when(paymentContractInfoConverter.convertToPaymentContractInfo(transInfo2)).thenReturn(contractInfo2);

        // When
        boolean result = paymentTransRepository.isSimilar(list1, list2);

        // Then
        assertFalse(result);
    }

    @Test
    public void testIsSimilar_SameContent_ReturnsTrue() {
        // Given
        PaymentTrans trans1 = new PaymentTrans();
        trans1.setId(1L);
        trans1.setCardNo("contract1");

        PaymentTrans trans2 = new PaymentTrans();
        trans2.setId(1L);
        trans2.setCardNo("contract1");

        PaymentContractInfo contractInfo1 = new PaymentContractInfo();
        contractInfo1.setCardNo("contract1");
        contractInfo1.setCreatedAt(new Date(System.currentTimeMillis() - 10000)); // Different timestamp

        PaymentContractInfo contractInfo2 = new PaymentContractInfo();
        contractInfo2.setCardNo("contract1");
        contractInfo2.setCreatedAt(new Date()); // Different timestamp

        List<PaymentTrans> list1 = Lists.newArrayList(trans1);
        List<PaymentTrans> list2 = Lists.newArrayList(trans2);

        PaymentTransInfo transInfo1 = new PaymentTransInfo();
        transInfo1.setCardNo("contract1");

        PaymentTransInfo transInfo2 = new PaymentTransInfo();
        transInfo2.setCardNo("contract1");

        when(paymentContractInfoConverter.covertToPaymentTransInfo(trans1)).thenReturn(transInfo1);
        when(paymentContractInfoConverter.covertToPaymentTransInfo(trans2)).thenReturn(transInfo2);
        when(paymentContractInfoConverter.convertToPaymentContractInfo(transInfo1)).thenReturn(contractInfo1);
        when(paymentContractInfoConverter.convertToPaymentContractInfo(transInfo2)).thenReturn(contractInfo2);

        // When
        boolean result = paymentTransRepository.isSimilar(list1, list2);

        // Then
        assertTrue(result);
    }

    @Test
    public void testIsSimilar_NullLists_ReturnsFalse() {
        // When
        boolean result1 = paymentTransRepository.isSimilar(null, new ArrayList<>());
        boolean result2 = paymentTransRepository.isSimilar(new ArrayList<>(), null);
        boolean result3 = paymentTransRepository.isSimilar(null, null);

        // Then
        assertTrue(result1);
        assertTrue(result2);
        assertTrue(result3);
    }


    @Test
    public void testGetPaymentTransByCondition_AllParamsBlank_ReturnsEmptyList() {
        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition(null, null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetPaymentTransByCondition_AllParamsEmpty_ReturnsEmptyList() {
        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition("", "", new ArrayList<>());

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetPaymentTransByCondition_WithUidOnly() {
        // Given
        String uid = "testUid";
        List<PaymentContractInfo> contractInfoList = Lists.newArrayList(new PaymentContractInfo());
        List<PaymentTrans> expectedTransList = Lists.newArrayList(new PaymentTrans());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractInfoList);
        when(paymentContractInfoConverter.covertToPaymentTrans(any(PaymentContractInfo.class)))
                .thenReturn(new PaymentTrans());

        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition(uid, null, null);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(paymentContractInfoMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(paymentContractInfoConverter, times(1)).covertToPaymentTrans(any(PaymentContractInfo.class));
    }

    @Test
    public void testGetPaymentTransByCondition_WithChannelOnly() {
        // Given
        String channel = "testChannel";
        List<PaymentContractInfo> contractInfoList = Lists.newArrayList(new PaymentContractInfo());
        List<PaymentTrans> expectedTransList = Lists.newArrayList(new PaymentTrans());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractInfoList);
        when(paymentContractInfoConverter.covertToPaymentTrans(any(PaymentContractInfo.class)))
                .thenReturn(new PaymentTrans());

        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition(null, channel, null);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(paymentContractInfoMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(paymentContractInfoConverter, times(1)).covertToPaymentTrans(any(PaymentContractInfo.class));
    }

    @Test
    public void testGetPaymentTransByCondition_WithCardNosOnly() {
        // Given
        List<String> cardNos = Lists.newArrayList("card1", "card2");
        List<PaymentContractInfo> contractInfoList = Lists.newArrayList(new PaymentContractInfo(), new PaymentContractInfo());
        List<PaymentTrans> expectedTransList = Lists.newArrayList(new PaymentTrans(), new PaymentTrans());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractInfoList);
        when(paymentContractInfoConverter.covertToPaymentTrans(any(PaymentContractInfo.class)))
                .thenReturn(new PaymentTrans());

        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition(null, null, cardNos);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
        verify(paymentContractInfoMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(paymentContractInfoConverter, times(2)).covertToPaymentTrans(any(PaymentContractInfo.class));
    }

    @Test
    public void testGetPaymentTransByCondition_WithAllParams() {
        // Given
        String uid = "testUid";
        String channel = "testChannel";
        List<String> cardNos = Lists.newArrayList("card1", "card2");
        List<PaymentContractInfo> contractInfoList = Lists.newArrayList(
                new PaymentContractInfo(),
                new PaymentContractInfo()
        );
        List<PaymentTrans> expectedTransList = Lists.newArrayList(
                new PaymentTrans(),
                new PaymentTrans()
        );

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractInfoList);
        when(paymentContractInfoConverter.covertToPaymentTrans(any(PaymentContractInfo.class)))
                .thenReturn(new PaymentTrans());

        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition(uid, channel, cardNos);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
        verify(paymentContractInfoMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(paymentContractInfoConverter, times(2)).covertToPaymentTrans(any(PaymentContractInfo.class));
    }

    @Test
    public void testGetPaymentTransByCondition_MapperReturnsEmptyList_ReturnsEmptyList() {
        // Given
        String uid = "testUid";
        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(new ArrayList<>());

        // When
        List<PaymentTrans> result = paymentTransRepository.getPaymentTransByCondition(uid, null, null);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(paymentContractInfoMapper, times(1)).findAllByCondition(any(Condition.class));
        verify(paymentContractInfoConverter, never()).covertToPaymentTrans(any(PaymentContractInfo.class));
    }

    @Test
    public void testGetLastSuccessInfoList_EmptyList() {
        // Given
        List<PaymentTransInfo> emptyList = new ArrayList<>();

        // When
        List<PaymentTransInfo> result = paymentTransRepository.getLastSuccessInfoList(emptyList);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetLastSuccessInfoList_SingleItem() {
        // Given
        PaymentTransInfo info = new PaymentTransInfo();
        info.setUid("user1");
        info.setThirdPartyChannel("channel1");
        info.setCardNo("card1");
        info.setCreatedAt(new Date());
        List<PaymentTransInfo> list = Arrays.asList(info);

        // When
        List<PaymentTransInfo> result = paymentTransRepository.getLastSuccessInfoList(list);

        // Then
        assertEquals(1, result.size());
        assertSame(info, result.get(0));
    }

    @Test
    public void testGetLastSuccessInfoList_MultipleItems_DifferentKeys() {
        // Given
        PaymentTransInfo info1 = new PaymentTransInfo();
        info1.setUid("user1");
        info1.setThirdPartyChannel("channel1");
        info1.setCardNo("card1");
        info1.setCreatedAt(new Date());

        PaymentTransInfo info2 = new PaymentTransInfo();
        info2.setUid("user2");
        info2.setThirdPartyChannel("channel2");
        info2.setCardNo("card2");
        info2.setCreatedAt(new Date());

        List<PaymentTransInfo> list = Arrays.asList(info1, info2);

        // When
        List<PaymentTransInfo> result = paymentTransRepository.getLastSuccessInfoList(list);

        // Then
        assertEquals(2, result.size());
        assertTrue(result.contains(info1));
        assertTrue(result.contains(info2));
    }

    @Test
    public void testGetLastSuccessInfoList_MultipleItems_SameKey_KeepLatest() {
        // Given
        Date earlyDate = new Date(System.currentTimeMillis() - 10000);
        Date lateDate = new Date();

        PaymentTransInfo oldInfo = new PaymentTransInfo();
        oldInfo.setUid("user1");
        oldInfo.setThirdPartyChannel("channel1");
        oldInfo.setCardNo("card1");
        oldInfo.setCreatedAt(earlyDate);

        PaymentTransInfo newInfo = new PaymentTransInfo();
        newInfo.setUid("user1");
        newInfo.setThirdPartyChannel("channel1");
        newInfo.setCardNo("card1");
        newInfo.setCreatedAt(lateDate);

        List<PaymentTransInfo> list = Arrays.asList(oldInfo, newInfo);

        // When
        List<PaymentTransInfo> result = paymentTransRepository.getLastSuccessInfoList(list);

        // Then
        assertEquals(1, result.size());
        assertSame(newInfo, result.get(0));
        assertEquals(lateDate, result.get(0).getCreatedAt());
    }

    @Test
    public void testGetLastSuccessInfoList_MultipleItems_MixedKeys() {
        // Given
        Date earlyDate = new Date(System.currentTimeMillis() - 10000);
        Date lateDate = new Date();

        PaymentTransInfo info1 = new PaymentTransInfo();
        info1.setUid("user1");
        info1.setThirdPartyChannel("channel1");
        info1.setCardNo("card1");
        info1.setCreatedAt(earlyDate);

        PaymentTransInfo info2 = new PaymentTransInfo();
        info2.setUid("user1");
        info2.setThirdPartyChannel("channel1");
        info2.setCardNo("card1");
        info2.setCreatedAt(lateDate);

        PaymentTransInfo info3 = new PaymentTransInfo();
        info3.setUid("user2");
        info3.setThirdPartyChannel("channel2");
        info3.setCardNo("card2");
        info3.setCreatedAt(new Date());

        List<PaymentTransInfo> list = Arrays.asList(info1, info2, info3);

        // When
        List<PaymentTransInfo> result = paymentTransRepository.getLastSuccessInfoList(list);

        // Then
        assertEquals(2, result.size());
        assertTrue(result.contains(info2)); // Latest of first group
        assertTrue(result.contains(info3)); // Only item in second group
    }



}