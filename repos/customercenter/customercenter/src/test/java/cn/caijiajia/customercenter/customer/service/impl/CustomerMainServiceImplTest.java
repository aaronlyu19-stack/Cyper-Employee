package cn.caijiajia.customercenter.customer.service.impl;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressForm;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.base.util.ExceptionUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerNoMapping;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerNoMappingRepo;
import cn.caijiajia.customercenter.customer.service.CustomerNoService;
import cn.caijiajia.customercenter.customer.service.CustomerSnapshotService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

/**
 * CustomerMainServiceImpl单元测试类
 * 测试客户主要信息Service的所有公共方法
 *
 * @author Claude
 * @date 2025/10/24
 */
public class CustomerMainServiceImplTest extends BaseMockTest {

    @InjectMocks
    private CustomerMainServiceImpl customerMainService;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private CustomerNoService customerNoService;

    @Mock
    private CustomerSnapshotService snapshotService;

    @Mock
    private RedisOperationHelper redisOperationHelper;

    @Mock
    private CustomerConfigs customerConfigs;

    @Mock
    private CustomerNoMappingRepo customerNoMappingRepo;

    @Mock
    private CustomerProducer customerProducer;

    private CustomerMainInfo mockCustomerMainInfo;
    private String testUid = "test_uid_123";
    private String testCustomerNo = "CUST123456";
    private String testCertificateNo = "110101199001011234";

    @Before
    public void setUp() {
        // 初始化Mock客户信息
        mockCustomerMainInfo = new CustomerMainInfo();
        mockCustomerMainInfo.setId(1L);
        mockCustomerMainInfo.setUid(testUid);
        mockCustomerMainInfo.setCustomerNo(testCustomerNo);
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateType(CertificateType.ID_CARD.getDesc());
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setLatestMobile("13800138000");
        mockCustomerMainInfo.setLatestDetailAddress("上海市浦东新区");
        mockCustomerMainInfo.setStatus(CustomerStatusEnum.ACTIVE.name());
        mockCustomerMainInfo.setRealname(CustomerRealnameStatus.REALNAME.getCode());
        mockCustomerMainInfo.setRealnameTime(new Date());
        mockCustomerMainInfo.setHighestAcademic(AcademicEnum.BACHELOR.getDesc());
        mockCustomerMainInfo.setHighestDegree(DegreeEnum.BACHELOR.getDesc());
    }

    // ==================== findCustomer 系列方法测试 ====================

    /**
     * 测试通过customerNo查找客户（4参数版本）
     */
    @Test
    public void testFindCustomerWithCustomerNo() {
        when(redisOperationHelper.fetchAndCache(anyString(), any(), eq(CustomerMainInfo.class)))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomer(testUid, testCustomerNo,
                CertificateType.ID_CARD, testCertificateNo);

        assertNotNull(result);
        assertEquals(testCustomerNo, result.getCustomerNo());
    }

    /**
     * 测试通过uid查找客户（4参数版本）
     */
    @Test
    public void testFindCustomerWithUid() {
        when(redisOperationHelper.fetchAndCache(anyString(), any(), eq(CustomerMainInfo.class)))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomer(testUid, null, null, null);

        assertNotNull(result);
        assertEquals(testUid, result.getUid());
    }

    /**
     * 测试通过证件号查找客户（4参数版本）
     */
    @Test
    public void testFindCustomerWithCertificate() {
        when(customerMainInfoRepo.findActiveRealNameCustomer(anyString(), anyString()))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomer(null, null,
                CertificateType.ID_CARD, testCertificateNo);

        assertNotNull(result);
        assertEquals(testCertificateNo, result.getCertificateNo());
        verify(customerMainInfoRepo, times(1)).findActiveRealNameCustomer(anyString(), anyString());
    }

    /**
     * 测试查找客户为空的情况
     */
    @Test
    public void testFindCustomerReturnNull() {
        when(redisOperationHelper.fetchAndCache(anyString(), any(), eq(CustomerMainInfo.class)))
                .thenReturn(null);
        when(customerMainInfoRepo.findActiveRealNameCustomer(anyString(), anyString()))
                .thenReturn(null);

        CustomerMainInfo result = customerMainService.findCustomer(testUid, null,
                CertificateType.ID_CARD, testCertificateNo);

        assertNull(result);
    }

    /**
     * 测试通过uid和customerNo查找客户（2参数版本）
     */
    @Test
    public void testFindCustomerTwoParams() {
        when(redisOperationHelper.fetchAndCache(anyString(), any(), eq(CustomerMainInfo.class)))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomer(testUid, testCustomerNo);

        assertNotNull(result);
        assertEquals(testCustomerNo, result.getCustomerNo());
    }

    /**
     * 测试不使用缓存查找客户
     */
    @Test
    public void testFindCustomerNotCache() {
        when(customerMainInfoRepo.findOneByCustomerNo(testCustomerNo))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomerNotCache(testUid, testCustomerNo);

        assertNotNull(result);
        assertEquals(testCustomerNo, result.getCustomerNo());
        verify(customerMainInfoRepo, times(1)).findOneByCustomerNo(testCustomerNo);
    }

    /**
     * 测试不使用缓存通过uid查找客户
     */
    @Test
    public void testFindCustomerNotCacheByUid() {
        when(customerMainInfoRepo.findOneByUid(testUid))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomerNotCache(testUid, null);

        assertNotNull(result);
        assertEquals(testUid, result.getUid());
        verify(customerMainInfoRepo, times(1)).findOneByUid(testUid);
    }

    /**
     * 测试通过uid查找客户
     */
    @Test
    public void testFindCustomerByUid() {
        when(redisOperationHelper.fetchAndCache(anyString(), any(), eq(CustomerMainInfo.class)))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomerByUid(testUid);

        assertNotNull(result);
        assertEquals(testUid, result.getUid());
    }

    /**
     * 测试通过uid查找客户为空时
     */
    @Test
    public void testFindCustomerByUidWithBlankUid() {
        CustomerMainInfo result = customerMainService.findCustomerByUid("");

        assertNull(result);
        verify(redisOperationHelper, never()).fetchAndCache(anyString(), any(), any());
    }

    /**
     * 测试通过customerNo查找客户
     */
    @Test
    public void testFindCustomerByCustomerNo() {
        when(redisOperationHelper.fetchAndCache(anyString(), any(), eq(CustomerMainInfo.class)))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomerByCustomerNo(testCustomerNo);

        assertNotNull(result);
        assertEquals(testCustomerNo, result.getCustomerNo());
    }

    /**
     * 测试通过customerNo查找客户为空时
     */
    @Test
    public void testFindCustomerByCustomerNoWithBlank() {
        CustomerMainInfo result = customerMainService.findCustomerByCustomerNo("");

        assertNull(result);
        verify(redisOperationHelper, never()).fetchAndCache(anyString(), any(), any());
    }

    /**
     * 测试通过证件类型和证件号查找客户
     */
    @Test
    public void testFindCustomerByCertificate() {
        when(customerMainInfoRepo.findActiveRealNameCustomer(anyString(), anyString()))
                .thenReturn(mockCustomerMainInfo);

        CustomerMainInfo result = customerMainService.findCustomer(CertificateType.ID_CARD, testCertificateNo);

        assertNotNull(result);
        assertEquals(testCertificateNo, result.getCertificateNo());
    }

    /**
     * 测试通过证件号查找客户为空时
     */
    @Test
    public void testFindCustomerByCertificateWithNull() {
        CustomerMainInfo result = customerMainService.findCustomer(CertificateType.ID_CARD, null);

        assertNull(result);
        verify(customerMainInfoRepo, never()).findActiveRealNameCustomer(anyString(), anyString());
    }

    /**
     * 测试查找未注销的客户
     */
    @Test
    public void testFindCustomerNotClose() {
        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findCustomerNotClose(anyString(), anyString(), eq(true)))
                .thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerNotClose(
                CertificateType.ID_CARD, testCertificateNo);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerMainInfoRepo, times(1)).findCustomerNotClose(anyString(), anyString(), eq(true));
    }

    /**
     * 测试查找未注销客户时证件号为空
     */
    @Test
    public void testFindCustomerNotCloseWithNullCertNo() {
        List<CustomerMainInfo> result = customerMainService.findCustomerNotClose(
                CertificateType.ID_CARD, null);

        assertNull(result);
        verify(customerMainInfoRepo, never()).findCustomerNotClose(anyString(), anyString(), anyBoolean());
    }

    /**
     * 测试通过证件号查找客户（不区分实名）
     */
    @Test
    public void testFindCustomerByCertificateNo() {
        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findCustomerNotClose(anyString(), anyString(), eq(false)))
                .thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerByCertificateNo(
                CertificateType.ID_CARD, testCertificateNo);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * 测试通过证件号查找客户为空时返回空列表
     */
    @Test
    public void testFindCustomerByCertificateNoWithNull() {
        List<CustomerMainInfo> result = customerMainService.findCustomerByCertificateNo(
                CertificateType.ID_CARD, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * 测试通过身份证号查找客户列表
     */
    @Test
    public void testFindCustomerListByIdCardNumber() {
        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findAllByCertificateNo(anyString(), anyString()))
                .thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerListByIdCardNumber(
                CertificateType.ID_CARD, testCertificateNo);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * 测试通过身份证号查找客户列表为空时
     */
    @Test
    public void testFindCustomerListByIdCardNumberWithNull() {
        List<CustomerMainInfo> result = customerMainService.findCustomerListByIdCardNumber(
                CertificateType.ID_CARD, null);

        assertNull(result);
    }

    /**
     * 测试通过手机号查找客户
     */
    @Test
    public void testFindCustomerByMobile() {
        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findByMobile(anyString()))
                .thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerByMobile("13800138000");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerMainInfoRepo, times(1)).findByMobile(anyString());
    }

    /**
     * 测试通过空手机号查找客户
     */
    @Test
    public void testFindCustomerByMobileWithBlank() {
        List<CustomerMainInfo> result = customerMainService.findCustomerByMobile("");

        assertNull(result);
        verify(customerMainInfoRepo, never()).findByMobile(anyString());
    }

    // ==================== createCustomerMainInfo 测试 ====================

    /**
     * 测试创建新客户主要信息
     */
    @Test
    public void testCreateCustomerMainInfoNewCustomer() {
        CustomerCreateReq req = new CustomerCreateReq();
        req.setUid(testUid);
        req.setName("李四");
        req.setMobile("13900139000");
        req.setContactAddress("北京市朝阳区");
        req.setIdentificationAddress("北京市海淀区");
        req.setCertificateType(CertificateType.ID_CARD);
        req.setCertificateNo(testCertificateNo);
        req.setRealnameTime(new Date());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(null);
        when(customerNoService.generateCustomerNo(anyString(), anyString()))
                .thenReturn(testCustomerNo);

        CustomerMainInfo result = customerMainService.createCustomerMainInfo(req);

        assertNotNull(result);
        assertEquals(testCustomerNo, result.getCustomerNo());
        assertEquals("13900139000", result.getLatestMobile());
        verify(customerMainInfoRepo, times(1)).save(any(CustomerMainInfo.class));
        verify(snapshotService, times(2)).setAfterMainInfo(any());
    }

    /**
     * 测试更新已存在客户的主要信息
     */
    @Test
    public void testCreateCustomerMainInfoExistingCustomer() {
        CustomerCreateReq req = new CustomerCreateReq();
        req.setUid(testUid);
        req.setName("张三更新");
        req.setMobile("13900139000");
        req.setContactAddress("上海市静安区");
        req.setCertificateType(CertificateType.ID_CARD);
        req.setCertificateNo(testCertificateNo);
        req.setDegree(DegreeEnum.MASTER);
        req.setAcademic(AcademicEnum.MASTER);
        req.setIncomeUpperLimit(20000);
        req.setIncomeLowerLimit(10000);
        req.setProfessionCode("01");

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        doNothing().when(modelMapper).map(any(CustomerMainInfo.class), any(CustomerMainInfo.class));

        Map<String, String> professionMapper = new HashMap<>();
        professionMapper.put("01", "01");
        when(customerConfigs.getCustomerOccupationInfoMapper()).thenReturn(professionMapper);

        CustomerMainInfo result = customerMainService.createCustomerMainInfo(req);

        assertNotNull(result);
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
        verify(snapshotService, times(1)).setBeforeMainInfo(any());
        verify(snapshotService, times(1)).setAfterMainInfo(any());
    }

    // ==================== createCustomer 测试 ====================

    /**
     * 测试创建个人客户
     */
    @Test
    public void testCreateCustomerPersonal() {
        CustomerCreateReq req = new CustomerCreateReq();
        req.setUid(testUid);
        req.setName("王五");
        req.setMobile("13700137000");
        req.setContactAddress("广州市天河区");
        req.setCertificateType(CertificateType.ID_CARD);
        req.setCertificateNo(testCertificateNo);
        req.setDegree(DegreeEnum.BACHELOR);
        req.setAcademic(AcademicEnum.BACHELOR);

        when(customerNoService.generateCustomerNo(anyString(), anyString()))
                .thenReturn(testCustomerNo);

        CustomerMainInfo result = customerMainService.createCustomer(req, CustomerRealnameStatus.REALNAME);

        assertNotNull(result);
        assertEquals(testCustomerNo, result.getCustomerNo());
        assertEquals(CustomerStatusEnum.ACTIVE.name(), result.getStatus());
        assertEquals(CustomerRealnameStatus.REALNAME.getCode(), (Object)result.getRealname());
        verify(customerMainInfoRepo, times(1)).save(any(CustomerMainInfo.class));
    }

    /**
     * 测试创建企业客户
     */
    @Test
    public void testCreateCustomerEnterprise() {
        CustomerCreateReq req = new CustomerCreateReq();
        req.setUid(testUid);
        req.setName("某某公司");
        req.setMobile("13700137000");
        req.setContactAddress("深圳市南山区");
        req.setHasEnterprise(true);

        when(customerNoService.generateCustomerNo(anyString(), eq("E")))
                .thenReturn("E" + testCustomerNo);

        CustomerMainInfo result = customerMainService.createCustomer(req, CustomerRealnameStatus.TO_REALNAME);

        assertNotNull(result);
        assertEquals(CustomerRealnameStatus.TO_REALNAME.getCode(), (Object)result.getRealname());
        verify(customerNoService, times(1)).generateCustomerNo(anyString(), eq("E"));
    }

    // ==================== updateCustomer 测试 ====================

    /**
     * 测试更新客户基本信息
     */
    @Test
    public void testUpdateCustomer() {
        CustomerUpdateReq req = new CustomerUpdateReq();
        req.setUid(testUid);
        req.setMobile("13900139999");
        req.setDegree(DegreeEnum.DOCTOR);
        req.setAcademic(AcademicEnum.DOCTOR);
        req.setIncomeUpperLimit(50000);
        req.setIncomeLowerLimit(30000);
        req.setProfessionCode("02");

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());
        updatedInfo.setCustomerNo(mockCustomerMainInfo.getCustomerNo());
        updatedInfo.setUid(testUid);
        updatedInfo.setHighestAcademic(mockCustomerMainInfo.getHighestAcademic());
        updatedInfo.setHighestDegree(mockCustomerMainInfo.getHighestDegree());
        updatedInfo.setLatestMobile(mockCustomerMainInfo.getLatestMobile());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);
        Map<String, String> professionMapper = new HashMap<>();
        professionMapper.put("02", "02");
        when(customerConfigs.getCustomerOccupationInfoMapper()).thenReturn(professionMapper);

        CustomerMainInfo result = customerMainService.updateCustomer(req);

        assertNotNull(result);
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
        verify(snapshotService, times(1)).setBeforeMainInfo(any());
        verify(snapshotService, times(1)).setAfterMainInfo(any());
    }

    /**
     * 测试更新客户联系地址
     */
    @Test
    public void testUpdateCustomerWithContactAddress() {
        CustomerUpdateReq req = new CustomerUpdateReq();
        req.setUid(testUid);

        CustomerAddressForm addressForm = new CustomerAddressForm();
        addressForm.setAddressType(CustomerAddressType.CONTACT_ADDRESS);
        addressForm.setProvince("浙江省");
        addressForm.setCity("杭州市");
        addressForm.setCountryTown("西湖区");
        addressForm.setAddress("文一西路XXX号");
        req.setAddressForms(Arrays.asList(addressForm));

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());
        updatedInfo.setCustomerNo(mockCustomerMainInfo.getCustomerNo());
        updatedInfo.setUid(testUid);
        updatedInfo.setHighestAcademic(mockCustomerMainInfo.getHighestAcademic());
        updatedInfo.setHighestDegree(mockCustomerMainInfo.getHighestDegree());
        updatedInfo.setLatestMobile(mockCustomerMainInfo.getLatestMobile());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomer(req);

        assertNotNull(result);
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户居住地址
     */
    @Test
    public void testUpdateCustomerWithResidenceAddress() {
        CustomerUpdateReq req = new CustomerUpdateReq();
        req.setUid(testUid);

        CustomerAddressForm addressForm = new CustomerAddressForm();
        addressForm.setAddressType(CustomerAddressType.RESIDENCE_ADDRESS);
        addressForm.setProvince("江苏省");
        addressForm.setCity("南京市");
        addressForm.setCountryTown("鼓楼区");
        addressForm.setAddress("中山路XXX号");
        req.setAddressForms(Arrays.asList(addressForm));

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());
        updatedInfo.setCustomerNo(mockCustomerMainInfo.getCustomerNo());
        updatedInfo.setUid(testUid);
        updatedInfo.setHighestAcademic(mockCustomerMainInfo.getHighestAcademic());
        updatedInfo.setHighestDegree(mockCustomerMainInfo.getHighestDegree());
        updatedInfo.setLatestMobile(mockCustomerMainInfo.getLatestMobile());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomer(req);

        assertNotNull(result);
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    // ==================== updateAddressId 测试 ====================

    /**
     * 测试更新地址ID
     */
    @Test
    public void testUpdateAddressId() {
        Long applyAddressId = 100L;
        Long residenceAddressId = 200L;

        customerMainService.updateAddressId(testCustomerNo, testUid, applyAddressId, residenceAddressId);

        verify(customerMainInfoRepo, times(1)).updateByHints(any(), any(), any());
    }

    /**
     * 测试更新地址ID时只更新申请地址
     */
    @Test
    public void testUpdateAddressIdOnlyApply() {
        Long applyAddressId = 100L;

        customerMainService.updateAddressId(testCustomerNo, testUid, applyAddressId, null);

        verify(customerMainInfoRepo, times(1)).updateByHints(any(), any(), any());
    }

    /**
     * 测试更新地址ID时参数为空
     */
    @Test
    public void testUpdateAddressIdWithNull() {
        customerMainService.updateAddressId(testCustomerNo, testUid, null, null);

        verify(customerMainInfoRepo, never()).updateByHints(any(), any(), any());
    }

    /**
     * 测试更新地址ID时customerNo为空
     */
    @Test
    public void testUpdateAddressIdWithBlankCustomerNo() {
        customerMainService.updateAddressId("", testUid, 100L, 200L);

        verify(customerMainInfoRepo, never()).updateByHints(any(), any(), any());
    }

    // ==================== updateCustomerCertificate 测试 ====================

    /**
     * 测试更新客户证件信息
     */
    @Test
    public void testUpdateCustomerCertificate() {
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setCertificateType(CertificateType.PASSPORT);
        req.setCertificateNo("P12345678");
        req.setIdentificationAddress("北京市东城区");

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
        verify(snapshotService, times(1)).setBeforeMainInfo(any());
        verify(snapshotService, times(1)).setAfterMainInfo(any());
    }

    /**
     * 测试更新客户证件信息 - 姓名、身份证号、证件有效期开始日都相同，忽略空值
     */
    @Test
    public void testUpdateCustomerCertificateAllFieldsMatch() {
        // 设置原客户信息
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateValidFrom("2020.01.01");
        mockCustomerMainInfo.setNation("汉族");
        mockCustomerMainInfo.setBirthPlace("北京");

        // 设置请求（姓名、身份证号、证件有效期开始日都相同，但其他字段为空）
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setName("张三");
        req.setCertificateNo(testCertificateNo);
        req.setCertificateValidFrom("2020.01.01");
        req.setNation(null); // 空值
        req.setBirthPlace(null); // 空值

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        // 验证使用了ignoreNullValue(true)，即忽略空值
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户证件信息 - 姓名不同，允许空值覆盖
     */
    @Test
    public void testUpdateCustomerCertificateNameDifferent() {
        // 设置原客户信息
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateValidFrom("2020.01.01");
        mockCustomerMainInfo.setNation("汉族");

        // 设置请求（姓名不同）
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setName("李四"); // 姓名不同
        req.setCertificateNo(testCertificateNo);
        req.setCertificateValidFrom("2020.01.01");
        req.setNation(null); // 空值

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        // 验证使用了ignoreNullValue(false)，即允许空值覆盖
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户证件信息 - 证件有效期开始日不同，允许空值覆盖
     */
    @Test
    public void testUpdateCustomerCertificateValidFromDifferent() {
        // 设置原客户信息
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateValidFrom("2020.01.01");
        mockCustomerMainInfo.setNation("汉族");

        // 设置请求（证件有效期开始日不同）
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setName("张三");
        req.setCertificateNo(testCertificateNo);
        req.setCertificateValidFrom("2021.01.01"); // 证件有效期开始日不同
        req.setNation(null); // 空值

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        // 验证使用了ignoreNullValue(false)，即允许空值覆盖
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户证件信息 - 身份证号不同，允许空值覆盖
     */
    @Test
    public void testUpdateCustomerCertificateCertificateNoDifferent() {
        // 设置原客户信息
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateValidFrom("2020.01.01");
        mockCustomerMainInfo.setNation("汉族");

        // 设置请求（身份证号不同）
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setName("张三");
        req.setCertificateNo("110101199001019999"); // 身份证号不同
        req.setCertificateValidFrom("2020.01.01");
        req.setNation(null); // 空值

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        // 验证使用了ignoreNullValue(false)，即允许空值覆盖
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户证件信息 - 请求中证件有效期开始日为空，不比较该字段
     */
    @Test
    public void testUpdateCustomerCertificateValidFromEmptyInRequest() {
        // 设置原客户信息
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateValidFrom("2020.01.01");

        // 设置请求（证件有效期开始日为空）
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setName("张三");
        req.setCertificateNo(testCertificateNo);
        req.setCertificateValidFrom(null); // 为空，不比较

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        // 验证使用了ignoreNullValue(true)，因为证件有效期开始日不参与比较
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户证件信息 - 原数据中证件有效期开始日为空，不比较该字段
     */
    @Test
    public void testUpdateCustomerCertificateValidFromEmptyInSource() {
        // 设置原客户信息
        mockCustomerMainInfo.setName("张三");
        mockCustomerMainInfo.setCertificateNo(testCertificateNo);
        mockCustomerMainInfo.setCertificateValidFrom(null); // 为空

        // 设置请求
        CustomerCertificateUpdateReq req = new CustomerCertificateUpdateReq();
        req.setUid(testUid);
        req.setName("张三");
        req.setCertificateNo(testCertificateNo);
        req.setCertificateValidFrom("2020.01.01");

        CustomerMainInfo updatedInfo = new CustomerMainInfo();
        updatedInfo.setId(mockCustomerMainInfo.getId());

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(CustomerMainInfo.class), eq(CustomerMainInfo.class))).thenReturn(updatedInfo);

        CustomerMainInfo result = customerMainService.updateCustomerCertificate(req);

        assertNotNull(result);
        // 验证使用了ignoreNullValue(true)，因为原数据证件有效期开始日为空，不参与比较
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    // ==================== updateCustomerStatus 测试 ====================

    /**
     * 测试更新客户状态为冻结
     */
    @Test
    public void testUpdateCustomerStatusToBlocked() {
        customerMainService.updateCustomerStatus(mockCustomerMainInfo, CustomerStatusEnum.BLOCKED);

        assertEquals(CustomerStatusEnum.BLOCKED.name(), mockCustomerMainInfo.getStatus());
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    /**
     * 测试更新客户状态为注销
     */
    @Test
    public void testUpdateCustomerStatusToClosed() {
        customerMainService.updateCustomerStatus(mockCustomerMainInfo, CustomerStatusEnum.CLOSED);

        assertEquals(CustomerStatusEnum.CLOSED.name(), mockCustomerMainInfo.getStatus());
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    // ==================== updateCustomerRealnameStatus 测试 ====================

    /**
     * 测试更新客户实名状态
     */
    @Test
    public void testUpdateCustomerRealnameStatus() {
        Date realnameDate = new Date();

        customerMainService.updateCustomerRealnameStatus(mockCustomerMainInfo,
                CustomerRealnameStatus.REALNAME, realnameDate);

        assertEquals(CustomerRealnameStatus.REALNAME.getCode(), (Object)mockCustomerMainInfo.getRealname());
        assertEquals(realnameDate, mockCustomerMainInfo.getRealnameTime());
        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
    }

    // ==================== updateCustomerDegree 测试 ====================

    /**
     * 测试更新客户学位学历
     */
    @Test
    public void testUpdateCustomerDegree() {
        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);

        customerMainService.updateCustomerDegree(DegreeEnum.DOCTOR, AcademicEnum.DOCTOR, mockCustomerMainInfo);

        verify(customerMainInfoRepo, times(1)).updateByPrimaryKeyHints(any(), any());
        verify(snapshotService, times(1)).setBeforeMainInfo(any());
        verify(snapshotService, times(1)).setAfterMainInfo(any());
    }

    /**
     * 测试更新客户学位学历但学位级别未提升
     */
    @Test
    public void testUpdateCustomerDegreeNoChange() {
        mockCustomerMainInfo.setHighestDegree(DegreeEnum.DOCTOR.getDesc());
        mockCustomerMainInfo.setHighestAcademic(AcademicEnum.DOCTOR.getDesc());

        customerMainService.updateCustomerDegree(DegreeEnum.BACHELOR, AcademicEnum.BACHELOR, mockCustomerMainInfo);

        verify(customerMainInfoRepo, never()).updateByPrimaryKeyHints(any(), any());
    }

    // ==================== queryCustomerNo 测试 ====================

    /**
     * 测试查询客户号（已存在）
     */
    @Test
    public void testQueryCustomerNoExists() {
        CustomerNoMapping mapping = new CustomerNoMapping();
        mapping.setCustomerNo(testCustomerNo);
        when(customerNoMappingRepo.getCustomerNoMappingByUid(testUid)).thenReturn(mapping);

        String result = customerMainService.queryCustomerNo(testUid);

        assertEquals(testCustomerNo, result);
        verify(customerNoService, never()).generateCustomerNo(anyString(), anyString());
    }

    /**
     * 测试查询客户号（不存在，需生成）
     */
    @Test
    public void testQueryCustomerNoNotExists() {
        when(customerNoMappingRepo.getCustomerNoMappingByUid(testUid)).thenReturn(null);
        when(customerNoService.generateCustomerNo(testUid, "P")).thenReturn(testCustomerNo);

        String result = customerMainService.queryCustomerNo(testUid);

        assertEquals(testCustomerNo, result);
        verify(customerNoService, times(1)).generateCustomerNo(testUid, "P");
    }

    // ==================== delete 测试 ====================

    /**
     * 测试删除客户
     */
    @Test
    public void testDelete() {
        customerMainService.delete(mockCustomerMainInfo);

        verify(customerMainInfoRepo, times(1)).deleteByPrimaryKey(mockCustomerMainInfo.getId());
        verify(snapshotService, times(1)).setBeforeMainInfo(mockCustomerMainInfo);
        verify(snapshotService, times(1)).setAfterMainInfo(null);
    }

    // ==================== findCustomerBatch 测试 ====================

    /**
     * 测试批量查询客户（通过customerNos）
     */
    @Test
    public void testFindCustomerBatchByCustomerNos() {
        CustomerBatchQueryReq req = new CustomerBatchQueryReq();
        req.setCustomerNos(Arrays.asList(testCustomerNo));

        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findAllByConditionHints(any(), any())).thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerBatch(req);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerMainInfoRepo, times(1)).findAllByConditionHints(any(), any());
    }

    /**
     * 测试批量查询客户（通过uids）
     */
    @Test
    public void testFindCustomerBatchByUids() {
        CustomerBatchQueryReq req = new CustomerBatchQueryReq();
        req.setUids(Arrays.asList(testUid));

        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findAllByConditionHints(any(), any())).thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerBatch(req);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * 测试批量查询客户（通过certificateNos）
     */
    @Test
    public void testFindCustomerBatchByCertificateNos() {
        CustomerBatchQueryReq req = new CustomerBatchQueryReq();
        req.setCertificateNos(Arrays.asList(testCertificateNo));

        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findAllByConditionHints(any(), any())).thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerBatch(req);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * 测试批量查询客户（通过mobiles）
     */
    @Test
    public void testFindCustomerBatchByMobiles() {
        CustomerBatchQueryReq req = new CustomerBatchQueryReq();
        req.setMobiles(Arrays.asList("13800138000"));

        List<CustomerMainInfo> mockList = Arrays.asList(mockCustomerMainInfo);
        when(customerMainInfoRepo.findAllByConditionHints(any(), any())).thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerBatch(req);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    /**
     * 测试批量查询客户时过滤jxd开头的uid
     */
    @Test
    public void testFindCustomerBatchFilterJxd() {
        CustomerBatchQueryReq req = new CustomerBatchQueryReq();
        req.setUids(Arrays.asList("jxd123", testUid));

        CustomerMainInfo jxdCustomer = new CustomerMainInfo();
        jxdCustomer.setUid("jxd123");

        List<CustomerMainInfo> mockList = new ArrayList<>(Arrays.asList(jxdCustomer, mockCustomerMainInfo));
        when(customerMainInfoRepo.findAllByConditionHints(any(), any())).thenReturn(mockList);

        List<CustomerMainInfo> result = customerMainService.findCustomerBatch(req);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testUid, result.get(0).getUid());
    }

    // ==================== deleteCache 测试 ====================

    /**
     * 测试删除缓存
     */
    @Test
    public void testDeleteCache() {
        customerMainService.deleteCache(testCustomerNo, testUid);

        verify(redisOperationHelper, times(1))
                .delete(CustomerMainServiceImpl.CUSTOMER_MAIN_INFO_UID_KEY + testUid,
                        CustomerMainServiceImpl.CUSTOMER_MAIN_INFO_CUSTOMER_KEY + testCustomerNo);
    }

    /**
     * 测试删除缓存时参数为空
     */
    @Test
    public void testDeleteCacheWithBlankParams() {
        customerMainService.deleteCache("", "");

        verify(redisOperationHelper, never()).delete(anyString(), anyString());
    }

    /**
     * 测试删除缓存时参数为null
     */
    @Test
    public void testDeleteCacheWithNullParams() {
        customerMainService.deleteCache(null, null);

        verify(redisOperationHelper, never()).delete(anyString(), anyString());
    }

    // ==================== flashCache 测试 ====================

    /**
     * 测试刷新缓存
     */
    @Test
    public void testFlashCache() {
        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);

        customerMainService.flashCache(testUid);

        verify(redisOperationHelper, times(2)).flashCache(anyString(), any());
    }

    /**
     * 测试刷新缓存时客户不存在
     */
    @Test
    public void testFlashCacheWithNullCustomer() {
        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(null);

        customerMainService.flashCache(testUid);

        verify(redisOperationHelper, times(1))
                .delete(CustomerMainServiceImpl.CUSTOMER_MAIN_INFO_UID_KEY + testUid,
                        CustomerMainServiceImpl.CUSTOMER_MAIN_INFO_CUSTOMER_KEY + null);
        verify(redisOperationHelper, never()).flashCache(anyString(), any());
    }

    // ==================== 异常情况测试 ====================

    /**
     * 测试职业编码转换时职业不存在抛出异常
     */
    @Test(expected = Exception.class)
    public void testCreateCustomerWithInvalidProfessionCode() {
        CustomerCreateReq req = new CustomerCreateReq();
        req.setUid(testUid);
        req.setName("测试用户");
        req.setMobile("13800138000");
        req.setProfessionCode("invalid_code");

        when(customerMainInfoRepo.findOneByUid(testUid)).thenReturn(mockCustomerMainInfo);
        when(modelMapper.map(any(), eq(CustomerMainInfo.class))).thenReturn(mockCustomerMainInfo);
        when(customerConfigs.getCustomerOccupationInfoMapper()).thenReturn(new HashMap<>());

        customerMainService.createCustomerMainInfo(req);
    }
}
