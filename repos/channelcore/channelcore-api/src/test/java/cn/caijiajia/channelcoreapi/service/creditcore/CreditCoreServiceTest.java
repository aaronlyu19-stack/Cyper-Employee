package cn.caijiajia.channelcoreapi.service.creditcore;

import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.constants.creditcore.CreditName;
import cn.caijiajia.channelcoreapi.constants.imagedata.ImageType;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.credit.LbsInfo;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditDataCollectBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.CreditPushBO;
import cn.caijiajia.channelcoreapi.domain.creditcore.LbsCreditBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.imagedata.*;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.creditcore.ICreditCoreDelegator;
import cn.caijiajia.channelcoreapi.repository.FileRecordRepository;
import cn.caijiajia.channelcoreapi.repository.IDCardOcrRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.FileRecord;
import cn.caijiajia.channelcoreapi.repository.po.IDCardOcrRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.customer.CustomerService;
import cn.caijiajia.channelcoreapi.service.imagedata.ImageDataService;
import cn.hutool.core.map.MapUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * <pre>
 * CreditCoreService单元测试
 *
 * 本测试类覆盖了CreditCoreService的主要功能，包括：
 * <ul>
 *   <li>资信数据推送 - pushCreditData</li>
 *   <li>LBS信息采集 - lbsCollect</li>
 *   <li>身份证OCR识别处理 - handleOcrIdentificationInfo</li>
 *   <li>OCR需求判断 - needOcrIdentificationInfo</li>
 *   <li>身份证有效期转换 - idNoOcrValidConvert</li>
 *   <li>身份信息增强 - enhanceIdentificationInfo</li>
 *   <li>OCR结果合并 - mergeIdCardOcrBO</li>
 *   <li>身份证OCR识别 - ocrIdentificationInfo</li>
 *   <li>OCR结果校验 - checkIdCardOcrInfo</li>
 * </ul>
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/11/18
 * @see CreditCoreService
 */
@RunWith(MockitoJUnitRunner.class)
public class CreditCoreServiceTest {

    private static final String TEST_CHANNEL = "test_channel";
    private static final String TEST_UID = "test_uid";
    private static final String TEST_CUID = "test_cuid";
    private static final String TEST_SERIAL = "test_serial";
    private static final String TEST_ID_CARD_NO = "110101199001011234";
    @InjectMocks
    private CreditCoreService creditCoreService;
    @Mock
    private DelegatorFactory delegatorFactory;
    @Mock
    private FileRecordRepository fileRecordRepository;
    @Mock
    private IDCardOcrRecordRepository iDCardOcrRecordRepository;
    @Mock
    private CustomerService customerService;
    @Mock
    private ChannelConfigService channelConfigService;
    @Mock
    private ImageDataService imageDataService;
    @Mock
    private ICreditCoreDelegator creditCoreDelegator;

    @Before
    public void setUp() {
        when(delegatorFactory.getDelegator(ICreditCoreDelegator.class)).thenReturn(creditCoreDelegator);
    }

    // ==================== pushCreditData Tests ====================

    /**
     * 测试推送资信数据 - 空数据场景
     * 验证当传入的资信数据为空时，不执行任何推送操作
     */
    @Test
    public void testPushCreditData_EmptyData_Success() {
        // Test: 空数据不推送，直接返回成功
        creditCoreService.pushCreditData(TEST_CHANNEL, TEST_UID, TEST_SERIAL, null);

        verify(creditCoreDelegator, never()).pushData(anyString(), anyString(), anyMap(), anyString(), any(CreditName.class));
    }

    /**
     * 测试推送资信数据 - 成功场景
     * 验证当资信数据有效时，能够正确调用推送接口
     */
    @Test
    public void testPushCreditData_Success() {
        // Arrange
        Map<String, Object> creditCoreData = MapUtil.of("key", "value");
        CreditPushBO pushResult = new CreditPushBO();
        pushResult.setCode(ResponseEnum.SUCCESS);

        when(creditCoreDelegator.pushData(
                eq(TEST_CHANNEL),
                eq(TEST_UID),
                anyMap(),
                eq(TEST_SERIAL),
                eq(CreditName.RONGDAN_RH_MODEL)
        )).thenReturn(pushResult);

        // Act
        creditCoreService.pushCreditData(TEST_CHANNEL, TEST_UID, TEST_SERIAL, creditCoreData);

        // Assert
        verify(creditCoreDelegator, times(1)).pushData(
                eq(TEST_CHANNEL),
                eq(TEST_UID),
                anyMap(),
                eq(TEST_SERIAL),
                eq(CreditName.RONGDAN_RH_MODEL)
        );
    }

    /**
     * 测试推送资信数据 - 失败场景
     * 验证当推送接口返回错误时，抛出ApiBizException异常
     */
    @Test(expected = ApiBizException.class)
    public void testPushCreditData_Failure() {
        // Arrange
        Map<String, Object> creditCoreData = MapUtil.of("key", "value");
        CreditPushBO pushResult = new CreditPushBO();
        pushResult.setCode(ResponseEnum.SYS_ERROR);
        pushResult.setMsg("推送失败");

        when(creditCoreDelegator.pushData(
                eq(TEST_CHANNEL),
                eq(TEST_UID),
                anyMap(),
                eq(TEST_SERIAL),
                eq(CreditName.RONGDAN_RH_MODEL)
        )).thenReturn(pushResult);

        // Act
        creditCoreService.pushCreditData(TEST_CHANNEL, TEST_UID, TEST_SERIAL, creditCoreData);
    }

    // ==================== lbsCollect Tests ====================

    /**
     * 测试LBS信息采集 - LBS信息为空
     * 验证当LBS信息为空时不执行采集操作
     */
    @Test
    public void testLbsCollect_NullLbsInfo_ReturnNull() {
        // Arrange
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setLbsInfo(null);

        // Act
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Assert
        assertNull(result);
        verify(creditCoreDelegator, never()).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }

    /**
     * 测试LBS信息采集 - 经纬度信息完整
     * 验证当经纬度信息完整时不执行地址采集
     */
    @Test
    public void testLbsCollect_WithMeridianAndParallel_ReturnNull() {
        // Arrange: 经纬度信息完整时不需要地址采集
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setMeridian("116.404");
        lbsInfo.setParallel("39.915");
        creditApplyBO.setLbsInfo(lbsInfo);

        // Act
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Assert
        assertNull(result);
        verify(creditCoreDelegator, never()).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }

    /**
     * 测试LBS信息采集 - 地址字段全空
     * 验证当所有地址字段都为空时不执行采集操作
     */
    @Test
    public void testLbsCollect_AllAddressFieldsEmpty_ReturnNull() {
        // Arrange: 所有地址字段为空时不做LBS采集
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setUid(TEST_UID);
        creditApplyBO.setApplySerial(TEST_SERIAL);

        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setProvince("");
        lbsInfo.setCity("");
        lbsInfo.setCountryTown("");
        lbsInfo.setDetailAddress("");
        creditApplyBO.setLbsInfo(lbsInfo);

        // Act
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Assert
        assertNull(result);
        verify(creditCoreDelegator, never()).lbsCollect(anyString(), anyString(), any(LbsCreditBO.class));
    }

    /**
     * 测试LBS信息采集 - 市辖区场景处理
     * 验证当市和区相同时能够正确处理地址标准化
     */
    @Test
    public void testLbsCollect_NormalizeAddress_CityEqualsCountryTown() {
        // Arrange: 测试市辖区场景（市和区相同时）
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setUid(TEST_UID);

        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setProvince("北京市");
        lbsInfo.setCity("北京市");
        lbsInfo.setCountryTown("北京市");
        lbsInfo.setDetailAddress("朝阳区某街道");
        creditApplyBO.setLbsInfo(lbsInfo);

        LbsCreditBO expectedResult = new LbsCreditBO();
        when(creditCoreDelegator.lbsCollect(eq(TEST_CHANNEL), eq(TEST_UID), any(LbsCreditBO.class)))
                .thenReturn(expectedResult);

        // Act
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Assert
        assertNotNull(result);

        // Verify that normalized address was passed to delegator
        ArgumentCaptor<LbsCreditBO> captor = ArgumentCaptor.forClass(LbsCreditBO.class);
        verify(creditCoreDelegator).lbsCollect(eq(TEST_CHANNEL), eq(TEST_UID), captor.capture());

        LbsCreditBO capturedLbs = captor.getValue();
        assertNull(capturedLbs.getCity());
        assertNull(capturedLbs.getCountryTown());
        assertEquals("北京市", capturedLbs.getProvince());
        assertEquals("朝阳区某街道", capturedLbs.getAddress());
    }

    /**
     * 测试LBS信息采集 - 正常场景
     * 验证正常情况下能够正确调用LBS采集接口
     */
    @Test
    public void testLbsCollect_Success() {
        // Arrange
        CreditApplyBO creditApplyBO = new CreditApplyBO();
        creditApplyBO.setChannel(TEST_CHANNEL);
        creditApplyBO.setUid(TEST_UID);

        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setProvince("广东省");
        lbsInfo.setCity("深圳市");
        lbsInfo.setCountryTown("南山区");
        lbsInfo.setDetailAddress("科技园");
        creditApplyBO.setLbsInfo(lbsInfo);

        LbsCreditBO expectedResult = new LbsCreditBO();
        when(creditCoreDelegator.lbsCollect(eq(TEST_CHANNEL), eq(TEST_UID), any(LbsCreditBO.class)))
                .thenReturn(expectedResult);

        // Act
        LbsCreditBO result = creditCoreService.lbsCollect(creditApplyBO);

        // Assert
        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(creditCoreDelegator, times(1)).lbsCollect(eq(TEST_CHANNEL), eq(TEST_UID), any(LbsCreditBO.class));
    }

    /**
     * 测试LBS信息采集 - 借款提交场景
     * 验证在借款提交场景下能够正确调用LBS采集接口
     */
    @Test
    public void testLbsCollect_LendSubmitBO() {
        // Arrange
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setChannel(TEST_CHANNEL);
        lendSubmitBO.setUid(TEST_UID);

        LbsInfo lbsInfo = new LbsInfo();
        lbsInfo.setProvince("广东省");
        lbsInfo.setCity("深圳市");
        lbsInfo.setDetailAddress("科技园");
        lendSubmitBO.setLbsInfo(lbsInfo);

        LbsCreditBO expectedResult = new LbsCreditBO();
        when(creditCoreDelegator.lbsCollect(eq(TEST_CHANNEL), eq(TEST_UID), any(LbsCreditBO.class)))
                .thenReturn(expectedResult);

        // Act
        LbsCreditBO result = creditCoreService.lbsCollect(lendSubmitBO);

        // Assert
        assertNotNull(result);
        verify(creditCoreDelegator, times(1)).lbsCollect(eq(TEST_CHANNEL), eq(TEST_UID), any(LbsCreditBO.class));
    }

    // ==================== handleOcrIdentificationInfo Tests ====================

    /**
     * 测试处理OCR身份信息 - 无需OCR
     * 验证当身份信息为空时不执行OCR操作
     */
    @Test
    public void testHandleOcrIdentificationInfo_NoOcrNeeded() {
        // Arrange
        IdCardOcrCommonBO idCardOcrCommonBO = new IdCardOcrCommonBO();
        idCardOcrCommonBO.setIdentificationInfo(null);

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);

        // Assert
        verify(creditCoreDelegator, never()).dataCollectIDnoOCR(
                anyString(), anyString(), anyString(), anyString(), anyString(), any(CreditName.class));
    }

    /**
     * 测试处理OCR身份信息 - OCR开关关闭
     * 验证当OCR开关关闭时不执行OCR操作
     */
    @Test
    public void testHandleOcrIdentificationInfo_OcrSwitchOff() {
        // Arrange
        IdCardOcrCommonBO idCardOcrCommonBO = new IdCardOcrCommonBO();
        idCardOcrCommonBO.setChannel(TEST_CHANNEL);
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.APPLY);

        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFront("front_image_url");
        identificationInfo.setIdCardBack("back_image_url");
        idCardOcrCommonBO.setIdentificationInfo(identificationInfo);

        CreditConfig creditConfig = new CreditConfig();
        creditConfig.setCreditIdcardOcrSwitch(Indicator.N.name());
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);

        // Assert
        verify(creditCoreDelegator, never()).dataCollectIDnoOCR(
                anyString(), anyString(), anyString(), anyString(), anyString(), any(CreditName.class));
    }

    /**
     * 测试处理OCR身份信息 - OCR解析失败
     * 验证当OCR解析失败时抛出ApiBizException异常
     */
    @Test(expected = ApiBizException.class)
    public void testHandleOcrIdentificationInfo_OcrParseFailed() {
        // Arrange
        IdCardOcrCommonBO idCardOcrCommonBO = createIdCardOcrCommonBO();

        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        // Mock OCR失败
        CreditDataCollectBO frontFailResult = new CreditDataCollectBO();
        frontFailResult.setCode(ResponseEnum.SYS_ERROR);
        frontFailResult.setMsg("OCR识别失败");

        when(creditCoreDelegator.dataCollectIDnoOCR(
                eq(TEST_CHANNEL), eq(TEST_UID), anyString(), anyString(), anyString(), eq(CreditName.ID_CARD_FRONT_OCR)))
                .thenReturn(frontFailResult);

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
    }

    /**
     * 测试处理OCR身份信息 - 身份证号不匹配
     * 验证当OCR识别的身份证号与原有身份证号不匹配时抛出异常
     */
    @Test(expected = ApiBizException.class)
    public void testHandleOcrIdentificationInfo_IdCardNoMismatch() {
        // Arrange
        IdCardOcrCommonBO idCardOcrCommonBO = createIdCardOcrCommonBO();
        idCardOcrCommonBO.getIdentificationInfo().setIdentificationNo("110101199001011111");

        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        // Mock OCR成功但身份证号不匹配
        mockSuccessfulOcrResponse("110101199001012222", "2020.01.01-2030.01.01");

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
    }

    /**
     * 测试处理OCR身份信息 - 身份证已过期
     * 验证当OCR识别的身份证已过期时抛出异常
     */
    @Test(expected = ApiBizException.class)
    public void testHandleOcrIdentificationInfo_ExpiredIdCard() {
        // Arrange
        IdCardOcrCommonBO idCardOcrCommonBO = createIdCardOcrCommonBO();
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.APPLY);

        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        // Mock OCR成功但身份证已过期
        mockSuccessfulOcrResponse(TEST_ID_CARD_NO, "2010.01.01-2020.01.01");

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);
    }

    /**
     * 测试处理OCR身份信息 - 成功场景
     * 验证OCR识别成功时能够正确处理识别结果
     */
    @Test
    public void testHandleOcrIdentificationInfo_Success() {
        // Arrange
        IdCardOcrCommonBO idCardOcrCommonBO = createIdCardOcrCommonBO();

        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        // Mock OCR成功
        mockSuccessfulOcrResponse(TEST_ID_CARD_NO, "2020.01.01-2030.01.01");

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);

        // Assert
        verify(creditCoreDelegator, times(1)).dataCollectIDnoOCR(
                eq(TEST_CHANNEL), eq(TEST_UID), anyString(), anyString(), anyString(), eq(CreditName.ID_CARD_FRONT_OCR));
        verify(creditCoreDelegator, times(1)).dataCollectIDnoOCR(
                eq(TEST_CHANNEL), eq(TEST_UID), anyString(), anyString(), anyString(), eq(CreditName.ID_CARD_BACK_OCR));
        verify(iDCardOcrRecordRepository, times(1)).save(any(IDCardOcrRecord.class));
        verify(iDCardOcrRecordRepository, times(1)).updateCheckResult(eq(TEST_SERIAL), eq(OcrSceneType.APPLY), eq(Indicator.Y));

        assertNotNull(idCardOcrCommonBO.getIdentificationInfo().getIdentificationNo());
        assertEquals(TEST_ID_CARD_NO, idCardOcrCommonBO.getIdentificationInfo().getIdentificationNo());
    }

    /**
     * 测试处理OCR身份信息 - 借款场景身份证过期
     * 验证在借款场景下身份证过期不会抛出异常，但会设置相应标志
     */
    @Test
    public void testHandleOcrIdentificationInfo_LendScene_ExpiredIdCard_Success() {
        // Arrange: 贷中场景，身份证过期不抛异常
        IdCardOcrCommonBO idCardOcrCommonBO = createIdCardOcrCommonBO();
        idCardOcrCommonBO.setOcrSceneType(OcrSceneType.LEND);

        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        // Mock OCR成功但身份证已过期
        mockSuccessfulOcrResponse(TEST_ID_CARD_NO, "2010.01.01-2020.01.01");

        CustomerMainBO customerMainBO = new CustomerMainBO();
        customerMainBO.setCertificateNo(TEST_ID_CARD_NO);
        when(customerService.queryMainInfo(TEST_UID)).thenReturn(customerMainBO);

        // Act
        creditCoreService.handleOcrIdentificationInfo(idCardOcrCommonBO);

        // Assert: 验证调用成功，validIdentificationInfo设置为N
        assertEquals(Indicator.N, idCardOcrCommonBO.getValidIdentificationInfo());
        assertNull(idCardOcrCommonBO.getIdentificationInfo());
    }

    // ==================== needOcrIdentificationInfo Tests ====================

    /**
     * 测试是否需要OCR识别 - 身份信息为空
     * 验证当身份信息为空时不需要OCR识别
     */
    @Test
    public void testNeedOcrIdentificationInfo_NullIdentificationInfo() {
        // Act
        Indicator result = creditCoreService.needOcrIdentificationInfo(null, Indicator.Y.name());

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试是否需要OCR识别 - 图片为空
     * 验证当身份证图片为空时不需要OCR识别
     */
    @Test
    public void testNeedOcrIdentificationInfo_EmptyImages() {
        // Arrange
        IdentificationInfo identificationInfo = new IdentificationInfo();

        // Act
        Indicator result = creditCoreService.needOcrIdentificationInfo(identificationInfo, Indicator.Y.name());

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试是否需要OCR识别 - OCR开关关闭
     * 验证当OCR开关关闭时不需要OCR识别
     */
    @Test
    public void testNeedOcrIdentificationInfo_SwitchOff() {
        // Arrange
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFront("front_url");

        // Act
        Indicator result = creditCoreService.needOcrIdentificationInfo(identificationInfo, Indicator.N.name());

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试是否需要OCR识别 - 需要OCR
     * 验证在满足条件时需要进行OCR识别
     */
    @Test
    public void testNeedOcrIdentificationInfo_Yes() {
        // Arrange
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFront("front_url");

        // Act
        Indicator result = creditCoreService.needOcrIdentificationInfo(identificationInfo, Indicator.Y.name());

        // Assert
        assertEquals(Indicator.Y, result);
    }

    // ==================== idNoOcrValidConvert Tests ====================

    /**
     * 测试身份证有效期转换 - 成功场景
     * 验证能够正确转换标准格式的有效期
     */
    @Test
    public void testIdNoOcrValidConvert_Success() {
        // Arrange
        IdCardBackOcr cardBackOcr = new IdCardBackOcr();
        cardBackOcr.setValidDate("2020.01.01-2030.01.01");

        // Act
        String result = creditCoreService.idNoOcrValidConvert(cardBackOcr);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("-"));
    }

    /**
     * 测试身份证有效期转换 - 长期有效
     * 验证能够正确处理"长期"标识并转换为2999年
     */
    @Test
    public void testIdNoOcrValidConvert_LongTerm() {
        // Arrange
        IdCardBackOcr cardBackOcr = new IdCardBackOcr();
        cardBackOcr.setValidDate("2020.01.01-长期");

        // Act
        String result = creditCoreService.idNoOcrValidConvert(cardBackOcr);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("2999"));
    }

    /**
     * 测试身份证有效期转换 - 无效格式
     * 验证当有效期格式无效时返回null
     */
    @Test
    public void testIdNoOcrValidConvert_InvalidFormat() {
        // Arrange
        IdCardBackOcr cardBackOcr = new IdCardBackOcr();
        cardBackOcr.setValidDate("invalid_date");

        // Act
        String result = creditCoreService.idNoOcrValidConvert(cardBackOcr);

        // Assert
        assertNull(result);
    }

    // ==================== enhanceIdentificationInfo Tests ====================

    /**
     * 测试增强身份信息 - 成功场景
     * 验证能够正确将OCR识别结果填充到身份信息对象中
     */
    @Test
    public void testEnhanceIdentificationInfo() {
        // Arrange
        IdentificationInfo identificationInfo = new IdentificationInfo();

        IdCardOcrBO idCardOcrBO = new IdCardOcrBO();
        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setCardId(TEST_ID_CARD_NO);
        frontOcr.setName("张三");
        frontOcr.setAddress("北京市朝阳区");
        frontOcr.setNation("汉族");

        IdCardBackOcr backOcr = new IdCardBackOcr();
        backOcr.setAgency("北京市公安局");
        backOcr.setValidDate("2020.01.01-2030.01.01");

        idCardOcrBO.setIdCardFrontOcr(frontOcr);
        idCardOcrBO.setIdCardBackOcr(backOcr);

        // Act
        creditCoreService.enhanceIdentificationInfo(identificationInfo, idCardOcrBO);

        // Assert
        assertEquals(TEST_ID_CARD_NO, identificationInfo.getIdentificationNo());
        assertEquals("张三", identificationInfo.getName());
        assertEquals("北京市朝阳区", identificationInfo.getIdentificationAddress());
        assertEquals("汉族", identificationInfo.getNation());
        assertEquals("北京市公安局", identificationInfo.getIssueGroup());
        assertEquals("2020.01.01-2030.01.01", identificationInfo.getValidDate());
    }

    /**
     * 测试增强身份信息 - 保留原有姓名
     * 验证当身份信息中已有姓名时，不会被OCR结果覆盖
     */
    @Test
    public void testEnhanceIdentificationInfo_PreserveExistingName() {
        // Arrange
        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setName("李四");

        IdCardOcrBO idCardOcrBO = new IdCardOcrBO();
        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setCardId(TEST_ID_CARD_NO);
        frontOcr.setName("张三");

        IdCardBackOcr backOcr = new IdCardBackOcr();

        idCardOcrBO.setIdCardFrontOcr(frontOcr);
        idCardOcrBO.setIdCardBackOcr(backOcr);

        // Act
        creditCoreService.enhanceIdentificationInfo(identificationInfo, idCardOcrBO);

        // Assert: 原有姓名应该保留
        assertEquals("李四", identificationInfo.getName());
        assertEquals(TEST_ID_CARD_NO, identificationInfo.getIdentificationNo());
    }

    // ==================== mergeIdCardOcrBO Tests ====================

    /**
     * 测试合并身份证OCR结果 - 双面都成功
     * 验证当身份证正反面都识别成功时能够正确合并结果
     */
    @Test
    public void testMergeIdCardOcrBO_BothSuccess() {
        // Arrange
        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setIdNoOcrParseSuccess(Indicator.Y);

        IdCardBackOcr backOcr = new IdCardBackOcr();
        backOcr.setIdNoOcrParseSuccess(Indicator.Y);

        // Act
        IdCardOcrBO result = creditCoreService.mergeIdCardOcrBO(frontOcr, backOcr);

        // Assert
        assertNotNull(result);
        assertEquals(Indicator.Y, result.getIdNoOcrParseSuccess());
        assertEquals(frontOcr, result.getIdCardFrontOcr());
        assertEquals(backOcr, result.getIdCardBackOcr());
    }

    /**
     * 测试合并身份证OCR结果 - 正面失败
     * 验证当身份证正面识别失败时能够正确处理
     */
    @Test
    public void testMergeIdCardOcrBO_FrontFailed() {
        // Arrange
        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setIdNoOcrParseSuccess(Indicator.N);
        frontOcr.setMsg("正面识别失败");

        IdCardBackOcr backOcr = new IdCardBackOcr();
        backOcr.setIdNoOcrParseSuccess(Indicator.Y);

        // Act
        IdCardOcrBO result = creditCoreService.mergeIdCardOcrBO(frontOcr, backOcr);

        // Assert
        assertNotNull(result);
        assertEquals(Indicator.N, result.getIdNoOcrParseSuccess());
        assertTrue(result.getMsg().contains("正面识别失败"));
    }

    /**
     * 测试合并身份证OCR结果 - 反面失败
     * 验证当身份证反面识别失败时能够正确处理
     */
    @Test
    public void testMergeIdCardOcrBO_BackFailed() {
        // Arrange
        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setIdNoOcrParseSuccess(Indicator.Y);

        IdCardBackOcr backOcr = new IdCardBackOcr();
        backOcr.setIdNoOcrParseSuccess(Indicator.N);
        backOcr.setMsg("反面识别失败");

        // Act
        IdCardOcrBO result = creditCoreService.mergeIdCardOcrBO(frontOcr, backOcr);

        // Assert
        assertNotNull(result);
        assertEquals(Indicator.N, result.getIdNoOcrParseSuccess());
        assertTrue(result.getMsg().contains("反面识别失败"));
    }

    /**
     * 测试合并身份证OCR结果 - 空输入
     * 验证当输入参数为空时能够正确处理
     */
    @Test
    public void testMergeIdCardOcrBO_NullInputs() {
        // Act
        IdCardOcrBO result = creditCoreService.mergeIdCardOcrBO(null, null);

        // Assert
        assertNotNull(result);
        assertEquals(Indicator.N, result.getIdNoOcrParseSuccess());
        assertNull(result.getIdCardFrontOcr());
        assertNull(result.getIdCardBackOcr());
    }

    // ==================== ocrIdentificationInfo (with serial) Tests ====================

    /**
     * 测试身份证OCR识别 - 带序列号成功场景
     * 验证能够根据序列号正确执行OCR识别流程
     */
    @Test
    public void testOcrIdentificationInfo_WithSerial_Success() {
        // Arrange
        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);

        List<FileRecord> fileRecords = createFileRecords();
        when(fileRecordRepository.findByChannelAndRequestSerial(TEST_CHANNEL, TEST_SERIAL)).thenReturn(fileRecords);

        when(imageDataService.getImageBase64(any())).thenReturn("base64_image_data");

        mockSuccessfulOcrResponse(TEST_ID_CARD_NO, "2020.01.01-2030.01.01");

        // Act
        IdCardOcrBO result = creditCoreService.ocrIdentificationInfo(
                TEST_CHANNEL, TEST_SERIAL, TEST_UID, TEST_CUID, OcrSceneType.LEND);

        // Assert
        assertNotNull(result);
        assertEquals(Indicator.Y, result.getIdNoOcrParseSuccess());
        verify(iDCardOcrRecordRepository, times(1)).save(any(IDCardOcrRecord.class));
    }

    /**
     * 测试身份证OCR识别 - 无文件记录
     * 验证当找不到对应文件记录时抛出异常
     */
    @Test(expected = ApiBizException.class)
    public void testOcrIdentificationInfo_WithSerial_NoFileRecord() {
        // Arrange
        CreditConfig creditConfig = createCreditConfig();
        when(channelConfigService.getCreditConfig(TEST_CHANNEL)).thenReturn(creditConfig);
        when(fileRecordRepository.findByChannelAndRequestSerial(TEST_CHANNEL, TEST_SERIAL)).thenReturn(null);

        // Act
        creditCoreService.ocrIdentificationInfo(
                TEST_CHANNEL, TEST_SERIAL, TEST_UID, TEST_CUID, OcrSceneType.LEND);
    }

    // ==================== checkIdCardOcrInfo (LendSubmitBO) Tests ====================

    /**
     * 测试校验身份证OCR信息 - 解析失败
     * 验证当OCR解析失败时返回N标识
     */
    @Test
    public void testCheckIdCardOcrInfo_LendSubmitBO_ParseFailed() {
        // Arrange
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);
        lendSubmitBO.setChannelLendSerial(TEST_SERIAL);

        IdCardOcrBO idCardOcrBO = new IdCardOcrBO();
        idCardOcrBO.setIdNoOcrParseSuccess(Indicator.N);

        // Act
        Indicator result = creditCoreService.checkIdCardOcrInfo(idCardOcrBO, lendSubmitBO);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试校验身份证OCR信息 - 身份证号不匹配
     * 验证当OCR识别的身份证号与用户信息不匹配时返回N标识
     */
    @Test
    public void testCheckIdCardOcrInfo_LendSubmitBO_IdCardMismatch() {
        // Arrange
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);
        lendSubmitBO.setChannelLendSerial(TEST_SERIAL);

        IdCardOcrBO idCardOcrBO = createValidIdCardOcrBO();

        CustomerMainBO customerMainBO = new CustomerMainBO();
        customerMainBO.setCertificateNo("999999999999999999");
        when(customerService.queryMainInfo(TEST_UID)).thenReturn(customerMainBO);

        // Act
        Indicator result = creditCoreService.checkIdCardOcrInfo(idCardOcrBO, lendSubmitBO);

        // Assert
        assertEquals(Indicator.N, result);
    }

    /**
     * 测试校验身份证OCR信息 - 成功场景
     * 验证当OCR识别成功且信息匹配时返回Y标识
     */
    @Test
    public void testCheckIdCardOcrInfo_LendSubmitBO_Success() {
        // Arrange
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);
        lendSubmitBO.setChannelLendSerial(TEST_SERIAL);

        IdentificationInfo identificationInfo = new IdentificationInfo();
        lendSubmitBO.setIdentificationInfo(identificationInfo);

        IdCardOcrBO idCardOcrBO = createValidIdCardOcrBO();

        CustomerMainBO customerMainBO = new CustomerMainBO();
        customerMainBO.setCertificateNo(TEST_ID_CARD_NO);
        when(customerService.queryMainInfo(TEST_UID)).thenReturn(customerMainBO);

        // Act
        Indicator result = creditCoreService.checkIdCardOcrInfo(idCardOcrBO, lendSubmitBO);

        // Assert
        assertEquals(Indicator.Y, result);
    }

    /**
     * 测试校验身份证OCR信息 - 身份证过期
     * 验证当身份证过期时返回Y标识但清空身份信息
     */
    @Test
    public void testCheckIdCardOcrInfo_LendSubmitBO_ExpiredIdCard() {
        // Arrange
        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setUid(TEST_UID);
        lendSubmitBO.setChannel(TEST_CHANNEL);
        lendSubmitBO.setChannelLendSerial(TEST_SERIAL);

        IdentificationInfo identificationInfo = new IdentificationInfo();
        lendSubmitBO.setIdentificationInfo(identificationInfo);

        IdCardOcrBO idCardOcrBO = new IdCardOcrBO();
        idCardOcrBO.setIdNoOcrParseSuccess(Indicator.Y);

        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setCardId(TEST_ID_CARD_NO);

        IdCardBackOcr backOcr = new IdCardBackOcr();
        backOcr.setValidDate("2010.01.01-2020.01.01");

        idCardOcrBO.setIdCardFrontOcr(frontOcr);
        idCardOcrBO.setIdCardBackOcr(backOcr);

        CustomerMainBO customerMainBO = new CustomerMainBO();
        customerMainBO.setCertificateNo(TEST_ID_CARD_NO);
        when(customerService.queryMainInfo(TEST_UID)).thenReturn(customerMainBO);

        // Act
        Indicator result = creditCoreService.checkIdCardOcrInfo(idCardOcrBO, lendSubmitBO);

        // Assert: 身份证过期，返回Y但identificationInfo被清空
        assertEquals(Indicator.Y, result);
        assertNull(lendSubmitBO.getIdentificationInfo());
    }

    // ==================== Helper Methods ====================

    /**
     * 创建身份证OCR通用对象
     * @return IdCardOcrCommonBO对象
     */
    private IdCardOcrCommonBO createIdCardOcrCommonBO() {
        IdCardOcrCommonBO bo = new IdCardOcrCommonBO();
        bo.setChannel(TEST_CHANNEL);
        bo.setUid(TEST_UID);
        bo.setCuid(TEST_CUID);
        bo.setSerial(TEST_SERIAL);
        bo.setOcrSceneType(OcrSceneType.APPLY);

        IdentificationInfo identificationInfo = new IdentificationInfo();
        identificationInfo.setIdCardFrontBase64("front_base64");
        identificationInfo.setIdCardBackBase64("back_base64");
        identificationInfo.setIdentificationNo(TEST_ID_CARD_NO);
        bo.setIdentificationInfo(identificationInfo);

        return bo;
    }

    /**
     * 创建授信配置对象
     * @return CreditConfig对象
     */
    private CreditConfig createCreditConfig() {
        CreditConfig config = new CreditConfig();
        config.setCreditIdcardOcrSwitch(Indicator.Y.name());
        config.setSupplier("test_supplier");
        config.setCreditDataToket("test_token");
        return config;
    }

    /**
     * 模拟OCR成功响应
     * @param idCardNo 身份证号码
     * @param validDate 有效期
     */
    private void mockSuccessfulOcrResponse(String idCardNo, String validDate) {
        // Mock front OCR
        CreditDataCollectBO frontResult = new CreditDataCollectBO();
        frontResult.setCode(ResponseEnum.SUCCESS);
        Map<String, Object> frontData = new HashMap<>();
        Map<String, Object> frontOcrData = new HashMap<>();
        frontOcrData.put("cardId", idCardNo);
        frontOcrData.put("name", "张三");
        frontOcrData.put("address", "北京市朝阳区");
        frontOcrData.put("nation", "汉族");
        frontOcrData.put("gender", "男");
        frontOcrData.put("birthday", "1990.01.01");
        frontData.put("IdCardFrontOcr", frontOcrData);
        frontResult.setData(frontData);

        when(creditCoreDelegator.dataCollectIDnoOCR(
                eq(TEST_CHANNEL), eq(TEST_UID), anyString(), anyString(), anyString(), eq(CreditName.ID_CARD_FRONT_OCR)))
                .thenReturn(frontResult);

        // Mock back OCR
        CreditDataCollectBO backResult = new CreditDataCollectBO();
        backResult.setCode(ResponseEnum.SUCCESS);
        Map<String, Object> backData = new HashMap<>();
        Map<String, Object> backOcrData = new HashMap<>();
        backOcrData.put("agency", "北京市公安局");
        backOcrData.put("validDate", validDate);
        backData.put("IdCardBackOcr", backOcrData);
        backResult.setData(backData);

        when(creditCoreDelegator.dataCollectIDnoOCR(
                eq(TEST_CHANNEL), eq(TEST_UID), anyString(), anyString(), anyString(), eq(CreditName.ID_CARD_BACK_OCR)))
                .thenReturn(backResult);
    }

    /**
     * 创建有效的身份证OCR对象
     * @return IdCardOcrBO对象
     */
    private IdCardOcrBO createValidIdCardOcrBO() {
        IdCardOcrBO idCardOcrBO = new IdCardOcrBO();
        idCardOcrBO.setIdNoOcrParseSuccess(Indicator.Y);

        IdCardFrontOcr frontOcr = new IdCardFrontOcr();
        frontOcr.setCardId(TEST_ID_CARD_NO);
        frontOcr.setIdNoOcrParseSuccess(Indicator.Y);

        IdCardBackOcr backOcr = new IdCardBackOcr();
        backOcr.setValidDate("2020.01.01-2030.01.01");
        backOcr.setIdNoOcrParseSuccess(Indicator.Y);

        idCardOcrBO.setIdCardFrontOcr(frontOcr);
        idCardOcrBO.setIdCardBackOcr(backOcr);

        return idCardOcrBO;
    }

    /**
     * 创建文件记录列表
     * @return 文件记录列表
     */
    private List<FileRecord> createFileRecords() {
        List<FileRecord> records = new ArrayList<>();
        FileRecord record = new FileRecord();
        record.setFileType(ImageType.FACE_PHOTO);
        record.setFilePath("http://example.com/file");
        records.add(record);
        return records;
    }
}
