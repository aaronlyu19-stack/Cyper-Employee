package cn.caijiajia.payment.repository.dto.converter;

import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.PaymentContractInfo;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class PaymentContractInfoConverterTest {
    @InjectMocks
    private PaymentContractInfoConverter converter;

    @Mock
    private PaymentContractInfoMapping mapping;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        // 使用反射替换final字段
        try {
            Field mappingField = PaymentContractInfoConverter.class.getDeclaredField("mapping");
            mappingField.setAccessible(true);
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(mappingField, mappingField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
            mappingField.set(converter, mapping);
        } catch (Exception e) {
            fail("无法设置mock mapping: " + e.getMessage());
        }
    }

    @Test
    public void covertToPaymentTrans_WithValidContractInfo_ShouldReturnPaymentTrans() {
        // Given
        PaymentContractInfo contractInfo = createTestContractInfo();

        // Mock mapping
        PaymentContractInfoMapping mockMapping = mock(PaymentContractInfoMapping.class);
        cn.caijiajia.payment.repository.dto.PaymentTrans expectedPaymentTrans = new cn.caijiajia.payment.repository.dto.PaymentTrans();
        when(mockMapping.covertToPaymentTrans(contractInfo)).thenReturn(expectedPaymentTrans);

        // 替换mapping实例
        try {
            java.lang.reflect.Field mappingField = PaymentContractInfoConverter.class.getDeclaredField("mapping");
            mappingField.setAccessible(true);
            mappingField.set(converter, mockMapping);
        } catch (Exception e) {
            fail("无法设置mock mapping: " + e.getMessage());
        }

        // When
        cn.caijiajia.payment.repository.dto.PaymentTrans result = converter.covertToPaymentTrans(contractInfo);

        // Then
        assertNotNull(result);
        verify(mockMapping).covertToPaymentTrans(contractInfo);

        // 验证扩展字段是否正确设置
        PaymentTransInfo.Extend extend = JSON.parseObject(result.getExtend(), PaymentTransInfo.Extend.class);
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertEquals("test_contract_no", signContractNoLog.getContractNo());
        assertEquals("test_source", signContractNoLog.getShareFund());
        assertEquals(Boolean.TRUE, signContractNoLog.getNeedReSignFlag());
        assertEquals(Boolean.FALSE, signContractNoLog.getSilentSignFlag());
    }

    @Test
    public void covertToPaymentTrans_WithNullExtend_ShouldHandleGracefully() {
        // Given
        PaymentContractInfo contractInfo = new PaymentContractInfo();
        contractInfo.setContractNo("test_contract_no");
        contractInfo.setSource("test_source");
        contractInfo.setNeedResignFlag("true");
        contractInfo.setSilentSignFlag("false");
        contractInfo.setExtend(null); // 设置为null

        // Mock mapping
        PaymentContractInfoMapping mockMapping = mock(PaymentContractInfoMapping.class);
        cn.caijiajia.payment.repository.dto.PaymentTrans expectedPaymentTrans = new cn.caijiajia.payment.repository.dto.PaymentTrans();
        when(mockMapping.covertToPaymentTrans(contractInfo)).thenReturn(expectedPaymentTrans);

        // 替换mapping实例
        try {
            java.lang.reflect.Field mappingField = PaymentContractInfoConverter.class.getDeclaredField("mapping");
            mappingField.setAccessible(true);
            mappingField.set(converter, mockMapping);
        } catch (Exception e) {
            fail("无法设置mock mapping: " + e.getMessage());
        }

        // When
        cn.caijiajia.payment.repository.dto.PaymentTrans result = converter.covertToPaymentTrans(contractInfo);

        // Then
        assertNotNull(result);
        verify(mockMapping).covertToPaymentTrans(contractInfo);

        // 验证扩展字段是否正确设置，即使原始extend为null
        PaymentTransInfo.Extend extend = JSON.parseObject(result.getExtend(), PaymentTransInfo.Extend.class);
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertEquals("test_contract_no", signContractNoLog.getContractNo());
        assertEquals("test_source", signContractNoLog.getShareFund());
        assertEquals(Boolean.TRUE, signContractNoLog.getNeedReSignFlag());
        assertEquals(Boolean.FALSE, signContractNoLog.getSilentSignFlag());
    }

    @Test
    public void covertToPaymentTrans_WithEmptyContractInfo_ShouldReturnBasicPaymentTrans() {
        // Given
        PaymentContractInfo contractInfo = new PaymentContractInfo();

        // Mock mapping
        PaymentContractInfoMapping mockMapping = mock(PaymentContractInfoMapping.class);
        cn.caijiajia.payment.repository.dto.PaymentTrans expectedPaymentTrans = new cn.caijiajia.payment.repository.dto.PaymentTrans();
        when(mockMapping.covertToPaymentTrans(contractInfo)).thenReturn(expectedPaymentTrans);

        // 替换mapping实例
        try {
            java.lang.reflect.Field mappingField = PaymentContractInfoConverter.class.getDeclaredField("mapping");
            mappingField.setAccessible(true);
            mappingField.set(converter, mockMapping);
        } catch (Exception e) {
            fail("无法设置mock mapping: " + e.getMessage());
        }

        // When
        cn.caijiajia.payment.repository.dto.PaymentTrans result = converter.covertToPaymentTrans(contractInfo);

        // Then
        assertNotNull(result);
        verify(mockMapping).covertToPaymentTrans(contractInfo);

        // 验证扩展字段是否正确设置
        PaymentTransInfo.Extend extend = JSON.parseObject(result.getExtend(), PaymentTransInfo.Extend.class);
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertNull(signContractNoLog.getContractNo());
        assertNull(signContractNoLog.getShareFund());
    }

    @Test
    public void covertToPaymentTrans_WithValidExtendData_ShouldSetAllFields() {
        // Given
        PaymentContractInfo contractInfo = createTestContractInfo();
        PaymentContractInfo.Extend contractExtend = new PaymentContractInfo.Extend();
        contractExtend.setChannelUserId("channel_user_id");
        contractExtend.setThirdPartyMerchSerial("third_party_merch_serial");
        contractExtend.setOrderNo("order_no");
        contractExtend.setThirdPartySerial("third_party_serial");
        contractInfo.setExtend(JSON.toJSONString(contractExtend));

        // Mock mapping
        PaymentContractInfoMapping mockMapping = mock(PaymentContractInfoMapping.class);
        cn.caijiajia.payment.repository.dto.PaymentTrans expectedPaymentTrans = new cn.caijiajia.payment.repository.dto.PaymentTrans();
        when(mockMapping.covertToPaymentTrans(contractInfo)).thenReturn(expectedPaymentTrans);

        // 替换mapping实例
        try {
            java.lang.reflect.Field mappingField = PaymentContractInfoConverter.class.getDeclaredField("mapping");
            mappingField.setAccessible(true);
            mappingField.set(converter, mockMapping);
        } catch (Exception e) {
            fail("无法设置mock mapping: " + e.getMessage());
        }

        // When
        cn.caijiajia.payment.repository.dto.PaymentTrans result = converter.covertToPaymentTrans(contractInfo);

        // Then
        assertNotNull(result);
        verify(mockMapping).covertToPaymentTrans(contractInfo);

        // 验证PaymentTrans的字段是否被正确设置
        assertEquals("third_party_merch_serial", result.getThirdPartyMerchSerial());
        assertEquals("order_no", result.getOrderNo());
        assertEquals("third_party_serial", result.getThirdPartySerial());

        // 验证扩展字段是否正确设置
        PaymentTransInfo.Extend extend = JSON.parseObject(result.getExtend(), PaymentTransInfo.Extend.class);
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertEquals("channel_user_id", signContractNoLog.getChannelUserId());
    }

    private PaymentContractInfo createTestContractInfo() {
        PaymentContractInfo contractInfo = new PaymentContractInfo();
        contractInfo.setContractNo("test_contract_no");
        contractInfo.setSource("test_source");
        contractInfo.setNeedResignFlag("true");
        contractInfo.setSilentSignFlag("false");

        PaymentContractInfo.Extend contractExtend = new PaymentContractInfo.Extend();
        contractExtend.setChannelUserId("channel_user_id");
        contractExtend.setThirdPartyMerchSerial("third_party_merch_serial");
        contractExtend.setOrderNo("order_no");
        contractExtend.setThirdPartySerial("third_party_serial");
        contractInfo.setExtend(JSON.toJSONString(contractExtend));

        return contractInfo;
    }



    @Test
    public void covertToPaymentTransInfo_WithValidContractInfoAndExtendData_ShouldReturnCompletePaymentTransInfo() {
        // Given
        PaymentContractInfo contractInfo = createTestContractInfo();
        PaymentContractInfo.Extend contractExtend = new PaymentContractInfo.Extend();
        contractExtend.setChannelUserId("channel_user_id");
        contractExtend.setThirdPartyMerchSerial("third_party_merch_serial");
        contractExtend.setOrderNo("order_no");
        contractExtend.setThirdPartySerial("third_party_serial");
        contractInfo.setExtend(JSON.toJSONString(contractExtend));


        // When
        PaymentTransInfo result = converter.covertToPaymentTransInfo(contractInfo);

        // Then
        assertNotNull(result);

        // 验证基本字段是否正确设置
        assertEquals("third_party_merch_serial", result.getThirdPartyMerchSerial());
        assertEquals("order_no", result.getOrderNo());
        assertEquals("third_party_serial", result.getThirdPartySerial());

        // 验证扩展字段是否正确设置
        PaymentTransInfo.Extend extend = result.getExtend();
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertEquals("test_contract_no", signContractNoLog.getContractNo());
        assertEquals("test_source", signContractNoLog.getShareFund());
        assertEquals(Boolean.TRUE, signContractNoLog.getNeedReSignFlag());
        assertEquals(Boolean.FALSE, signContractNoLog.getSilentSignFlag());
        assertEquals("channel_user_id", signContractNoLog.getChannelUserId());
    }

    @Test
    public void covertToPaymentTransInfo_WithNullExtend_ShouldHandleGracefully() {
        // Given
        PaymentContractInfo contractInfo = createTestContractInfo();
        contractInfo.setExtend(null); // 设置为null

        // When
        PaymentTransInfo result = converter.covertToPaymentTransInfo(contractInfo);

        // Then
        assertNotNull(result);

        // 验证扩展字段是否正确设置，即使原始extend为null
        PaymentTransInfo.Extend extend = result.getExtend();
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertEquals("test_contract_no", signContractNoLog.getContractNo());
        assertEquals("test_source", signContractNoLog.getShareFund());
        assertEquals(Boolean.TRUE, signContractNoLog.getNeedReSignFlag());
        assertEquals(Boolean.FALSE, signContractNoLog.getSilentSignFlag());
        assertNull(signContractNoLog.getChannelUserId());
    }

    @Test
    public void covertToPaymentTransInfo_WithEmptyContractInfo_ShouldReturnBasicPaymentTransInfo() {
        // Given
        PaymentContractInfo contractInfo = new PaymentContractInfo();

        // When
        PaymentTransInfo result = converter.covertToPaymentTransInfo(contractInfo);

        // Then
        assertNotNull(result);

        // 验证扩展字段是否正确设置
        PaymentTransInfo.Extend extend = result.getExtend();
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertNull(signContractNoLog.getContractNo());
        assertNull(signContractNoLog.getShareFund());
        assertFalse(signContractNoLog.getNeedReSignFlag());
        assertFalse(signContractNoLog.getSilentSignFlag());
    }

    @Test
    public void covertToPaymentTransInfo_WithEmptyExtendJson_ShouldHandleGracefully() {
        // Given
        PaymentContractInfo contractInfo = createTestContractInfo();
        contractInfo.setExtend("{}"); // 空的JSON字符串

        // When
        PaymentTransInfo result = converter.covertToPaymentTransInfo(contractInfo);

        // Then
        assertNotNull(result);

        // 验证扩展字段是否正确设置
        PaymentTransInfo.Extend extend = result.getExtend();
        assertNotNull(extend);
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        assertNotNull(signContractNoLog);
        assertEquals("test_contract_no", signContractNoLog.getContractNo());
        assertEquals("test_source", signContractNoLog.getShareFund());
        assertEquals(Boolean.TRUE, signContractNoLog.getNeedReSignFlag());
        assertEquals(Boolean.FALSE, signContractNoLog.getSilentSignFlag());
        assertNull(signContractNoLog.getChannelUserId());
    }



}