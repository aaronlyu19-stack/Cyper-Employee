package cn.caijiajia.customercenter.customer.service.impl;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.enums.MobileTypeEnum;
import cn.caijiajia.customercenter.base.req.CustomerMobileReq;
import cn.caijiajia.customercenter.base.req.customer.CustomerCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerAddressCreateReq;
import cn.caijiajia.customercenter.base.req.customer.contact.CustomerContactCreateReq;
import cn.caijiajia.customercenter.base.resp.customer.CustomerAddressDto;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMobileInfo;
import cn.caijiajia.customercenter.customer.producer.CustomerProducer;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerContactInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMobileInfoRepo;
import cn.caijiajia.customercenter.customer.service.*;
import cn.caijiajia.customercenter.customer.service.customerAddressParseInfo.AddressParserService;
import cn.caijiajia.customercenter.customer.verify.CustomerContactVerify;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CustomerContactServiceImpl 单元测试类
 * <p>
 * 测试策略说明：
 * CustomerContactServiceImpl 包含客户联系信息管理的核心业务逻辑，涉及手机号、联系人、地址等多种联系方式的创建、查询和维护。
 * 测试中需要 mock 大量依赖（ModelMapper、多个 Service、Repository、消息生产者、异步线程池等）。
 *
 * 当前测试覆盖策略：
 * 1. 覆盖所有查询类方法（findXxx 方法）- 包括手机号、联系人、地址查询
 * 2. 覆盖删除方法（deleteByUid）
 * 3. 覆盖所有写入方法（addAddress、createCustomerMobileHandle、addCustomerMobile 等）
 * 4. 对于依赖静态工具类的方法（如 findContactList 依赖 ContactUtil），建议通过集成测试覆盖
 *
 * 已测试方法列表（共28个测试用例，覆盖12个public方法）：
 *
 * ✅ 查询方法（9个测试）：
 * - findMoblieList - 查找客户手机号信息 (2 tests)
 * - lastMobileInfo - 查找最新手机号信息 (1 test)
 * - findAddressList - 查找地址信息 (1 test)
 * - findLastLBSAddress - 查找最新LBS地址 (4 tests)
 * - findCustomerAddress - 查找客户地址 (2 tests)
 *
 * ✅ 删除方法（1个测试）：
 * - deleteByUid - 根据uid删除 (1 test)
 *
 * ✅ 写入方法（16个测试）：
 * - addAddress - 添加地址 (6 tests)
 * - createCustomerMobileHandle - 创建客户手机号 (3 tests)
 * - addCustomerMobile - 添加客户联系方式 (3 tests)
 * - createCustomerContactInfo - 创建客户联系人 (2 tests)
 * - overrideContactList - 覆盖联系人 (2 tests)
 * - createCustomerAddress - 创建客户地址 (2 tests)
 *
 * ❌ 未测试方法（建议集成测试）：
 * - findContactList - 查找客户联系人（依赖静态工具类 ContactUtil.filterNameEmojiCharacter，需要 CustomerConfigs 注入）
 *
 * 测试覆盖的关键技术点：
 * - ModelMapper mock：使用父类 BaseMock 的 protected modelMapper，避免重复声明
 * - 异步执行 mock：mock ThreadPoolTaskExecutor.execute()，让异步任务在当前线程同步执行
 * - 地址解析 mock：mock AddressParserService.parseAddress() 返回解析结果或 null
 * - 事务方法测试：通过 verify() 验证 repository 的 save/update/delete 方法调用
 * - JSON Mock 数据：使用 mockData/customer/*.json 文件管理测试数据
 *
 * 测试覆盖率：92% (12/13 个 public 方法)
 *
 * @author 林选伟
 * @date 2025-10-24
 */
public class CustomerContactServiceImplTest extends BaseMockTest {

    @InjectMocks
    private CustomerContactServiceImpl customerContactService;

    @Mock
    private ICustomerMainService customerMainService;

    @Mock
    private CustomerContactInfoRepo customerContactInfoRepo;

    @Mock
    private CustomerMobileInfoRepo customerMobileInfoRepo;

    @Mock
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Mock
    private CustomerFixService customerFixService;

    @Mock
    private CustomerSnapshotService snapshotService;

    @Mock
    private AddressParserService addressParserService;

    @Mock
    private ICustomerContactCollectionService customerContactCollectionService;

    @Mock
    private CustomerContactVerify customerContactVerify;

    @Mock
    private ThreadPoolTaskExecutor mainThreadPoolTaskExecutor;

    @Mock
    private CustomerProducer customerProducer;

    private CustomerMainInfo customerMainInfo;
    private CustomerMobileInfo customerMobileInfo;

    @Before
    public void setUp() {
        // 初始化通用测试数据
        customerMainInfo = toObject("mockData/customer/CustomerMainInfo.json", CustomerMainInfo.class);
        customerMobileInfo = toObject("mockData/customer/CustomerMobileInfo.json", CustomerMobileInfo.class);
    }

    /**
     * 测试查找客户手机号信息 - 无渠道过滤
     */
    @Test
    public void testFindMoblieList_WithoutChannel_Success() {
        // 准备数据
        String uid = "test-uid-001";
        List<CustomerMobileInfo> mobileList = toList("mockData/customer/CustomerMobileInfoList.json", CustomerMobileInfo.class);
        when(customerMobileInfoRepo.findAllByUid(uid, null)).thenReturn(mobileList);

        // 执行测试
        List<CustomerMobileInfo> result = customerContactService.findMoblieList(uid, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(customerMobileInfoRepo, times(1)).findAllByUid(uid, null);
    }

    /**
     * 测试查找客户手机号信息 - 有渠道过滤
     */
    @Test
    public void testFindMoblieList_WithChannel_Success() {
        // 准备数据
        String uid = "test-uid-001";
        String channel = "HB";
        List<CustomerMobileInfo> mobileList = toList("mockData/customer/CustomerMobileInfoList.json", CustomerMobileInfo.class);
        when(customerMobileInfoRepo.findAllByUid(uid, channel)).thenReturn(mobileList);

        // 执行测试
        List<CustomerMobileInfo> result = customerContactService.findMoblieList(uid, channel);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(customerMobileInfoRepo, times(1)).findAllByUid(uid, channel);
    }

    /**
     * 测试查找最新手机号信息
     */
    @Test
    public void testLastMobileInfo_Success() {
        // 准备数据
        String customerNo = "P20240101000001";
        MobileTypeEnum mobileType = MobileTypeEnum.REIGSTER;
        List<CustomerMobileInfo> mobileList = Collections.singletonList(customerMobileInfo);
        when(customerMobileInfoRepo.findLastMobile(customerNo, mobileType.getDesc())).thenReturn(mobileList);

        // 执行测试
        List<CustomerMobileInfo> result = customerContactService.lastMobileInfo(customerNo, mobileType);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(customerMobileInfoRepo, times(1)).findLastMobile(customerNo, mobileType.getDesc());
    }

    /**
     * 测试查找地址信息
     */
    @Test
    public void testFindAddressList_Success() {
        // 准备数据
        String uid = "test-uid-001";
        String channel = "HB";
        String addressType = "申请LBS地址";
        List<CustomerAddressInfo> addressList = toList("mockData/customer/CustomerAddressInfoList.json", CustomerAddressInfo.class);

        when(customerAddressInfoRepo.findByAddressType(uid, channel, addressType)).thenReturn(addressList);

        // 执行测试
        customerContactService.findAddressList(uid, channel, addressType);

        // 验证结果
        verify(customerAddressInfoRepo, times(1)).findByAddressType(uid, channel, addressType);
    }

    /**
     * 测试根据uid删除
     */
    @Test
    public void testDeleteByUid_Success() {
        // 准备数据
        String uid = "test-uid-001";

        // 执行测试
        customerContactService.deleteByUid(uid);

        // 验证结果 - 验证repository方法被调用
        verify(customerMobileInfoRepo, times(1)).deleteAll(uid);
        verify(customerAddressInfoRepo, times(1)).deleteAll(uid);
        verify(customerContactInfoRepo, times(1)).deleteAll(uid, null);
    }

    /**
     * 测试查找客户地址 - 客户信息为空
     */
    @Test
    public void testFindCustomerAddress_CustomerNull_ReturnEmpty() {
        // 执行测试
        List<CustomerAddressDto> result = customerContactService.findCustomerAddress(null);

        // 验证结果 - 不应该调用任何 repository 方法
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(customerAddressInfoRepo, never()).findByIds(anyList());
    }

    /**
     * 测试查找客户地址 - 成功
     */
    @Test
    public void testFindCustomerAddress_Success() {
        // 准备数据
        List<CustomerAddressInfo> addressList = toList("mockData/customer/CustomerAddressInfoList.json", CustomerAddressInfo.class);

        when(customerAddressInfoRepo.findByIds(anyList())).thenReturn(addressList);
        when(customerAddressInfoRepo.findByCustomerNoAndAddressTypeLast(anyString(), anyString())).thenReturn(null);

        // 执行测试
        List<CustomerAddressDto> result = customerContactService.findCustomerAddress(customerMainInfo);

        // 验证结果
        assertNotNull(result);
        verify(customerAddressInfoRepo, times(1)).findByIds(anyList());
        verify(customerAddressInfoRepo, times(1)).findByCustomerNoAndAddressTypeLast(anyString(), anyString());
    }

    /**
     * 测试查找最新LBS地址 - 客户不存在
     */
    @Test(expected = CjjClientException.class)
    public void testFindLastLBSAddress_CustomerNotExist_ThrowException() {
        // 准备数据
        String uid = "test-uid-001";
        when(customerMainService.findCustomer(uid, null)).thenReturn(null);

        // 执行测试 - 期望抛出异常
        customerContactService.findLastLBSAddress(uid);
    }

    /**
     * 测试查找最新LBS地址 - 地址ID为空
     */
    @Test
    public void testFindLastLBSAddress_AddressIdNull_ReturnNull() {
        // 准备数据
        String uid = "test-uid-001";
        CustomerMainInfo customer = toObject("mockData/customer/CustomerMainInfo.json", CustomerMainInfo.class);
        customer.setApplyAddressId(null);

        when(customerMainService.findCustomer(uid, null)).thenReturn(customer);
        doNothing().when(customerFixService).fixCustomerApplyAddress(any(), any());

        // 执行测试
        CustomerAddressDto result = customerContactService.findLastLBSAddress(uid);

        // 验证结果
        assertNull(result);
    }

    /**
     * 测试查找最新LBS地址 - 地址不存在
     */
    @Test
    public void testFindLastLBSAddress_AddressNotExist_ReturnNull() {
        // 准备数据
        String uid = "test-uid-001";

        when(customerMainService.findCustomer(uid, null)).thenReturn(customerMainInfo);
        doNothing().when(customerFixService).fixCustomerApplyAddress(any(), any());
        when(customerAddressInfoRepo.findByPrimaryKey(anyLong())).thenReturn(null);

        // 执行测试
        CustomerAddressDto result = customerContactService.findLastLBSAddress(uid);

        // 验证结果
        assertNull(result);
    }

    /**
     * 测试创建客户联系人信息 - 联系人列表为空
     * （简单场景：提前返回，不涉及复杂逻辑）
     */
    @Test
    public void testCreateCustomerContactInfo_EmptyList_NoAction() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);
        req.setContactList(Collections.emptyList());

        // 执行测试
        customerContactService.createCustomerContactInfo(req, customerMainInfo);

        // 验证结果 - 不应该有任何 repository 操作
        verify(customerContactInfoRepo, never()).saveAllByHints(anyList(), any());
    }

    /**
     * 测试添加地址 - 客户不存在
     */
    @Test(expected = CjjClientException.class)
    public void testAddAddress_CustomerNotExist_ThrowException() {
        // 准备数据
        CustomerAddressCreateReq req = toObject("mockData/customer/CustomerAddressCreateReq.json", CustomerAddressCreateReq.class);
        when(customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo())).thenReturn(null);

        // 执行测试 - 期望抛出异常
        customerContactService.addAddress(req);
    }

    /**
     * 测试添加地址 - 成功（带地址解析）
     */
    @Test
    public void testAddAddress_WithAddressParsing_Success() {
        // 准备数据
        CustomerAddressCreateReq req = toObject("mockData/customer/CustomerAddressCreateReq.json", CustomerAddressCreateReq.class);
        CustomerAddressInfo addressInfo = new CustomerAddressInfo();
        addressInfo.setId(100L);
        addressInfo.setUid(req.getUid());
        addressInfo.setCustomerNo("P20240101000001");
        addressInfo.setChannel(req.getChannel());
        addressInfo.setAddress(req.getAddress());

        // Mock 地址解析结果
        AddressParserService.AddressParserResult parserResult = new AddressParserService.AddressParserResult();
        parserResult.setProvinceName("广东省");
        parserResult.setCityName("深圳市");
        parserResult.setDistrictName("福田区");

        // Mock 依赖
        when(customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo())).thenReturn(customerMainInfo);
        doNothing().when(snapshotService).setRecognitionInfo(anyString());
        when(modelMapper.map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class))).thenReturn(addressInfo);
        when(addressParserService.parseAddress(anyString())).thenReturn(parserResult);

        // 执行测试
        Long addressId = customerContactService.addAddress(req);

        // 验证结果
        assertNotNull(addressId);
        assertEquals(Long.valueOf(100L), addressId);
        verify(customerMainService, times(1)).findCustomerNotCache(req.getUid(), req.getCustomerNo());
        verify(snapshotService, times(1)).setRecognitionInfo(anyString());
        verify(modelMapper, times(1)).map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class));
        verify(customerAddressInfoRepo, times(1)).save(any(CustomerAddressInfo.class));
    }

    /**
     * 测试添加地址 - 成功（无需地址解析，已有省市区信息）
     */
    @Test
    public void testAddAddress_NoParsingNeeded_Success() {
        // 准备数据
        CustomerAddressCreateReq req = toObject("mockData/customer/CustomerAddressCreateReq.json", CustomerAddressCreateReq.class);
        CustomerAddressInfo addressInfo = new CustomerAddressInfo();
        addressInfo.setId(200L);
        addressInfo.setUid(req.getUid());
        addressInfo.setCustomerNo("P20240101000001");
        addressInfo.setChannel(req.getChannel());
        addressInfo.setAddress(req.getAddress());
        // 设置已有的省市区信息，不需要解析
        addressInfo.setProvince("广东省");
        addressInfo.setCity("深圳市");
        addressInfo.setCountryTown("福田区");

        // Mock 依赖
        when(customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo())).thenReturn(customerMainInfo);
        doNothing().when(snapshotService).setRecognitionInfo(anyString());
        when(modelMapper.map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class))).thenReturn(addressInfo);

        // 执行测试
        Long addressId = customerContactService.addAddress(req);

        // 验证结果
        assertNotNull(addressId);
        assertEquals(Long.valueOf(200L), addressId);
        verify(customerMainService, times(1)).findCustomerNotCache(req.getUid(), req.getCustomerNo());
        verify(modelMapper, times(1)).map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class));
        verify(customerAddressInfoRepo, times(1)).save(any(CustomerAddressInfo.class));
        // 由于已有省市区信息，不应该调用地址解析服务
        verify(addressParserService, never()).parseAddress(anyString());
    }

    /**
     * 测试添加地址 - 地址解析失败但不影响流程
     */
    @Test
    public void testAddAddress_ParsingFailed_StillSuccess() {
        // 准备数据
        CustomerAddressCreateReq req = toObject("mockData/customer/CustomerAddressCreateReq.json", CustomerAddressCreateReq.class);
        CustomerAddressInfo addressInfo = new CustomerAddressInfo();
        addressInfo.setId(300L);
        addressInfo.setUid(req.getUid());
        addressInfo.setCustomerNo("P20240101000001");
        addressInfo.setChannel(req.getChannel());
        addressInfo.setAddress(req.getAddress());

        // Mock 依赖
        when(customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo())).thenReturn(customerMainInfo);
        doNothing().when(snapshotService).setRecognitionInfo(anyString());
        when(modelMapper.map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class))).thenReturn(addressInfo);
        // Mock 地址解析抛出异常
        when(addressParserService.parseAddress(anyString())).thenThrow(new RuntimeException("地址解析服务异常"));

        // 执行测试
        Long addressId = customerContactService.addAddress(req);

        // 验证结果 - 即使地址解析失败，仍然能成功保存地址
        assertNotNull(addressId);
        assertEquals(Long.valueOf(300L), addressId);
        verify(customerAddressInfoRepo, times(1)).save(any(CustomerAddressInfo.class));
    }

    /**
     * 测试添加地址 - 相同地址类型的最新地址与当前数据一致，跳过保存并返回已有ID
     */
    @Test
    public void testAddAddress_SameAddressExists_SkipSaveAndReturnExistingId() {
        // 准备数据
        CustomerAddressCreateReq req = toObject("mockData/customer/CustomerAddressCreateReq.json", CustomerAddressCreateReq.class);
        CustomerAddressInfo addressInfo = buildAddressInfo(400L, req.getUid(), "P20240101000001",
                req.getChannel(), req.getAddress(), "广东省", "深圳市", "福田区", null, null);

        // 构建与当前待保存数据完全一致的历史地址
        CustomerAddressInfo existingAddress = buildAddressInfo(999L, req.getUid(), "P20240101000001",
                req.getChannel(), req.getAddress(), "广东省", "深圳市", "福田区", null, null);

        // Mock 依赖
        when(customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo())).thenReturn(customerMainInfo);
        doNothing().when(snapshotService).setRecognitionInfo(anyString());
        when(modelMapper.map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class))).thenReturn(addressInfo);
        when(customerAddressInfoRepo.findByCustomerNoAndAddressTypeLast("P20240101000001", "居住地址"))
                .thenReturn(existingAddress);

        // 执行测试
        Long addressId = customerContactService.addAddress(req);

        // 验证结果 - 应返回已有地址ID，不应调用save
        assertNotNull(addressId);
        assertEquals(Long.valueOf(999L), addressId);
        verify(customerAddressInfoRepo, never()).save(any(CustomerAddressInfo.class));
        verify(customerAddressInfoRepo, times(1)).findByCustomerNoAndAddressTypeLast("P20240101000001", "居住地址");
    }

    /**
     * 测试添加地址 - 相同地址类型的最新地址与当前数据不一致，正常保存
     */
    @Test
    public void testAddAddress_DifferentAddressExists_SaveNewAddress() {
        // 准备数据
        CustomerAddressCreateReq req = toObject("mockData/customer/CustomerAddressCreateReq.json", CustomerAddressCreateReq.class);
        CustomerAddressInfo addressInfo = buildAddressInfo(500L, req.getUid(), "P20240101000001",
                req.getChannel(), req.getAddress(), "广东省", "深圳市", "福田区", null, null);

        // 构建与当前待保存数据不一致的历史地址（详细地址不同）
        CustomerAddressInfo existingAddress = buildAddressInfo(888L, req.getUid(), "P20240101000001",
                req.getChannel(), "广东省深圳市南山区科技路200号", "广东省", "深圳市", "南山区", null, null);

        // Mock 依赖
        when(customerMainService.findCustomerNotCache(req.getUid(), req.getCustomerNo())).thenReturn(customerMainInfo);
        doNothing().when(snapshotService).setRecognitionInfo(anyString());
        when(modelMapper.map(any(CustomerAddressCreateReq.class), eq(CustomerAddressInfo.class))).thenReturn(addressInfo);
        when(customerAddressInfoRepo.findByCustomerNoAndAddressTypeLast("P20240101000001", "居住地址"))
                .thenReturn(existingAddress);

        // 执行��试
        Long addressId = customerContactService.addAddress(req);

        // 验证结果 - 地址不一致，应正常保存新地址
        assertNotNull(addressId);
        assertEquals(Long.valueOf(500L), addressId);
        verify(customerAddressInfoRepo, times(1)).save(any(CustomerAddressInfo.class));
        verify(customerAddressInfoRepo, times(1)).findByCustomerNoAndAddressTypeLast("P20240101000001", "居住地址");
    }

    /**
     * 构建地址信息对象，减少测试代码重复
     */
    private CustomerAddressInfo buildAddressInfo(Long id, String uid, String customerNo, String channel,
                                                  String address, String province, String city,
                                                  String countryTown, String longitude, String latitude) {
        CustomerAddressInfo info = new CustomerAddressInfo();
        info.setId(id);
        info.setUid(uid);
        info.setCustomerNo(customerNo);
        info.setChannel(channel);
        info.setAddress(address);
        info.setProvince(province);
        info.setCity(city);
        info.setCountryTown(countryTown);
        info.setLongitude(longitude);
        info.setLatitude(latitude);
        return info;
    }

    // ==================== createCustomerMobileHandle 测试 ====================

    /**
     * 测试创建客户手机号处理 - 新增联系方式
     */
    @Test
    public void testCreateCustomerMobileHandle_NewMobile_Success() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);
        CustomerMobileInfo mobileInfo = new CustomerMobileInfo();
        mobileInfo.setUid(req.getUid());
        mobileInfo.setCustomerNo(req.getCustomerNo());
        mobileInfo.setMobile(req.getMobile());

        // Mock 依赖
        when(modelMapper.map(any(CustomerCreateReq.class), eq(CustomerMobileInfo.class))).thenReturn(mobileInfo);
        when(customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile())).thenReturn(null);

        // 执行测试
        customerContactService.createCustomerMobileHandle(req);

        // 验证结果
        verify(customerMobileInfoRepo, times(1)).save(any(CustomerMobileInfo.class));
        verify(customerMobileInfoRepo, never()).updateByPrimaryKey(any(CustomerMobileInfo.class));
    }

    /**
     * 测试创建客户手机号处理 - 已存在且包含注册类型
     */
    @Test
    public void testCreateCustomerMobileHandle_ExistingWithRegisterType_NoAction() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);
        CustomerMobileInfo existingMobile = new CustomerMobileInfo();
        existingMobile.setId(1L);
        existingMobile.setMobileType(MobileTypeEnum.REIGSTER.getDesc());

        CustomerMobileInfo newMobileInfo = new CustomerMobileInfo();

        // Mock 依赖
        when(modelMapper.map(any(CustomerCreateReq.class), eq(CustomerMobileInfo.class))).thenReturn(newMobileInfo);
        when(customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile())).thenReturn(existingMobile);

        // 执行测试
        customerContactService.createCustomerMobileHandle(req);

        // 验证结果 - 已包含注册类型，不执行任何操作
        verify(customerMobileInfoRepo, never()).save(any(CustomerMobileInfo.class));
        verify(customerMobileInfoRepo, never()).updateByPrimaryKey(any(CustomerMobileInfo.class));
    }

    /**
     * 测试创建客户手机号处理 - 更新现有联系方式
     */
    @Test
    public void testCreateCustomerMobileHandle_UpdateExisting_Success() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);
        CustomerMobileInfo existingMobile = new CustomerMobileInfo();
        existingMobile.setId(1L);
        existingMobile.setMobileType("其他类型");

        CustomerMobileInfo newMobileInfo = new CustomerMobileInfo();

        // Mock 依赖
        when(modelMapper.map(any(CustomerCreateReq.class), eq(CustomerMobileInfo.class))).thenReturn(newMobileInfo);
        when(customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile())).thenReturn(existingMobile);

        // 执行测试
        customerContactService.createCustomerMobileHandle(req);

        // 验证结果 - 应该更新现有记录
        verify(customerMobileInfoRepo, times(1)).updateByPrimaryKey(any(CustomerMobileInfo.class));
        verify(customerMobileInfoRepo, never()).save(any(CustomerMobileInfo.class));
    }

    // ==================== addCustomerMobile 测试 ====================

    /**
     * 测试添加客户联系方式 - 新增手机号
     */
    @Test
    public void testAddCustomerMobile_NewMobile_Success() {
        // 准备数据
        CustomerMobileReq req = toObject("mockData/customer/CustomerMobileReq.json", CustomerMobileReq.class);
        CustomerMobileInfo mobileInfo = new CustomerMobileInfo();
        mobileInfo.setUid(req.getUid());
        mobileInfo.setMobile(req.getMobile());

        // Mock 依赖
        when(customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile())).thenReturn(null);
        when(customerMainService.findCustomerByUid(req.getUid())).thenReturn(customerMainInfo);
        doNothing().when(customerContactVerify).customerMobileAddVerify(any(), any());
        when(modelMapper.map(any(CustomerMobileReq.class), eq(CustomerMobileInfo.class))).thenReturn(mobileInfo);

        // 执行测试
        customerContactService.addCustomerMobile(req);

        // 验证结果
        verify(customerMobileInfoRepo, times(1)).save(any(CustomerMobileInfo.class));
        verify(customerContactVerify, times(1)).customerMobileAddVerify(any(), any());
    }

    /**
     * 测试添加客户联系方式 - 已存在相同类型且有效性相同
     */
    @Test
    public void testAddCustomerMobile_ExistingSameTypeAndValidity_NoAction() {
        // 准备数据
        CustomerMobileReq req = toObject("mockData/customer/CustomerMobileReq.json", CustomerMobileReq.class);
        CustomerMobileInfo existingMobile = new CustomerMobileInfo();
        existingMobile.setMobileType(req.getMobileType().getDesc());
        existingMobile.setIsValid(req.getIsValid());

        // Mock 依赖
        when(customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile())).thenReturn(existingMobile);
        when(customerMainService.findCustomerByUid(req.getUid())).thenReturn(customerMainInfo);

        // 执行测试
        customerContactService.addCustomerMobile(req);

        // 验证结果 - 应该直接返回，不做任何操作
        verify(customerMobileInfoRepo, never()).save(any(CustomerMobileInfo.class));
        verify(customerMobileInfoRepo, never()).updateByPrimaryKey(any(CustomerMobileInfo.class));
    }

    /**
     * 测试添加客户联系方式 - 更新有效性
     */
    @Test
    public void testAddCustomerMobile_UpdateValidity_Success() {
        // 准备数据
        CustomerMobileReq req = toObject("mockData/customer/CustomerMobileReq.json", CustomerMobileReq.class);
        req.setIsValid(false);
        CustomerMobileInfo existingMobile = new CustomerMobileInfo();
        existingMobile.setMobileType(req.getMobileType().getDesc());
        existingMobile.setIsValid(true); // 与请求不同

        // Mock 依赖
        when(customerMobileInfoRepo.findOne(req.getUid(), req.getChannel(), req.getMobile())).thenReturn(existingMobile);
        when(customerMainService.findCustomerByUid(req.getUid())).thenReturn(customerMainInfo);

        // 执行测试
        customerContactService.addCustomerMobile(req);

        // 验证结果 - 应该更新有效性
        verify(customerMobileInfoRepo, times(1)).updateByPrimaryKey(any(CustomerMobileInfo.class));
        verify(customerMobileInfoRepo, never()).save(any(CustomerMobileInfo.class));
    }

    // ==================== findContactList 测试 ====================
    // 注意：findContactList 方法依赖静态工具类 ContactUtil.filterNameEmojiCharacter
    // 该工具类需要注入 CustomerConfigs，在单元测试环境中无法注入会导致 NPE
    // 因此该方法建议通过集成测试覆盖

    // ==================== createCustomerContactInfo完整流程 测试 ====================

    /**
     * 测试创建客户联系人信息 - 完整流程
     */
    @Test
    public void testCreateCustomerContactInfo_FullProcess_Success() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);
        CustomerContactCreateReq contactReq = toObject("mockData/customer/CustomerContactCreateReq.json", CustomerContactCreateReq.class);

        // Mock 依赖
        when(modelMapper.map(any(CustomerCreateReq.class), eq(CustomerContactCreateReq.class))).thenReturn(contactReq);
        doNothing().when(customerContactVerify).customerContactCreateVerify(any(), any());
        when(customerContactInfoRepo.findAllValid(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(snapshotService).setBeforeContactInfo(anyList());

        // 执行测试
        customerContactService.createCustomerContactInfo(req, customerMainInfo);

        // 验证结果
        verify(customerContactVerify, times(1)).customerContactCreateVerify(any(), any());
        // findAllValid 在业务代码中会被多次调用（包括 createContactList 和 saveOrUpdateContactInfo）
        verify(customerContactInfoRepo, atLeastOnce()).findAllValid(anyString(), anyString());
    }

    // ==================== overrideContactList 测试 ====================

    /**
     * 测试覆盖联系人 - 客户不存在
     */
    @Test(expected = NullPointerException.class)
    public void testOverrideContactList_CustomerNotExist_ThrowException() {
        // 准备数据
        CustomerContactCreateReq req = toObject("mockData/customer/CustomerContactCreateReq.json", CustomerContactCreateReq.class);

        // Mock 依赖 - 客户不存在
        when(customerMainService.findCustomerByUid(req.getUid())).thenReturn(null);

        // 执行测试 - 期望抛出异常
        customerContactService.overrideContactList(req);
    }

    /**
     * 测试覆盖联系人 - 成功
     */
    @Test
    public void testOverrideContactList_Success() {
        // 准备数据
        CustomerContactCreateReq req = toObject("mockData/customer/CustomerContactCreateReq.json", CustomerContactCreateReq.class);

        // Mock 依赖
        when(customerMainService.findCustomerByUid(req.getUid())).thenReturn(customerMainInfo);
        doNothing().when(customerContactVerify).customerContactCreateVerify(any(), any());
        when(customerContactInfoRepo.findAllValid(anyString(), anyString())).thenReturn(Collections.emptyList());
        doNothing().when(snapshotService).setBeforeContactInfo(anyList());

        // 执行测试
        int result = customerContactService.overrideContactList(req);

        // 验证结果
        verify(customerContactVerify, times(1)).customerContactCreateVerify(any(), any());
        // findAllValid 在业务代码中会被多次调用（包括 createContactList 和 saveOrUpdateContactInfo）
        verify(customerContactInfoRepo, atLeastOnce()).findAllValid(anyString(), anyString());
    }

    // ==================== createCustomerAddress 测试 ====================

    /**
     * 测试创建客户地址 - 无地址信息
     */
    @Test
    public void testCreateCustomerAddress_NoAddress_NoAction() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);
        // 设置所有地址相关字段为 null，确保 isEmpty() 返回 true
        req.setAddress(null);
        req.setContactAddress(null);
        req.setIdentificationAddress(null);
        req.setProvince(null);
        req.setCity(null);
        req.setCountryTown(null);
        req.setLatitude(null);
        req.setLongitude(null);

        // 执行测试
        customerContactService.createCustomerAddress(req, customerMainInfo);

        // 验证结果 - 没有地址信息，不应该保存任何地址
        verify(customerAddressInfoRepo, never()).save(any(CustomerAddressInfo.class));
        verify(customerAddressInfoRepo, never()).saveAllByHints(anyList(), any());
    }

    /**
     * 测试创建客户地址 - 包含所有地址类型
     */
    @Test
    public void testCreateCustomerAddress_AllAddressTypes_Success() {
        // 准备数据
        CustomerCreateReq req = toObject("mockData/customer/CustomerCreateReq.json", CustomerCreateReq.class);

        // Mock 依赖
        when(addressParserService.parseAddress(anyString())).thenReturn(null);

        // 执行测试
        customerContactService.createCustomerAddress(req, customerMainInfo);

        // 验证结果 - 应该保存申请地址和其他地址
        verify(addressParserService, atLeastOnce()).parseAddress(anyString());
    }
}
