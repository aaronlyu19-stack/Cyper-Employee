package cn.caijiajia.fundcore.service.gateway.obtaindata;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.fundcore.bo.obtaindata.DivisionCodeByIdAddressResp;
import cn.caijiajia.fundcore.feign.ObtainComParamsBo;
import cn.caijiajia.fundcore.feign.ObtainComParamsService;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerInfoService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.feign.deviceInfo.FundCoreDeviceInfoService;
import cn.caijiajia.fundcore.feign.deviceInfo.bo.DeviceInfoDetailBo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.division.DivisionCodeResp;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.riskaccountengine.FundCorerRiskAccountengineService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.gateway.obtaindata.device.DistrictCodeService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundcore.util.ParallelTaskExecutor;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.personas.common.resp.UserOccupationInfoResp;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.expression.BeanFactoryResolver;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ObtainComParamsService 单元测试
 *
 * <p>测试获取业务通用参数服务的各个方法</p>
 *
 * @author 黄士民
 * @date 2025/11/17
 */
@RunWith(MockitoJUnitRunner.class)
public class ObtainComParamsServiceTest {

    @InjectMocks
    private ObtainComParamsService obtainComParamsService;

    @Mock
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @Mock
    private FundCoreCustomerInfoService fundCoreCustomerInfoService;

    @Mock
    private FundCoreDeviceInfoService fundCoreDeviceInfoService;

    @Mock
    private FundCorerRiskAccountengineService fundCorerRiskAccountengineService;

    @Mock
    private ObtainImageInfoService obtainImageInfoService;

    @Mock
    private DistrictCodeService districtCodeService;

    @Mock
    private cn.caijiajia.fundcore.configuration.Configs configs;

    private ParallelTaskExecutor parallelTaskExecutor;

    private String testUid;
    private String testCardNo;

    @Before
    public void setUp() {
        testUid = "test_user_123";
        testCardNo = "6222021234567890123";

        // 设置 ThreadLocal 的 bank 值
        DbKeyThreadlocalStore.setBankThreadLocal("TEST_BANK");

        // Mock configs 的 queryTimeOutConfig
        Map<String, Integer> queryTimeoutMap = new HashMap<>();
        queryTimeoutMap.put("OBTAIN_KEY_TIMEOUT_MILLIS", 3000); // 设置超时时间为3秒
        when(configs.getQueryTimeOutConfig()).thenReturn(queryTimeoutMap);

        // 创建真实的 ParallelTaskExecutor,并注入测试用的线程池
        parallelTaskExecutor = new ParallelTaskExecutor();
        Executor testExecutor = Executors.newFixedThreadPool(10);
        setField(parallelTaskExecutor, "obtainParamsExecutor", testExecutor);

        // 将 parallelTaskExecutor 注入到服务中
        setField(obtainComParamsService, "parallelTaskExecutor", parallelTaskExecutor);
    }

    /**
     * 测试:获取完整的业务通用参数 - 成功场景
     */
    @Test
    public void testGetComParams_Success() {
        // 准备测试数据
        UserApplyInfoResp userApplyInfo = createMockUserApplyInfo();
        DeviceInfoDetailBo deviceInfo = createMockDeviceInfo();
        CustomerCardInfoBo cardInfo = createMockCardInfo();
        Integer creditLimit = 50000;
        DivisionCodeResp divisionCode = createMockDivisionCode();
        ImageInfoResp imageInfo = createMockImageInfo();

        // Mock 服务调用
        when(fundCoreCustomerInfoService.getUserApplyInfo(eq(testUid), isNull(), isNull()))
                .thenReturn(userApplyInfo);
        when(fundCoreDeviceInfoService.getLatestDeviceInfo(testUid)).thenReturn(deviceInfo);
        when(fundCorerRiskAccountengineService.getHbLv0CreditLimitWith(testUid)).thenReturn(creditLimit);
        when(fundCoreCustomerCardService.getCardByCardNo(testUid, testCardNo)).thenReturn(cardInfo);
        when(obtainImageInfoService.getImageInfo(testUid)).thenReturn(imageInfo);
        when(districtCodeService.getDivisionInfo(userApplyInfo))
                .thenReturn(JSONObject.parseObject(JSONObject.toJSONString(divisionCode)));

        // 执行测试
        ObtainComParamsBo result = obtainComParamsService.getComParams(testUid, testCardNo);

        // 验证结果
        assertNotNull("返回结果不应为空", result);

        // 验证用户信息
        assertEquals("客户姓名应该匹配", "张三", result.getCustName());
        assertEquals("手机号应该匹配", "13800138000", result.getUserMobile());
        assertEquals("身份证号应该匹配", "110101199001011234", result.getIdCardNo());

        // 验证银行卡信息
        assertEquals("卡号应该匹配", testCardNo, result.getCardNo());
        assertEquals("银行名称应该匹配", "中国工商银行", result.getBankName());

        // 验证设备信息
        assertEquals("设备型号应该匹配", "iPhone 14 Pro", result.getModel());
        assertEquals("操作系统应该匹配", "iOS", result.getOs());

        // 验证额度信息
        assertEquals("授信额度应该匹配", creditLimit, result.getCreditLimit());
        assertEquals("还呗授信额度应该匹配", creditLimit, result.getHbCreditLimit());

        // 验证地区编码
        assertEquals("省份编码应该匹配", "110000", result.getProvinceCode());
        assertEquals("城市编码应该匹配", "110100", result.getCityCode());

        // 验证图片信息
        assertNotNull("活体照片列表不应为空", result.getLivePhotos());
        assertEquals("活体照片数量应该匹配", 4, result.getLivePhotos().size());
        assertEquals("第二张活体照片应该匹配", "live_photo_2.jpg", result.getLivePhotos2());

        // 验证服务调用次数
        verify(fundCoreCustomerInfoService, times(1)).getUserApplyInfo(eq(testUid), isNull(), isNull());
        verify(fundCoreDeviceInfoService, times(1)).getLatestDeviceInfo(testUid);
        verify(fundCorerRiskAccountengineService, times(1)).getHbLv0CreditLimitWith(testUid);
        verify(fundCoreCustomerCardService, times(1)).getCardByCardNo(testUid, testCardNo);
    }

    /**
     * 测试:用户ID为空时的处理
     */
    @Test
    public void testGetComParams_EmptyUid() {
        // 执行测试
        ObtainComParamsBo result = obtainComParamsService.getComParams("", testCardNo);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertNull("用户名应该为空", result.getName());

        // 验证没有调用任何服务
        verify(fundCoreCustomerInfoService, never()).getUserApplyInfo(anyString(), any(), any());
    }

    /**
     * 测试:卡号为空时使用用户信息中的借记卡号
     */
    @Test
    public void testGetComParams_NullCardNo_UseDebitCardNo() {
        // 准备测试数据
        UserApplyInfoResp userApplyInfo = createMockUserApplyInfo();
        userApplyInfo.setDebitCardNo("6222024567890123456");
        CustomerCardInfoBo cardInfo = createMockCardInfo();

        when(fundCoreCustomerInfoService.getUserApplyInfo(eq(testUid), isNull(), isNull()))
                .thenReturn(userApplyInfo);
        when(fundCoreCustomerCardService.getCardByCardNo(eq(testUid), eq("6222024567890123456")))
                .thenReturn(cardInfo);

        // 执行测试
        ObtainComParamsBo result = obtainComParamsService.getComParams(testUid, null);

        // 验证使用了用户信息中的借记卡号
        verify(fundCoreCustomerCardService, times(1))
                .getCardByCardNo(eq(testUid), eq("6222024567890123456"));
    }

    /**
     * 测试:获取用户信息和卡片信息
     */
    @Test
    public void testGetUserInfoAndCardInfoParams_Success() {
        // 准备测试数据
        UserApplyInfoResp userApplyInfo = createMockUserApplyInfo();
        CustomerCardInfoBo cardInfo = createMockCardInfo();

        when(fundCoreCustomerInfoService.getUserApplyInfo(eq(testUid), isNull(), isNull()))
                .thenReturn(userApplyInfo);
        when(fundCoreCustomerCardService.getCardByCardNo(testUid, testCardNo))
                .thenReturn(cardInfo);

        // 执行测试
        JSONObject result = obtainComParamsService.getUserInfoAndCardInfoParams(testUid, testCardNo);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertEquals("客户姓名应该匹配", "张三", result.getString("custName"));
        assertEquals("卡号应该匹配", testCardNo, result.getString("cardNo"));

        // 验证服务调用
        verify(fundCoreCustomerInfoService, times(1)).getUserApplyInfo(eq(testUid), isNull(), isNull());
        verify(fundCoreCustomerCardService, times(1)).getCardByCardNo(testUid, testCardNo);
    }

    /**
     * 测试:获取用户信息和设备信息
     */
    @Test
    public void testGetUserInfoAndDeviceInfoParams_Success() {
        // 准备测试数据
        UserApplyInfoResp userApplyInfo = createMockUserApplyInfo();
        DeviceInfoDetailBo deviceInfo = createMockDeviceInfo();

        when(fundCoreCustomerInfoService.getUserApplyInfo(eq(testUid), isNull(), isNull()))
                .thenReturn(userApplyInfo);
        when(fundCoreDeviceInfoService.getLatestDeviceInfo(testUid))
                .thenReturn(deviceInfo);

        // 执行测试
        JSONObject result = obtainComParamsService.getUserInfoAndDeviceInfoParams(testUid);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertEquals("客户姓名应该匹配", "张三", result.getString("custName"));
        assertEquals("设备型号应该匹配", "iPhone 14 Pro", result.getString("model"));

        // 验证服务调用
        verify(fundCoreCustomerInfoService, times(1)).getUserApplyInfo(eq(testUid), isNull(), isNull());
        verify(fundCoreDeviceInfoService, times(1)).getLatestDeviceInfo(testUid);
    }

    /**
     * 测试:获取用户图片数据
     */
    @Test
    public void testGetUserImageData_Success() {
        // 准备测试数据
        ImageInfoResp imageInfo = createMockImageInfo();

        when(obtainImageInfoService.getImageInfo(testUid)).thenReturn(imageInfo);

        // 执行测试
        JSONObject result = obtainComParamsService.getUserImageData(testUid);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertEquals("身份证正面照应该匹配", "id_card_front.jpg", result.getString("idCardFont"));
        assertEquals("身份证反面照应该匹配", "id_card_back.jpg", result.getString("idCardBack"));
        assertEquals("存储桶名称应该匹配", "image-bucket", result.getString("bucketName"));
        assertNotNull("活体照片列表不应为空", result.getJSONArray("livePhotos"));

        // 验证服务调用
        verify(obtainImageInfoService, times(1)).getImageInfo(testUid);
    }

    /**
     * 测试:获取用户图片数据 - 图片信息为空
     */
    @Test
    public void testGetUserImageData_NullImageInfo() {
        when(obtainImageInfoService.getImageInfo(testUid)).thenReturn(null);

        // 执行测试
        JSONObject result = obtainComParamsService.getUserImageData(testUid);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回的JSON应该为空", result.isEmpty());
    }

    /**
     * 测试:处理身份证地址编码
     */
    @Test
    public void testGetComParams_WithIdAddressCode() {
        // 准备测试数据
        UserApplyInfoResp userApplyInfo = createMockUserApplyInfo();
        DivisionCodeByIdAddressResp idAddressCode = createMockIdAddressCode();

        when(fundCoreCustomerInfoService.getUserApplyInfo(eq(testUid), isNull(), isNull()))
                .thenReturn(userApplyInfo);
        when(districtCodeService.getDivisionInfo(userApplyInfo))
                .thenReturn(JSONObject.parseObject(JSONObject.toJSONString(idAddressCode)));

        // 执行测试
        ObtainComParamsBo result = obtainComParamsService.getComParams(testUid, testCardNo);

        // 验证身份证地址编码
        assertNotNull("返回结果不应为空", result);
        assertEquals("身份证省份编码应该匹配", "110000", result.getIdProvinceCode());
        assertEquals("身份证城市编码应该匹配", "110100", result.getIdCityCode());
        assertEquals("身份证区域编码应该匹配", "110101", result.getIdAreaCode());
    }

    // ==================== SpEL表达式测试 ====================

    /**
     * 测试: SpEL三元表达式 - 当root对象是Map时从Map中获取uid
     *
     * 测试表达式: @fundCoreCustomerInfoService.getUserOccupationInfo(#this instanceof T(java.util.Map) ? #this.get('uid') : #this.getLendForm().getUid())
     */
    @Test
    public void testSpelExpression_UserOccupationInfo_WithMapRoot() {
        // 准备测试数据 - 注意：SpEL中instanceof需要使用T()语法
        String spelExpression = "@fundCoreCustomerInfoService.getUserOccupationInfo(#this instanceof T(java.util.Map) ? #this.get('uid') : #this.getLendForm().getUid())";

        UserOccupationInfoResp mockOccupationInfo = createMockUserOccupationInfo();
        when(fundCoreCustomerInfoService.getUserOccupationInfo(eq(testUid))).thenReturn(mockOccupationInfo);

        // 创建Map作为root对象
        Map<String, Object> rootMap = new HashMap<>();
        rootMap.put("uid", testUid);

        // 创建SpEL解析器和上下文
        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 模拟ApplicationContext，用于解析@fundCoreCustomerInfoService
        ApplicationContext mockApplicationContext = mock(ApplicationContext.class);
        when(mockApplicationContext.getBean("fundCoreCustomerInfoService")).thenReturn(fundCoreCustomerInfoService);
        context.setBeanResolver(new BeanFactoryResolver(mockApplicationContext));
        context.setRootObject(rootMap);

        // 执行SpEL表达式
        Expression expression = parser.parseExpression(spelExpression);
        Object result = expression.getValue(context);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是UserOccupationInfoResp类型", result instanceof UserOccupationInfoResp);
        assertSame("返回的对象应该是Mock对象", mockOccupationInfo, result);

        // 验证服务调用
        verify(fundCoreCustomerInfoService, times(1)).getUserOccupationInfo(eq(testUid));
    }

    /**
     * 测试: SpEL三元表达式 - 当root对象是LendTransBo时从LendForm中获取uid
     *
     * 测试表达式: @fundCoreCustomerInfoService.getUserOccupationInfo(#this instanceof java.util.Map ? #this.get('uid') : #this.getLendForm().getUid())
     */
    @Test
    public void testSpelExpression_UserOccupationInfo_WithLendTransBoRoot() {
        // 准备测试数据
        String spelExpression = "@fundCoreCustomerInfoService.getUserOccupationInfo(#this instanceof T(java.util.Map) ? #this.get('uid') : #this.getLendForm().getUid())";

        UserOccupationInfoResp mockOccupationInfo = createMockUserOccupationInfo();
        when(fundCoreCustomerInfoService.getUserOccupationInfo(eq(testUid))).thenReturn(mockOccupationInfo);

        // 创建LendTransBo作为root对象
        LendForm lendForm = new LendForm();
        lendForm.setUid(testUid);
        lendForm.setBank("TESTBANK");

        LendTransBo lendTransBo = LendTransBo.builder()
                .lendForm(lendForm)
                .bank("TESTBANK")
                .build();

        // 创建SpEL解析器和上下文
        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 模拟ApplicationContext，用于解析@fundCoreCustomerInfoService
        ApplicationContext mockApplicationContext = mock(ApplicationContext.class);
        when(mockApplicationContext.getBean("fundCoreCustomerInfoService")).thenReturn(fundCoreCustomerInfoService);
        context.setBeanResolver(new BeanFactoryResolver(mockApplicationContext));
        context.setRootObject(lendTransBo);

        // 执行SpEL表达式
        Expression expression = parser.parseExpression(spelExpression);
        Object result = expression.getValue(context);

        // 验证结果
        assertNotNull("返回结果不应为空", result);
        assertTrue("返回结果应该是UserOccupationInfoResp类型", result instanceof UserOccupationInfoResp);
        assertSame("返回的对象应该是Mock对象", mockOccupationInfo, result);

        // 验证服务调用
        verify(fundCoreCustomerInfoService, times(1)).getUserOccupationInfo(eq(testUid));
    }

    /**
     * 测试: SpEL三元表达式 - 服务返回null的情况
     */
    @Test
    public void testSpelExpression_UserOccupationInfo_ReturnsNull() {
        // 准备测试数据
        String spelExpression = "@fundCoreCustomerInfoService.getUserOccupationInfo(#this instanceof T(java.util.Map) ? #this.get('uid') : #this.getLendForm().getUid())";

        when(fundCoreCustomerInfoService.getUserOccupationInfo(eq(testUid))).thenReturn(null);

        // 创建Map作为root对象
        Map<String, Object> rootMap = new HashMap<>();
        rootMap.put("uid", testUid);

        // 创建SpEL解析器和上下文
        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 模拟ApplicationContext
        ApplicationContext mockApplicationContext = mock(ApplicationContext.class);
        when(mockApplicationContext.getBean("fundCoreCustomerInfoService")).thenReturn(fundCoreCustomerInfoService);
        context.setBeanResolver(new BeanFactoryResolver(mockApplicationContext));
        context.setRootObject(rootMap);

        // 执行SpEL表达式
        Expression expression = parser.parseExpression(spelExpression);
        Object result = expression.getValue(context);

        // 验证结果
        assertNull("服务返回null时，结果应该为null", result);

        // 验证服务调用
        verify(fundCoreCustomerInfoService, times(1)).getUserOccupationInfo(eq(testUid));
    }

    /**
     * 测试: SpEL三元表达式类型判断 - 验证instanceof正确识别Map类型
     */
    @Test
    public void testSpelExpression_InstanceofMap() {
        String spelExpression = "#this instanceof T(java.util.Map)";

        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 测试Map类型
        Map<String, Object> rootMap = new HashMap<>();
        rootMap.put("uid", testUid);
        context.setRootObject(rootMap);

        Expression expression = parser.parseExpression(spelExpression);
        Boolean result = expression.getValue(context, Boolean.class);

        assertTrue("Map类型应该被正确识别", result);
    }

    /**
     * 测试: SpEL三元表达式类型判断 - 验证instanceof正确识别非Map类型
     */
    @Test
    public void testSpelExpression_InstanceofNotMap() {
        String spelExpression = "#this instanceof T(java.util.Map)";

        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        // 测试LendTransBo类型
        LendForm lendForm = new LendForm();
        lendForm.setUid(testUid);

        LendTransBo lendTransBo = LendTransBo.builder()
                .lendForm(lendForm)
                .build();
        context.setRootObject(lendTransBo);

        Expression expression = parser.parseExpression(spelExpression);
        Boolean result = expression.getValue(context, Boolean.class);

        assertFalse("LendTransBo类型不应该被识别为Map", result);
    }

    /**
     * 测试: SpEL表达式 - 验证从Map中获取uid
     */
    @Test
    public void testSpelExpression_GetUidFromMap() {
        String spelExpression = "#this.get('uid')";

        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        Map<String, Object> rootMap = new HashMap<>();
        rootMap.put("uid", testUid);
        context.setRootObject(rootMap);

        Expression expression = parser.parseExpression(spelExpression);
        String result = expression.getValue(context, String.class);

        assertEquals("应该正确获取Map中的uid", testUid, result);
    }

    /**
     * 测试: SpEL表达式 - 验证从LendTransBo中获取uid
     */
    @Test
    public void testSpelExpression_GetUidFromLendTransBo() {
        String spelExpression = "#this.getLendForm().getUid()";

        SpelExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();

        LendForm lendForm = new LendForm();
        lendForm.setUid(testUid);

        LendTransBo lendTransBo = LendTransBo.builder()
                .lendForm(lendForm)
                .build();
        context.setRootObject(lendTransBo);

        Expression expression = parser.parseExpression(spelExpression);
        String result = expression.getValue(context, String.class);

        assertEquals("应该正确获取LendTransBo中的uid", testUid, result);
    }

    /**
     * 创建模拟的用户职业信息
     */
    private UserOccupationInfoResp createMockUserOccupationInfo() {
        UserOccupationInfoResp occupationInfo = new UserOccupationInfoResp();
        occupationInfo.setUid("aaa");
        occupationInfo.setOccupationCode("IT");
        occupationInfo.setOccupationDesc("互联网");
        return occupationInfo;
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建模拟的用户申请信息
     */
    private UserApplyInfoResp createMockUserApplyInfo() {
        UserApplyInfoResp userInfo = new UserApplyInfoResp();
        userInfo.setName("张三");
        userInfo.setMobile("13800138000");
        userInfo.setIdentificationNo("110101199001011234");
        userInfo.setSex("男");
        userInfo.setAcademic("本科");
        userInfo.setNation("汉族");
        userInfo.setMarriage("已婚");
        userInfo.setEmail("zhangsan@example.com");
        userInfo.setCjjId("cjj_123");
        userInfo.setIdentAddress("北京市东城区某某街道");
        userInfo.setIssueGroup("北京市公安局东城分局");
        userInfo.setCardValidDate("2020-01-01");
        userInfo.setCardValidDateEnd("2030-01-01");
        userInfo.setCardValidDateBegin("2020-01-01");
        userInfo.setBirthday(new Date());
        userInfo.setBirthdayStr("1990-01-01");
        userInfo.setAddress("北京市东城区某某小区");
        userInfo.setProvince("北京市");
        userInfo.setCity("北京市");
        userInfo.setCountryTown("东城区");
        userInfo.setResidence("北京市东城区");
        userInfo.setCloseName("李四");
        userInfo.setCloseMobile("13900139000");
        userInfo.setCommonName("王五");
        userInfo.setCommonMobile("13700137000");
        userInfo.setCompanyName("某某科技公司");
        userInfo.setIncome(10000L);
        userInfo.setIp("192.168.1.1");
        userInfo.setMeridian("116.407526");
        userInfo.setParallel("39.904200");
        userInfo.setBizType("credit_apply");
        userInfo.setDebitCardNo(testCardNo);
        return userInfo;
    }

    /**
     * 创建模拟的设备信息
     */
    private DeviceInfoDetailBo createMockDeviceInfo() {
        DeviceInfoDetailBo deviceInfo = new DeviceInfoDetailBo();
        deviceInfo.setOsVersion("16.0");
        deviceInfo.setModel("iPhone 14 Pro");
        deviceInfo.setOs("iOS");
        deviceInfo.setImei("123456789012345");
        deviceInfo.setIccid("89860123456789012345");
        deviceInfo.setIsRoot("0");
        deviceInfo.setBssi("-45");
        deviceInfo.setBrand("Apple");
        deviceInfo.setNetworkType("WIFI");
        deviceInfo.setClientMac("AA:BB:CC:DD:EE:FF");
        deviceInfo.setDeviceId("device_123");
        deviceInfo.setClientIp("192.168.1.100");
        deviceInfo.setSsid("TestWiFi");
        deviceInfo.setImsi("460012345678901");
        deviceInfo.setCjjId("cjj_123");
        return deviceInfo;
    }

    /**
     * 创建模拟的银行卡信息
     */
    private CustomerCardInfoBo createMockCardInfo() {
        CustomerCardInfoBo cardInfo = new CustomerCardInfoBo();
        cardInfo.setCardNo(testCardNo);
        cardInfo.setMobile("13800138000");
        cardInfo.setBankName("中国工商银行");
        cardInfo.setUname("张三");
        cardInfo.setCardType(CardType.DEBIT);
        cardInfo.setSupernetBankNo("102100099996");
        return cardInfo;
    }

    /**
     * 创建模拟的地区编码
     */
    private DivisionCodeResp createMockDivisionCode() {
        DivisionCodeResp divisionCode = new DivisionCodeResp();
        divisionCode.setProvinceCode("110000");
        divisionCode.setCityCode("110100");
        divisionCode.setAreaCode("110101");
        divisionCode.setProvince("北京市");
        divisionCode.setCity("北京市");
        divisionCode.setArea("东城区");
        return divisionCode;
    }

    /**
     * 创建模拟的身份证地址编码
     */
    private DivisionCodeByIdAddressResp createMockIdAddressCode() {
        DivisionCodeByIdAddressResp idAddressCode = new DivisionCodeByIdAddressResp();
        idAddressCode.setIdProvinceCode("110000");
        idAddressCode.setIdCityCode("110100");
        idAddressCode.setIdAreaCode("110101");
        idAddressCode.setIdProvince("北京市");
        idAddressCode.setIdCity("北京市");
        idAddressCode.setIdArea("东城区");
        return idAddressCode;
    }

    /**
     * 创建模拟的图片信息
     */
    private ImageInfoResp createMockImageInfo() {
        ImageInfoResp imageInfo = new ImageInfoResp();

        // 身份证照片
        ImageInfoResp.IdCardInfo idCardBo = new ImageInfoResp.IdCardInfo();
        idCardBo.setIdCardFont("id_card_front.jpg");
        idCardBo.setIdCardBack("id_card_back.jpg");
        imageInfo.setIdCardBo(idCardBo);

        // 存储桶
        imageInfo.setBucketName("image-bucket");

        // 活体照片
        List<String> livePhotos = Arrays.asList(
                "live_photo_1.jpg",
                "live_photo_2.jpg",
                "live_photo_3.jpg",
                "live_photo_4.jpg"
        );
        imageInfo.setLivePhotos(livePhotos);

        return imageInfo;
    }

    /**
     * 通过反射设置私有字段
     */
    private void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field: " + fieldName, e);
        }
    }
}
