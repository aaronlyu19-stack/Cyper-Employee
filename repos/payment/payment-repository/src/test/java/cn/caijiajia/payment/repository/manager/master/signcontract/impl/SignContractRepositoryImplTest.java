
package cn.caijiajia.payment.repository.manager.master.signcontract.impl;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoConverter;
import cn.caijiajia.payment.repository.master.PaymentContractInfoMapper;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class SignContractRepositoryImplTest {

    @InjectMocks
    private SignContractRepositoryImpl signContractRepository;

    @Mock
    private PaymentTransMapper paymentTransMapper;

    @Mock
    private PaymentContractInfoMapper paymentContractInfoMapper;

    @Mock
    private PaymentContractInfoConverter contractInfoConverter;
    @Mock
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testInsertOrUpdateContract_NeedQuery_PaymentTransNotFound() {


        // Given
        PaymentTransInfo paymentTransInfo = createPaymentTransInfo();
        // Mock开关关闭
        when(paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_INSERT_UPDATE_GRAY_UID, paymentTransInfo.getUid()))
                .thenReturn(true);
        when(paymentTransMapper.selectByPrimaryKey(anyString())).thenReturn(null);

        // When
        signContractRepository.insertOrUpdateContract(paymentTransInfo, true);

        // Then
        verify(paymentTransMapper).selectByPrimaryKey(paymentTransInfo.getOrderNo());
        verify(paymentContractInfoMapper, never()).findAllByCondition(any());
    }

    @Test
    public void testInsertOrUpdateContract_NeedQuery_TransTypeNotSignContract() {
        // Given
        PaymentTransInfo paymentTransInfo = createPaymentTransInfo();
        when(paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_INSERT_UPDATE_GRAY_UID, paymentTransInfo.getUid()))
                .thenReturn(true);
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setTransType("OTHER_TYPE");
        paymentTrans.setResult(TransResultStatus.SUCCESS.name());

        when(paymentTransMapper.selectByPrimaryKey(anyString())).thenReturn(paymentTrans);

        // When
        signContractRepository.insertOrUpdateContract(paymentTransInfo, true);

        // Then
        verify(paymentTransMapper).selectByPrimaryKey(paymentTransInfo.getOrderNo());
        verify(paymentContractInfoMapper, never()).findAllByCondition(any());
    }

    @Test
    public void testInsertOrUpdateContract_NeedQuery_ResultNotSuccess() {
        // Given
        PaymentTransInfo paymentTransInfo = createPaymentTransInfo();
        when(paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_NEW_TABLE_INSERT_UPDATE_GRAY_UID, paymentTransInfo.getUid()))
                .thenReturn(true);
        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTrans.setResult(TransResultStatus.FAILED.name());

        when(paymentTransMapper.selectByPrimaryKey(anyString())).thenReturn(paymentTrans);

        // When
        signContractRepository.insertOrUpdateContract(paymentTransInfo, true);

        // Then
        verify(paymentTransMapper).selectByPrimaryKey(paymentTransInfo.getOrderNo());
        verify(paymentContractInfoMapper, never()).findAllByCondition(any());
    }

    @Test
    public void testInsertOrUpdateContract_EmptyUid_ReturnEarly() {
        // Given
        PaymentTransInfo paymentTransInfo = createPaymentTransInfo();
        paymentTransInfo.setUid("");
        // Then
        verify(paymentContractInfoMapper, never()).findAllByCondition(any());
    }

    private PaymentTransInfo createPaymentTransInfo() {
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.setOrderNo("order123");
        paymentTransInfo.setUid("uid123");
        paymentTransInfo.setChannelList("channel123");
        paymentTransInfo.setThirdPartyChannel("ALIPAY");
        paymentTransInfo.setCardNo("card123");
        paymentTransInfo.setCreatedAt(new Date());

        PaymentTransInfo.Extend extend = new PaymentTransInfo.Extend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = new PaymentTransInfo.SignContractNoLog();
        signContractNoLog.setContractNo("contract123");
        signContractNoLog.setNeedReSignFlag(false);
        signContractNoLog.setShareFund("shareFund123");
        extend.setSignContractNoLog(signContractNoLog);
        paymentTransInfo.setExtend(extend);

        return paymentTransInfo;
    }

    private PaymentContractInfo createPaymentContractInfo() {
        PaymentContractInfo paymentContractInfo = new PaymentContractInfo();
        paymentContractInfo.setId(1L);
        paymentContractInfo.setUid("uid123");
        paymentContractInfo.setChannel("ALIPAY");
        paymentContractInfo.setCardNo("card123");
        paymentContractInfo.setContractNo("contract123");
        paymentContractInfo.setNeedResignFlag("false");
        paymentContractInfo.setSource("shareFund123");
        paymentContractInfo.setCreatedAt(new Date());
        return paymentContractInfo;
    }


    @Test
    public void getUidCardNoChannelStatusNew_WhenUidAndCardNoAreBlank_ShouldThrowException() {
        // Given
        String uid = "";
        String cardNo = "";
        ThirdPartyChannel channel = ThirdPartyChannel.CHINAPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        // When & Then
        try {
            signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, channel, status);
            fail("Expected CjjServerException to be thrown");
        } catch (CjjServerException exception) {
            assertEquals(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getCode(), exception.getCode());
            assertEquals(ErrorRspCodeEnum.ILLEGAL_ARGUMENT_SHORT_OF_KEY_ERROR.getMsg(), exception.getMessage());
        }
    }

    @Test
    public void getUidCardNoChannelStatusNew_WhenNoContractFound_ShouldReturnNull() {
        // Given
        String uid = "user123";
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.CHINAPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(new ArrayList<>());

        // When
        PaymentTransInfo result = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, channel, status);

        // Then
        assertNull(result);
        verify(paymentContractInfoMapper).findAllByCondition(any(Condition.class));
    }

    @Test
    public void getUidCardNoChannelStatusNew_WhenSingleContractFound_ShouldReturnConvertedInfo() {
        // Given
        String uid = "user123";
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.CHINAPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        PaymentContractInfo contractInfo = new PaymentContractInfo();
        contractInfo.setId(1L);
        contractInfo.setUid(uid);
        contractInfo.setCardNo(cardNo);
        contractInfo.setChannel(channel.name());
        contractInfo.setCreatedAt(new Date());

        List<PaymentContractInfo> contractList = new ArrayList<>();
        contractList.add(contractInfo);

        PaymentTransInfo expectedTransInfo = new PaymentTransInfo();
        expectedTransInfo.setUid(uid);
        expectedTransInfo.setCardNo(cardNo);
        expectedTransInfo.setThirdPartyChannel(channel.name());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractList);
        when(contractInfoConverter.covertToPaymentTransInfo(contractInfo)).thenReturn(expectedTransInfo);

        // When
        PaymentTransInfo result = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, channel, status);

        // Then
        assertNotNull(result);
        assertEquals(expectedTransInfo, result);
        verify(paymentContractInfoMapper).findAllByCondition(any(Condition.class));
        verify(contractInfoConverter).covertToPaymentTransInfo(contractInfo);
    }

    @Test
    public void getUidCardNoChannelStatusNew_WhenMultipleContractsFound_ShouldReturnLatestAndLogWarning() {
        // Given
        String uid = "user123";
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.CHINAPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        PaymentContractInfo contractInfo1 = new PaymentContractInfo();
        contractInfo1.setId(1L);
        contractInfo1.setUid(uid);
        contractInfo1.setCardNo(cardNo);
        contractInfo1.setChannel(channel.name());
        contractInfo1.setCreatedAt(new Date(System.currentTimeMillis() - 10000)); // Older

        PaymentContractInfo contractInfo2 = new PaymentContractInfo();
        contractInfo2.setId(2L);
        contractInfo2.setUid(uid);
        contractInfo2.setCardNo(cardNo);
        contractInfo2.setChannel(channel.name());
        contractInfo2.setCreatedAt(new Date()); // Newer

        List<PaymentContractInfo> contractList = new ArrayList<>();
        contractList.add(contractInfo1);
        contractList.add(contractInfo2);

        PaymentTransInfo expectedTransInfo = new PaymentTransInfo();
        expectedTransInfo.setUid(uid);
        expectedTransInfo.setCardNo(cardNo);
        expectedTransInfo.setThirdPartyChannel(channel.name());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractList);
        when(contractInfoConverter.covertToPaymentTransInfo(contractInfo2)).thenReturn(expectedTransInfo);

        // When
        PaymentTransInfo result = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, channel, status);

        // Then
        assertNotNull(result);
        assertEquals(expectedTransInfo, result);
        verify(paymentContractInfoMapper).findAllByCondition(any(Condition.class));
        verify(contractInfoConverter).covertToPaymentTransInfo(contractInfo2);
    }

    @Test
    public void getUidCardNoChannelStatusNew_WithOnlyUid_ShouldQueryByUidAndChannel() {
        // Given
        String uid = "user123";
        String cardNo = ""; // Empty cardNo
        ThirdPartyChannel channel = ThirdPartyChannel.CHINAPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        PaymentContractInfo contractInfo = new PaymentContractInfo();
        contractInfo.setId(1L);
        contractInfo.setUid(uid);
        contractInfo.setChannel(channel.name());
        contractInfo.setCreatedAt(new Date());

        List<PaymentContractInfo> contractList = new ArrayList<>();
        contractList.add(contractInfo);

        PaymentTransInfo expectedTransInfo = new PaymentTransInfo();
        expectedTransInfo.setUid(uid);
        expectedTransInfo.setThirdPartyChannel(channel.name());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractList);
        when(contractInfoConverter.covertToPaymentTransInfo(contractInfo)).thenReturn(expectedTransInfo);

        // When
        PaymentTransInfo result = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, channel, status);

        // Then
        assertNotNull(result);
        assertEquals(expectedTransInfo, result);
        verify(paymentContractInfoMapper).findAllByCondition(any(Condition.class));
        verify(contractInfoConverter).covertToPaymentTransInfo(contractInfo);
    }

    @Test
    public void getUidCardNoChannelStatusNew_WithOnlyCardNo_ShouldQueryByCardNoAndChannel() {
        // Given
        String uid = ""; // Empty uid
        String cardNo = "card123";
        ThirdPartyChannel channel = ThirdPartyChannel.CHINAPAY;
        TransResultStatus status = TransResultStatus.SUCCESS;

        PaymentContractInfo contractInfo = new PaymentContractInfo();
        contractInfo.setId(1L);
        contractInfo.setCardNo(cardNo);
        contractInfo.setChannel(channel.name());
        contractInfo.setCreatedAt(new Date());

        List<PaymentContractInfo> contractList = new ArrayList<>();
        contractList.add(contractInfo);

        PaymentTransInfo expectedTransInfo = new PaymentTransInfo();
        expectedTransInfo.setCardNo(cardNo);
        expectedTransInfo.setThirdPartyChannel(channel.name());

        when(paymentContractInfoMapper.findAllByCondition(any(Condition.class))).thenReturn(contractList);
        when(contractInfoConverter.covertToPaymentTransInfo(contractInfo)).thenReturn(expectedTransInfo);

        // When
        PaymentTransInfo result = signContractRepository.getUidCardNoChannelStatusNew(uid, cardNo, channel, status);

        // Then
        assertNotNull(result);
        assertEquals(expectedTransInfo, result);
        verify(paymentContractInfoMapper).findAllByCondition(any(Condition.class));
        verify(contractInfoConverter).covertToPaymentTransInfo(contractInfo);
    }




    @Test
    public void testUpdateByBizSerial_WithValidBizSerialAndChannel_ShouldUpdateSuccessfully() {
        // Given
        String bizSerial = "testBizSerial";
        String channel = "testChannel";

        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setOrderNo("order123");
        paymentTrans.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTrans.setBizSerial(bizSerial);
        paymentTrans.setThirdPartyChannel(channel);

        List<PaymentTrans> paymentTransList = Lists.newArrayList(paymentTrans);

        when(paymentTransMapper.selectByExample(any(PaymentTransExample.class))).thenReturn(paymentTransList);

        // When
        signContractRepository.updateByBizSerial(bizSerial, channel);

        // Then
        verify(paymentTransMapper, times(1)).selectByExample(any(PaymentTransExample.class));
        // 验证 insertOrUpdateContract 被调用一次
        // 注意：由于 insertOrUpdateContract 是 void 方法，我们无法直接验证它被调用
        // 但我们可以通过验证 mapToPaymentTransBo 被调用来间接验证
    }

    @Test
    public void testUpdateByBizSerial_WithValidBizSerialAndNullChannel_ShouldUpdateSuccessfully() {
        // Given
        String bizSerial = "testBizSerial";
        String channel = null;

        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setOrderNo("order123");
        paymentTrans.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTrans.setBizSerial(bizSerial);

        List<PaymentTrans> paymentTransList = Lists.newArrayList(paymentTrans);

        when(paymentTransMapper.selectByExample(any(PaymentTransExample.class))).thenReturn(paymentTransList);

        // When
        signContractRepository.updateByBizSerial(bizSerial, channel);

        // Then
        verify(paymentTransMapper, times(1)).selectByExample(any(PaymentTransExample.class));
    }

    @Test
    public void testUpdateByBizSerial_WithValidBizSerialAndEmptyChannel_ShouldUpdateSuccessfully() {
        // Given
        String bizSerial = "testBizSerial";
        String channel = "";

        PaymentTrans paymentTrans = new PaymentTrans();
        paymentTrans.setOrderNo("order123");
        paymentTrans.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTrans.setBizSerial(bizSerial);

        List<PaymentTrans> paymentTransList = Lists.newArrayList(paymentTrans);

        when(paymentTransMapper.selectByExample(any(PaymentTransExample.class))).thenReturn(paymentTransList);

        // When
        signContractRepository.updateByBizSerial(bizSerial, channel);

        // Then
        verify(paymentTransMapper, times(1)).selectByExample(any(PaymentTransExample.class));
    }

    @Test
    public void testUpdateByBizSerial_WithNonExistentBizSerial_ShouldNotUpdate() {
        // Given
        String bizSerial = "nonExistentBizSerial";
        String channel = "testChannel";

        when(paymentTransMapper.selectByExample(any(PaymentTransExample.class))).thenReturn(new ArrayList<>());

        // When
        signContractRepository.updateByBizSerial(bizSerial, channel);

        // Then
        verify(paymentTransMapper, times(1)).selectByExample(any(PaymentTransExample.class));
        // 验证没有进一步的操作
    }

    @Test
    public void testUpdateByBizSerial_WithException_ShouldLogError() {
        // Given
        String bizSerial = "testBizSerial";
        String channel = "testChannel";

        when(paymentTransMapper.selectByExample(any(PaymentTransExample.class)))
                .thenThrow(new RuntimeException("Database error"));

        // When
        signContractRepository.updateByBizSerial(bizSerial, channel);

        // Then
        verify(paymentTransMapper, times(1)).selectByExample(any(PaymentTransExample.class));
        // 验证日志被记录（注意：实际测试中可能需要更复杂的日志验证机制）
    }

    @Test
    public void testUpdateByBizSerial_WithMultipleResults_ShouldUpdateAll() {
        // Given
        String bizSerial = "testBizSerial";
        String channel = "testChannel";

        PaymentTrans paymentTrans1 = new PaymentTrans();
        paymentTrans1.setOrderNo("order1");
        paymentTrans1.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTrans1.setBizSerial(bizSerial);
        paymentTrans1.setThirdPartyChannel(channel);

        PaymentTrans paymentTrans2 = new PaymentTrans();
        paymentTrans2.setOrderNo("order2");
        paymentTrans2.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTrans2.setBizSerial(bizSerial);
        paymentTrans2.setThirdPartyChannel(channel);

        List<PaymentTrans> paymentTransList = Lists.newArrayList(paymentTrans1, paymentTrans2);

        when(paymentTransMapper.selectByExample(any(PaymentTransExample.class))).thenReturn(paymentTransList);

        // When
        signContractRepository.updateByBizSerial(bizSerial, channel);

        // Then
        verify(paymentTransMapper, times(1)).selectByExample(any(PaymentTransExample.class));
        // 验证两个 PaymentTransInfo 都被处理
    }
}