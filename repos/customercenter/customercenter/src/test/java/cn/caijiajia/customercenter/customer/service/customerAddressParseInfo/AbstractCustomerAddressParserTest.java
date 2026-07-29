package cn.caijiajia.customercenter.customer.service.customerAddressParseInfo;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParserConfig;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.DistrictAreaChangeInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.service.ICustomerMainService;
import cn.caijiajia.customercenter.customer.service.district.City;
import cn.caijiajia.customercenter.customer.service.district.District;
import cn.caijiajia.customercenter.customer.service.district.DistrictAreaService;
import cn.caijiajia.customercenter.customer.service.district.Province;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.apache.commons.lang3.StringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * AbstractCustomerAddressParser 单元测试类
 *
 * 测试策略说明：
 * AbstractCustomerAddressParser 是一个抽象类，定义了客户地址信息解析的核心逻辑框架。
 * 由于是抽象类，测试时需要创建一个具体实现类来测试其非抽象方法。
 *
 * 测试覆盖说明：
 * 1. 测试所有 public 方法（isSupported、parseByUid、parse、parseProvinceAndCityAndDistrict、newAddressParse、matcherParseAddress）
 * 2. 测试所有 protected 方法（doParseByUid、getIdCardAddress、getAddressInfo、getIdCardNo、getCompanyName、getMobile、
 *    getApplyLbsAddress、findCustomerMainInfoByUid、initCustomerAddressParseResult、setProvinceCityCodeAndName、
 *    setProvinceCityDistrictCodeAndName、replaceNewestPcd、setProvinceCodeAndName、replaceMunicipalityAndRegion）
 * 3. 测试各种边界情况和异常场景
 *
 * 测试覆盖的主要功能点：
 * - 解析类型判断和支持性验证
 * - 地址解析主流程（包括空值处理、正常解析、异常处理）
 * - 省市区信息的填充和更新
 * - 行政区变更数据的替换逻辑
 * - 自治区和特别行政区的识别和替换
 * - 地址解析的灰度开关控制（新旧解析逻辑切换）
 * - 各种辅助方法的数据获取逻辑
 *
 * @author 林选伟
 * @date 2025-10-24
 */
public class AbstractCustomerAddressParserTest extends BaseMockTest {

    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private DistrictAreaService districtAreaService;

    @Mock
    private CustomerConfigs configs;

    @Mock
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Mock
    private AddressParserService addressParserService;

    private TestCustomerAddressParser testParser;

    /**
     * 测试用的具体实现类
     * 继承抽象类，实现抽象方法
     */
    private class TestCustomerAddressParser extends AbstractCustomerAddressParser {

        @Override
        protected CustomerParseAddressTypeEnum getSupportedParseType() {
            return CustomerParseAddressTypeEnum.ID_CARD_ADDRESS;
        }

        @Override
        protected String getParseValue(String uid) {
            CustomerMainInfo info = findCustomerMainInfoByUid(uid);
            return info != null ? info.getIdentificationAddress() : null;
        }

        @Override
        protected CustomerAddressParseInfoBo parseValue(String value) {
            if (StringUtils.isBlank(value)) {
                return initCustomerAddressParseResult(value);
            }
            return parseProvinceAndCityAndDistrict(value);
        }
    }

    @Before
    public void setUp() {
        testParser = new TestCustomerAddressParser();
        // 手动注入依赖（因为 @InjectMocks 对抽象类的内部类支持有限）
        testParser.customerMainService = customerMainService;
        testParser.districtAreaService = districtAreaService;
        testParser.configs = configs;
        // 使用反射设置私有字段
        setPrivateField(testParser, "customerAddressInfoRepo", customerAddressInfoRepo);
        setPrivateField(testParser, "addressParserService", addressParserService);
    }

    @After
    public void tearDown() {
        // 清理 ThreadLocal
        ParameterThreadLocal.clear();
    }

    /**
     * 使用反射设置私有字段
     */
    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = AbstractCustomerAddressParser.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            fail("Failed to set private field: " + fieldName);
        }
    }

    // ==================== isSupported 方法测试 ====================

    /**
     * 测试是否支持解析类型 - 支持的类型
     */
    @Test
    public void testIsSupported_SupportedType_ReturnTrue() {
        // 执行测试
        boolean result = testParser.isSupported(CustomerParseAddressTypeEnum.ID_CARD_ADDRESS);

        // 验证结果
        assertTrue(result);
    }

    /**
     * 测试是否支持解析类型 - 不支持的类型
     */
    @Test
    public void testIsSupported_UnsupportedType_ReturnFalse() {
        // 执行测试
        boolean result = testParser.isSupported(CustomerParseAddressTypeEnum.MOBILE);

        // 验证结果
        assertFalse(result);
    }

    // ==================== parseByUid 方法测试 ====================

    /**
     * 测试根据uid解析 - 解析成功并替换最新区域编码
     */
    @Test
    public void testParseByUid_ParseSuccess_ReplaceNewestPcd() {
        // 准备数据
        String uid = "test-uid-001";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setUid(uid);
        customerMainInfo.setIdentificationAddress("广东省深圳市福田区");

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        District district = new District();
        district.setCode("440304");
        district.setDistrict("福田区");
        district.setProvince(province);
        district.setCity(city);

        DistrictAreaChangeInfo changeInfo = new DistrictAreaChangeInfo();
        changeInfo.setNewestCode("440305");
        changeInfo.setNewestDistrict("南山区");

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);
        when(configs.getNewAddressParseSwitch()).thenReturn(0);
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);
        when(districtAreaService.findNewestAreaData("440000")).thenReturn(null);
        when(districtAreaService.findNewestAreaData("440300")).thenReturn(null);
        when(districtAreaService.findNewestAreaData("440304")).thenReturn(changeInfo);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertTrue(result.isParseSuccess());
        // 验证区域编码被替换为最新的
        assertEquals("440305", result.getDistrictCode());
        assertEquals("南山区", result.getDistrictName());
    }

    /**
     * 测试根据uid解析 - 解析值为空
     */
    @Test
    public void testParseByUid_ParseValueEmpty_ReturnInitResult() {
        // 准备数据
        String uid = "test-uid-002";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setUid(uid);
        customerMainInfo.setIdentificationAddress(null);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertFalse(result.isParseSuccess());
        assertEquals(CustomerParseAddressTypeEnum.ID_CARD_ADDRESS.getCode(), result.getParseType());
    }

    // ==================== parse 方法测试 ====================

    /**
     * 测试解析地址 - 成功解析并设置uid
     */
    @Test
    public void testParse_Success_SetUid() {
        // 准备数据
        String uid = "test-uid-003";
        String address = "北京市海淀区";
        ParameterThreadLocal.setUid(uid);

        Province province = new Province();
        province.setCode("110000");
        province.setDistrict("北京市");

        City city = new City();
        city.setCode("110100");
        city.setDistrict("市辖区");
        city.setProvince(province);

        District district = new District();
        district.setCode("110108");
        district.setDistrict("海淀区");
        district.setProvince(province);
        district.setCity(city);

        // Mock 依赖
        when(configs.getNewAddressParseSwitch()).thenReturn(0);
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);
        when(districtAreaService.findNewestAreaData(anyString())).thenReturn(null);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parse(address);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertTrue(result.isParseSuccess());
        assertEquals("110000", result.getProvinceCode());
        assertEquals("北京市", result.getProvinceName());
    }

    /**
     * 测试解析地址 - 地址为空
     */
    @Test
    public void testParse_EmptyAddress_ReturnInitResult() {
        // 准备数据
        String uid = "test-uid-004";
        ParameterThreadLocal.setUid(uid);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parse("");

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertFalse(result.isParseSuccess());
    }

    // ==================== doParseByUid 方法测试 ====================

    /**
     * 测试开始解析 - 正常情况
     */
    @Test
    public void testDoParseByUid_NormalCase_Success() {
        // 准备数据
        String uid = "test-uid-005";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setUid(uid);
        customerMainInfo.setIdentificationAddress("上海市浦东新区");

        Province province = new Province();
        province.setCode("310000");
        province.setDistrict("上海市");

        City city = new City();
        city.setCode("310100");
        city.setDistrict("市辖区");
        city.setProvince(province);

        District district = new District();
        district.setCode("310115");
        district.setDistrict("浦东新区");
        district.setProvince(province);
        district.setCity(city);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);
        when(configs.getNewAddressParseSwitch()).thenReturn(0);
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);
        when(districtAreaService.findNewestAreaData(anyString())).thenReturn(null);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.doParseByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        assertTrue(result.isParseSuccess());
    }

    // ==================== getIdCardAddress 方法测试 ====================

    /**
     * 测试获取身份证地址 - 客户存在
     */
    @Test
    public void testGetIdCardAddress_CustomerExists_ReturnAddress() {
        // 准备数据
        String uid = "test-uid-006";
        String expectedAddress = "广东省广州市天河区";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setIdentificationAddress(expectedAddress);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);

        // 执行测试
        String result = testParser.getIdCardAddress(uid);

        // 验证结果
        assertEquals(expectedAddress, result);
    }

    /**
     * 测试获取身份证地址 - 客户不存在
     */
    @Test
    public void testGetIdCardAddress_CustomerNotExists_ReturnNull() {
        // 准备数据
        String uid = "test-uid-007";

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(null);

        // 执行测试
        String result = testParser.getIdCardAddress(uid);

        // 验证结果
        assertNull(result);
    }

    // ==================== getAddressInfo 方法测试 ====================

    /**
     * 测试获取用户地址信息
     */
    @Test
    public void testGetAddressInfo_Success() {
        // 准备数据
        String uid = "test-uid-008";
        String addressType = CustomerAddressType.APPLY_LBS_ADDRESS.name();
        CustomerAddressInfo expectedInfo = new CustomerAddressInfo();
        expectedInfo.setUid(uid);

        // Mock 依赖
        when(customerAddressInfoRepo.findCustomerAddressInfoByAddressType(uid, addressType))
                .thenReturn(expectedInfo);

        // 执行测试
        CustomerAddressInfo result = testParser.getAddressInfo(uid, addressType);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        verify(customerAddressInfoRepo, times(1))
                .findCustomerAddressInfoByAddressType(uid, addressType);
    }

    // ==================== getIdCardNo 方法测试 ====================

    /**
     * 测试获取身份证号码 - 客户存在
     */
    @Test
    public void testGetIdCardNo_CustomerExists_ReturnCertificateNo() {
        // 准备数据
        String uid = "test-uid-009";
        String expectedCertificateNo = "440106199001011234";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setCertificateNo(expectedCertificateNo);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);

        // 执行测试
        String result = testParser.getIdCardNo(uid);

        // 验证结果
        assertEquals(expectedCertificateNo, result);
    }

    /**
     * 测试获取身份证号码 - 客户不存在
     */
    @Test
    public void testGetIdCardNo_CustomerNotExists_ReturnNull() {
        // 准备数据
        String uid = "test-uid-010";

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(null);

        // 执行测试
        String result = testParser.getIdCardNo(uid);

        // 验证结果
        assertNull(result);
    }

    // ==================== getCompanyName 方法测试 ====================

    /**
     * 测试获取公司名称 - 客户存在
     */
    @Test
    public void testGetCompanyName_CustomerExists_ReturnCompanyName() {
        // 准备数据
        String uid = "test-uid-011";
        String expectedCompanyName = "深圳市测试科技有限公司";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setWorkCompanyName(expectedCompanyName);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);

        // 执行测试
        String result = testParser.getCompanyName(uid);

        // 验证结果
        assertEquals(expectedCompanyName, result);
    }

    /**
     * 测试获取公司名称 - 客户不存在
     */
    @Test
    public void testGetCompanyName_CustomerNotExists_ReturnNull() {
        // 准备数据
        String uid = "test-uid-012";

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(null);

        // 执行测试
        String result = testParser.getCompanyName(uid);

        // 验证结果
        assertNull(result);
    }

    // ==================== getMobile 方法测试 ====================

    /**
     * 测试获取手机号码 - 客户存在
     */
    @Test
    public void testGetMobile_CustomerExists_ReturnMobile() {
        // 准备数据
        String uid = "test-uid-013";
        String expectedMobile = "13800138000";
        CustomerMainInfo customerMainInfo = new CustomerMainInfo();
        customerMainInfo.setLatestMobile(expectedMobile);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(customerMainInfo);

        // 执行测试
        String result = testParser.getMobile(uid);

        // 验证结果
        assertEquals(expectedMobile, result);
    }

    /**
     * 测试获取手机号码 - 客户不存在
     */
    @Test
    public void testGetMobile_CustomerNotExists_ReturnNull() {
        // 准备数据
        String uid = "test-uid-014";

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(null);

        // 执行测试
        String result = testParser.getMobile(uid);

        // 验证结果
        assertNull(result);
    }

    // ==================== getApplyLbsAddress 方法测试 ====================

    /**
     * 测试获取LBS地址信息 - 地址存在
     */
    @Test
    public void testGetApplyLbsAddress_AddressExists_ReturnAddress() {
        // 准备数据
        String uid = "test-uid-015";
        String expectedAddress = "广东省深圳市南山区科技园";
        CustomerAddressInfo addressInfo = new CustomerAddressInfo();
        addressInfo.setAddress(expectedAddress);

        // Mock 依赖
        when(customerAddressInfoRepo.findCustomerAddressInfoByAddressType(
                uid, CustomerAddressType.APPLY_LBS_ADDRESS.name())).thenReturn(addressInfo);

        // 执行测试
        String result = testParser.getApplyLbsAddress(uid);

        // 验证结果
        assertEquals(expectedAddress, result);
    }

    /**
     * 测试获取LBS地址信息 - 地址不存在
     */
    @Test
    public void testGetApplyLbsAddress_AddressNotExists_ReturnNull() {
        // 准备数据
        String uid = "test-uid-016";

        // Mock 依赖
        when(customerAddressInfoRepo.findCustomerAddressInfoByAddressType(
                uid, CustomerAddressType.APPLY_LBS_ADDRESS.name())).thenReturn(null);

        // 执行测试
        String result = testParser.getApplyLbsAddress(uid);

        // 验证结果
        assertNull(result);
    }

    // ==================== findCustomerMainInfoByUid 方法测试 ====================

    /**
     * 测试根据uid获取客户信息
     */
    @Test
    public void testFindCustomerMainInfoByUid_Success() {
        // 准备数据
        String uid = "test-uid-017";
        CustomerMainInfo expectedInfo = new CustomerMainInfo();
        expectedInfo.setUid(uid);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(uid)).thenReturn(expectedInfo);

        // 执行测试
        CustomerMainInfo result = testParser.findCustomerMainInfoByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());
        verify(customerMainService, times(1)).findCustomerByUid(uid);
    }

    // ==================== initCustomerAddressParseResult 方法测试 ====================

    /**
     * 测试初始化解析结果
     */
    @Test
    public void testInitCustomerAddressParseResult_Success() {
        // 准备数据
        String value = "test address";

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.initCustomerAddressParseResult(value);

        // 验证结果
        assertNotNull(result);
        assertEquals(value, result.getParseValue());
        assertEquals(CustomerParseAddressTypeEnum.ID_CARD_ADDRESS.getCode(), result.getParseType());
    }

    // ==================== setProvinceCityCodeAndName 方法测试 ====================

    /**
     * 测试设置省市名称和编码
     */
    @Test
    public void testSetProvinceCityCodeAndName_Success() {
        // 准备数据
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        // 执行测试
        testParser.setProvinceCityCodeAndName(result, city);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvinceName());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCityName());
    }

    // ==================== setProvinceCityDistrictCodeAndName 方法测试 ====================

    /**
     * 测试设置省市区名称和编码
     */
    @Test
    public void testSetProvinceCityDistrictCodeAndName_Success() {
        // 准备数据
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        District district = new District();
        district.setCode("440304");
        district.setDistrict("福田区");
        district.setProvince(province);
        district.setCity(city);

        // 执行测试
        testParser.setProvinceCityDistrictCodeAndName(result, district);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvinceName());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCityName());
        assertEquals("440304", result.getDistrictCode());
        assertEquals("福田区", result.getDistrictName());
    }

    // ==================== replaceNewestPcd 方法测试 ====================

    /**
     * 测试替换最新的省市区编码 - 所有编码都有变更
     */
    @Test
    public void testReplaceNewestPcd_AllChanged_Success() {
        // 准备数据
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();
        result.setProvinceCode("440000");
        result.setProvinceName("广东省");
        result.setCityCode("440300");
        result.setCityName("深圳市");
        result.setDistrictCode("440304");
        result.setDistrictName("福田区");

        DistrictAreaChangeInfo provinceChange = new DistrictAreaChangeInfo();
        provinceChange.setNewestCode("440001");
        provinceChange.setNewestDistrict("新广东省");

        DistrictAreaChangeInfo cityChange = new DistrictAreaChangeInfo();
        cityChange.setNewestCode("440301");
        cityChange.setNewestDistrict("新深圳市");

        DistrictAreaChangeInfo districtChange = new DistrictAreaChangeInfo();
        districtChange.setNewestCode("440305");
        districtChange.setNewestDistrict("南山区");

        // Mock 依赖
        when(districtAreaService.findNewestAreaData("440000")).thenReturn(provinceChange);
        when(districtAreaService.findNewestAreaData("440300")).thenReturn(cityChange);
        when(districtAreaService.findNewestAreaData("440304")).thenReturn(districtChange);

        // 执行测试
        testParser.replaceNewestPcd(result);

        // 验证结果
        assertEquals("440001", result.getProvinceCode());
        assertEquals("新广东省", result.getProvinceName());
        assertEquals("440301", result.getCityCode());
        assertEquals("新深圳市", result.getCityName());
        assertEquals("440305", result.getDistrictCode());
        assertEquals("南山区", result.getDistrictName());
    }

    /**
     * 测试替换最新的省市区编码 - 无变更数据
     */
    @Test
    public void testReplaceNewestPcd_NoChange_KeepOriginal() {
        // 准备数据
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();
        result.setProvinceCode("440000");
        result.setProvinceName("广东省");
        result.setCityCode("440300");
        result.setCityName("深圳市");
        result.setDistrictCode("440304");
        result.setDistrictName("福田区");

        // Mock 依赖
        when(districtAreaService.findNewestAreaData(anyString())).thenReturn(null);

        // 执行测试
        testParser.replaceNewestPcd(result);

        // 验证结果 - 保持原值
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvinceName());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCityName());
        assertEquals("440304", result.getDistrictCode());
        assertEquals("福田区", result.getDistrictName());
    }

    /**
     * 测试替换最新的省市区编码 - 编码为空
     */
    @Test
    public void testReplaceNewestPcd_EmptyCode_NoAction() {
        // 准备数据
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        // 执行测试
        testParser.replaceNewestPcd(result);

        // 验证结果 - 不应该调用任何查询
        verify(districtAreaService, never()).findNewestAreaData(anyString());
    }

    // ==================== setProvinceCodeAndName 方法测试 ====================

    /**
     * 测试填充省份名称和编码
     */
    @Test
    public void testSetProvinceCodeAndName_Success() {
        // 准备数据
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        // 执行测试
        testParser.setProvinceCodeAndName(result, province);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvinceName());
    }

    // ==================== parseProvinceAndCityAndDistrict 方法测试 ====================

    /**
     * 测试解析省市区 - 旧地址解析（switch=0）
     */
    @Test
    public void testParseProvinceAndCityAndDistrict_OldParse_Success() {
        // 准备数据
        String address = "广东省深圳市福田区华强北路";

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        District district = new District();
        district.setCode("440304");
        district.setDistrict("福田区");
        district.setProvince(province);
        district.setCity(city);

        // Mock 依赖
        when(configs.getNewAddressParseSwitch()).thenReturn(0);
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);
        when(districtAreaService.findNewestAreaData(anyString())).thenReturn(null);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseProvinceAndCityAndDistrict(address);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isParseSuccess());
        assertEquals("440000", result.getProvinceCode());
        assertEquals("440300", result.getCityCode());
        assertEquals("440304", result.getDistrictCode());
    }

    /**
     * 测试解析省市区 - 新地址解析并对比返回新结果（switch=2）
     */
    @Test
    public void testParseProvinceAndCityAndDistrict_NewParseAndCompare_ReturnNew() {
        // 准备数据
        String address = "广东省深圳市南山区科技园";

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        District district = new District();
        district.setCode("440305");
        district.setDistrict("南山区");
        district.setProvince(province);
        district.setCity(city);

        AddressParserService.AddressParserResult parserResult = new AddressParserService.AddressParserResult();
        parserResult.setProvinceCode("440000");
        parserResult.setProvinceName("广东省");
        parserResult.setCityCode("440300");
        parserResult.setCityName("深圳市");
        parserResult.setDistrictCode("440305");
        parserResult.setDistrictName("南山区");
        parserResult.setDetailAddress("科技园");

        // Mock 依赖
        when(configs.getNewAddressParseSwitch()).thenReturn(2);
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);
        when(districtAreaService.findNewestAreaData(anyString())).thenReturn(null);
        when(addressParserService.parseAddress(anyString())).thenReturn(parserResult);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseProvinceAndCityAndDistrict(address);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isParseSuccess());
        assertEquals("440000", result.getProvinceCode());
        assertEquals("440300", result.getCityCode());
        assertEquals("440305", result.getDistrictCode());
    }

    /**
     * 测试解析省市区 - 新地址解析抛异常返回旧结果（switch=2）
     */
    @Test
    public void testParseProvinceAndCityAndDistrict_NewParseException_ReturnOld() {
        // 准备数据
        String address = "广东省深圳市福田区";

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        District district = new District();
        district.setCode("440304");
        district.setDistrict("福田区");
        district.setProvince(province);
        district.setCity(city);

        // Mock 依赖
        when(configs.getNewAddressParseSwitch()).thenReturn(2);
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);
        when(districtAreaService.findNewestAreaData(anyString())).thenReturn(null);
        when(addressParserService.parseAddress(anyString())).thenThrow(new RuntimeException("解析失败"));

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseProvinceAndCityAndDistrict(address);

        // 验证结果 - 应该返回旧解析结果
        assertNotNull(result);
        assertTrue(result.isParseSuccess());
        assertEquals("440000", result.getProvinceCode());
    }

    /**
     * 测试解析省市区 - 只使用新解析（switch=3）
     */
    @Test
    public void testParseProvinceAndCityAndDistrict_OnlyNewParse_Success() {
        // 准备数据
        String address = "北京市朝阳区";

        AddressParserService.AddressParserResult parserResult = new AddressParserService.AddressParserResult();
        parserResult.setProvinceCode("110000");
        parserResult.setProvinceName("北京市");
        parserResult.setCityCode("110100");
        parserResult.setCityName("市辖区");
        parserResult.setDistrictCode("110105");
        parserResult.setDistrictName("朝阳区");

        // Mock 依赖
        when(configs.getNewAddressParseSwitch()).thenReturn(3);
        when(addressParserService.parseAddress(anyString())).thenReturn(parserResult);

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseProvinceAndCityAndDistrict(address);

        // 验证结果
        assertNotNull(result);
        assertEquals("110000", result.getProvinceCode());
        assertEquals("110105", result.getDistrictCode());
        // 不应该调用旧的解析逻辑
        verify(districtAreaService, never()).findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString());
    }

    /**
     * 测试解析省市区 - 只使用新解析但抛异常（switch=3）
     */
    @Test
    public void testParseProvinceAndCityAndDistrict_OnlyNewParseException_ReturnInit() {
        // 准备数据
        String address = "北京市朝阳区";

        // Mock 依赖
        when(configs.getNewAddressParseSwitch()).thenReturn(3);
        when(addressParserService.parseAddress(anyString())).thenThrow(new RuntimeException("解析失败"));

        // 执行测试
        CustomerAddressParseInfoBo result = testParser.parseProvinceAndCityAndDistrict(address);

        // 验证结果 - 解析失败，返回初始化结果
        assertNotNull(result);
        assertFalse(result.isParseSuccess());
    }

    // ==================== matcherParseAddress 方法测试 ====================

    /**
     * 测试正则匹配解析地址 - 完整的省市区信息
     */
    @Test
    public void testMatcherParseAddress_FullAddress_Success() {
        // 准备数据
        String address = "广东省深圳市福田区华强北路";
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440300");
        city.setDistrict("深圳市");
        city.setProvince(province);

        District district = new District();
        district.setCode("440304");
        district.setDistrict("福田区");
        district.setProvince(province);
        district.setCity(city);

        // Mock 依赖
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(district);

        // 执行测试
        testParser.matcherParseAddress(address, result);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertEquals("440300", result.getCityCode());
        assertEquals("440304", result.getDistrictCode());
        assertNotNull(result.getDetailAddress());
    }

    /**
     * 测试正则匹配解析地址 - 只有省市信息
     */
    @Test
    public void testMatcherParseAddress_OnlyProvinceCity_Success() {
        // 准备数据
        String address = "广东省广州市";
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        City city = new City();
        city.setCode("440100");
        city.setDistrict("广州市");
        city.setProvince(province);

        // Mock 依赖
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(districtAreaService.findDistrictByProvinceCityDistrictTown(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(districtAreaService.findDistrictByProvinceDistrictAndCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(districtAreaService.findCityByProvinceCity(anyString(), anyString())).thenReturn(city);

        // 执行测试
        testParser.matcherParseAddress(address, result);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertEquals("440100", result.getCityCode());
        assertNull(result.getDistrictCode());
    }

    /**
     * 测试正则匹配解析地址 - 只有省份信息
     */
    @Test
    public void testMatcherParseAddress_OnlyProvince_Success() {
        // 准备数据
        String address = "广东省";
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        Province province = new Province();
        province.setCode("440000");
        province.setDistrict("广东省");

        // Mock 依赖
        when(districtAreaService.findDistrictByProvinceCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(districtAreaService.findDistrictByProvinceCityDistrictTown(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(districtAreaService.findDistrictByProvinceDistrictAndCityDistrict(anyString(), anyString(), anyString()))
                .thenReturn(null);
        when(districtAreaService.findCityByProvinceCity(anyString(), anyString())).thenReturn(null);
        when(districtAreaService.findProvinceByName(anyString())).thenReturn(province);

        // 执行测试
        testParser.matcherParseAddress(address, result);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertNull(result.getCityCode());
        assertNull(result.getDistrictCode());
    }

    // ==================== newAddressParse 方法测试 ====================

    /**
     * 测试新地址解析 - 成功
     */
    @Test
    public void testNewAddressParse_Success() {
        // 准备数据
        String address = "广东省深圳市南山区科技园";
        CustomerAddressParseInfoBo result = new CustomerAddressParseInfoBo();

        AddressParserService.AddressParserResult parserResult = new AddressParserService.AddressParserResult();
        parserResult.setProvinceCode("440000");
        parserResult.setProvinceName("广东省");
        parserResult.setCityCode("440300");
        parserResult.setCityName("深圳市");
        parserResult.setDistrictCode("440305");
        parserResult.setDistrictName("南山区");
        parserResult.setDetailAddress("科技园");

        // Mock 依赖
        when(addressParserService.parseAddress(address)).thenReturn(parserResult);

        // 执行测试
        testParser.newAddressParse(address, result);

        // 验证结果
        assertEquals("440000", result.getProvinceCode());
        assertEquals("广东省", result.getProvinceName());
        assertEquals("440300", result.getCityCode());
        assertEquals("深圳市", result.getCityName());
        assertEquals("440305", result.getDistrictCode());
        assertEquals("南山区", result.getDistrictName());
        assertEquals("科技园", result.getDetailAddress());
    }

    // ==================== replaceMunicipalityAndRegion 方法测试 ====================

    /**
     * 测试替换自治区和特别行政区 - 内蒙古自治区（完整）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_InnerMongoliaFull_NoChange() {
        // 准备数据
        String address = "内蒙古自治区呼和浩特市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果 - 已包含"自治区"，不需要替换
        assertEquals(address, result);
    }

    /**
     * 测试替换自治区和特别行政区 - 内蒙古（缺少自治区）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_InnerMongoliaShort_AddSuffix() {
        // 准备数据
        String address = "内蒙古呼和浩特市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果 - 应该补充"自治区"
        assertTrue(result.contains("内蒙古自治区"));
    }

    /**
     * 测试替换自治区和特别行政区 - 广西壮族自治区（完整）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_GuangxiFull_NoChange() {
        // 准备数据
        String address = "广西壮族自治区南宁市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertEquals(address, result);
    }

    /**
     * 测试替换自治区和特别行政区 - 广西（缺少自治区）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_GuangxiShort_AddSuffix() {
        // 准备数据
        String address = "广西南宁市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertTrue(result.contains("广西壮族自治区"));
    }

    /**
     * 测试替换自治区和特别行政区 - 新疆维吾尔自治区（完整）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_XinjiangFull_NoChange() {
        // 准备数据
        String address = "新疆维吾尔自治区乌鲁木齐市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertEquals(address, result);
    }

    /**
     * 测试替换自治区和特别行政区 - 新疆（缺少自治区）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_XinjiangShort_AddSuffix() {
        // 准备数据
        String address = "新疆乌鲁木齐市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertTrue(result.contains("新疆维吾尔自治区"));
    }

    /**
     * 测试替换自治区和特别行政区 - 香港特别行政区（完整）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_HongKongFull_NoChange() {
        // 准备数据
        String address = "香港特别行政区中西区";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertEquals(address, result);
    }

    /**
     * 测试替换自治区和特别行政区 - 香港（缺少特别行政区）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_HongKongShort_AddSuffix() {
        // 准备数据
        String address = "香港中西区";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertTrue(result.contains("香港特别行政区"));
    }

    /**
     * 测试替换自治区和特别行政区 - 澳门特别行政区（完整）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_MacaoFull_NoChange() {
        // 准备数据
        String address = "澳门特别行政区花地玛堂区";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertEquals(address, result);
    }

    /**
     * 测试替换自治区和特别行政区 - 澳门（缺少特别行政区）
     */
    @Test
    public void testReplaceMunicipalityAndRegion_MacaoShort_AddSuffix() {
        // 准备数据
        String address = "澳门花地玛堂区";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果
        assertTrue(result.contains("澳门特别行政区"));
    }

    /**
     * 测试替换自治区和特别行政区 - 普通省份不受影响
     */
    @Test
    public void testReplaceMunicipalityAndRegion_NormalProvince_NoChange() {
        // 准备数据
        String address = "广东省深圳市";

        // 执行测试
        String result = testParser.replaceMunicipalityAndRegion(address);

        // 验证结果 - 普通省份不受影响
        assertEquals(address, result);
    }
}
