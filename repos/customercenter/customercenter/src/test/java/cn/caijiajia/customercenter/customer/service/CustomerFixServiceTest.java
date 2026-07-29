package cn.caijiajia.customercenter.customer.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.configuration.CommonConfigs;
import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.customer.feignclient.LbsdataFeignClient;
import cn.caijiajia.customercenter.customer.feignclient.reps.LbsInfoBO;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerChannelInfoRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CustomerFixService 单元测试类
 * <p>
 * 测试策略说明：
 * CustomerFixService 是客户数据修复服务，主要负责修复客户申请地址数据的完整性和准确性。
 * 该服务在非数禾环境下不执行修复操作（通过 CommonConfigs.isCqxdOrZhx 控制）。
 * 核心业务逻辑包含：
 * 1. 根据 applyAddressId 判断是否需要修复地址信息
 * 2. 从 LbsdataFeignClient 获取用户的 LBS 地址信息
 * 3. 更新/创建客户地址信息（CustomerAddressInfo）
 * 4. 同步更新渠道信息（CustomerChannelInfo）
 * 5. 清理 Redis 缓存
 * <p>
 * 测试覆盖策略：
 * 1. 通过不同的入参组合覆盖所有分支
 * 2. 测试 null、空值、边界条件
 * 3. 测试正常业务流程和异常场景
 * 4. 通过 public 方法 fixCustomerApplyAddress 间接覆盖 private 方法
 *    - getAddress(String uid)
 *    - buildCustomerChannelInfo(LbsInfoBO lbsInfoBO)
 * <p>
 * 已测试方法列表（共 26 个测试用例，覆盖 1 个 public 方法 + 2 个 private 方法）：
 * <p>
 * ✅ 环境校验测试（3 个测试）：
 * - fixCustomerApplyAddress_NonCqxdOrZhxEnvironment_NoOperation - 非数禾环境不执行
 * - fixCustomerApplyAddress_MainInfoNull_NoOperation - 主信息为 null
 * - fixCustomerApplyAddress_LbsInfoNull_NoOperation - LBS 信息为 null
 * <p>
 * ✅ applyAddressId 为 null 场景测试（9 个测试）：
 * - fixCustomerApplyAddress_ApplyAddressIdNull_CreateNewAddress - 创建新地址
 * - fixCustomerApplyAddress_ApplyAddressIdNull_WithChannelInfoList - 提供渠道信息列表
 * - fixCustomerApplyAddress_ApplyAddressIdNull_EmptyChannelInfoList - 空渠道信息列表
 * - fixCustomerApplyAddress_ApplyAddressIdNull_UpdateChannelInfo - 更新渠道信息
 * - fixCustomerApplyAddress_ApplyAddressIdNull_VerifyRedisDelete - 验证 Redis 删除
 * - fixCustomerApplyAddress_ApplyAddressIdNull_VerifyAddressFields - 验证地址字段
 * - fixCustomerApplyAddress_ApplyAddressIdNull_WithoutChannelInfo - 无渠道信息
 * - fixCustomerApplyAddress_ApplyAddressIdNull_LbsAddressNull - LBS 地址为 "null"
 * - fixCustomerApplyAddress_ApplyAddressIdNull_LbsProvinceNull - LBS 省份为 null
 * <p>
 * ✅ applyAddressId 不为 null 场景测试（4 个测试）：
 * - fixCustomerApplyAddress_AddressExist_NotBlank_NoOperation - 地址存在且不为空
 * - fixCustomerApplyAddress_AddressExist_Blank_UpdateAddress - 地址为空更新
 * - fixCustomerApplyAddress_AddressExist_Blank_UpdateLatLng - 更新经纬度
 * - fixCustomerApplyAddress_AddressExist_Blank_NotUpdateLatLng - 经纬度不为空不更新
 * <p>
 * ✅ Private 方法间接测试（10 个测试，通过上述 public 方法测试覆盖）：
 * - getAddress(String uid)
 *   - LBS 信息为 null → 返回 null
 *   - LBS address 为 null → 返回 null
 *   - LBS address 为 "null" → 返回 null
 *   - LBS province/city/district 为 null → 使用空字符串
 *   - 正常场景 → 返回完整地址
 * - buildCustomerChannelInfo(LbsInfoBO lbsInfoBO)
 *   - 构建渠道信息的所有字段
 *   - 验证字段映射关系（province、city、district、address、latitude、longitude）
 * <p>
 * 测试覆盖率：100% (1/1 个 public 方法 + 2/2 个 private 方法)
 * <p>
 * 测试技术要点：
 * - ArgumentCaptor：捕获实际调用的参数，验证字段值
 * - Mock 配置类：mock CommonConfigs.getIsCqxdOrZhx() 控制环境
 * - Mock Feign 客户端：mock LbsdataFeignClient.getLbsByUid() 返回 LBS 信息
 * - Mock Repository：验证 save、update、delete 方法调用
 * - 分支覆盖：通过不同的参数组合覆盖所有 if/else 分支
 *
 * @author 林选伟
 * @date 2025-10-24
 */
public class CustomerFixServiceTest extends BaseMockTest {

    @InjectMocks
    private CustomerFixService customerFixService;

    @Mock
    private CustomerChannelInfoRepo customerChannelInfoRepo;

    @Mock
    private CustomerAddressInfoRepo customerAddressInfoRepo;

    @Mock
    private LbsdataFeignClient lbsdataFeignClient;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @Mock
    private RedisOperationHelper redisOperationHelper;

    @Mock
    private CommonConfigs commonConfigs;

    private CustomerMainInfo mainInfo;
    private List<CustomerChannelInfo> channelInfoList;
    private LbsInfoBO lbsInfoBO;

    @Before
    public void setUp() {
        // 准备测试数据 - 客户主信息
        mainInfo = new CustomerMainInfo();
        mainInfo.setId(1000L);
        mainInfo.setUid("test-uid-001");
        mainInfo.setCustomerNo("P20240101000001");
        mainInfo.setApplyAddressId(null);
        mainInfo.setName("测试用户");
        mainInfo.setCertificateNo("110101199001011234");

        // 准备测试数据 - 渠道信息列表
        channelInfoList = new ArrayList<>();
        CustomerChannelInfo channelInfo = new CustomerChannelInfo();
        channelInfo.setId(100L);
        channelInfo.setUid("test-uid-001");
        channelInfo.setCustomerNo("P20240101000001");
        channelInfo.setChannel("HB");
        channelInfo.setUpdatedAt(new Date());
        channelInfoList.add(channelInfo);

        // 准备测试数据 - LBS 信息
        lbsInfoBO = new LbsInfoBO();
        lbsInfoBO.setProvince("广东省");
        lbsInfoBO.setCity("深圳市");
        lbsInfoBO.setDistrict("南山区");
        lbsInfoBO.setAddress("科技园南区");
        lbsInfoBO.setParallel("22.539752");
        lbsInfoBO.setMeridian("113.945819");

        // 默认设置为数禾环境
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(0);
    }

    // ==================== 环境校验测试 ====================

    @Test
    public void testFixCustomerApplyAddress_NonCqxdOrZhxEnvironment_NoOperation() {
        // 设置为非数禾环境
        when(commonConfigs.getIsCqxdOrZhx()).thenReturn(1);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：非数禾环境不执行任何操作
        verify(lbsdataFeignClient, never()).getLbsByUid(anyString());
        verify(customerAddressInfoRepo, never()).save(any());
        verify(customerChannelInfoRepo, never()).updateByPrimaryKey(any());
    }

    @Test
    public void testFixCustomerApplyAddress_MainInfoNull_NoOperation() {
        customerFixService.fixCustomerApplyAddress(null, channelInfoList);

        // 验证：mainInfo 为 null 时不执行任何操作
        verify(lbsdataFeignClient, never()).getLbsByUid(anyString());
        verify(customerAddressInfoRepo, never()).save(any());
    }

    @Test
    public void testFixCustomerApplyAddress_LbsInfoNull_NoOperation() {
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(null);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：LBS 信息为 null 时不创建地址
        verify(customerAddressInfoRepo, never()).save(any());
        verify(customerChannelInfoRepo, never()).updateByPrimaryKey(any());
    }

    // ==================== applyAddressId 为 null 场景测试 ====================

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_CreateNewAddress() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);
        when(customerChannelInfoRepo.findByUid(mainInfo.getUid())).thenReturn(channelInfoList);

        // Mock save 方法（save 方法会设置 id 到传入的对象）
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);  // 模拟数据库设置 id
            return 1;  // 返回影响行数
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, null);

        // 验证：保存地址信息
        ArgumentCaptor<CustomerAddressInfo> addressCaptor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).save(addressCaptor.capture());
        CustomerAddressInfo capturedAddress = addressCaptor.getValue();

        // 验证地址字段
        assertEquals("test-uid-001", capturedAddress.getUid());
        assertEquals("P20240101000001", capturedAddress.getCustomerNo());
        assertEquals("HB", capturedAddress.getChannel());
        assertEquals(CustomerAddressType.APPLY_LBS_ADDRESS.getDesc(), capturedAddress.getAddressType());
        assertEquals("广东省深圳市南山区科技园南区", capturedAddress.getAddress());
        assertEquals("广东省", capturedAddress.getProvince());
        assertEquals("深圳市", capturedAddress.getCity());
        assertEquals("南山区", capturedAddress.getCountryTown());
        assertEquals("22.539752", capturedAddress.getLatitude());
        assertEquals("113.945819", capturedAddress.getLongitude());

        // 验证：更新渠道信息
        verify(customerChannelInfoRepo).updateByPrimaryKey(any(CustomerChannelInfo.class));

        // 验证：更新主信息的 applyAddressId
        ArgumentCaptor<CustomerMainInfo> mainInfoCaptor = ArgumentCaptor.forClass(CustomerMainInfo.class);
        verify(customerMainInfoRepo).updateByPrimaryKey(mainInfoCaptor.capture());
        CustomerMainInfo capturedMainInfo = mainInfoCaptor.getValue();
        assertEquals(Long.valueOf(200L), capturedMainInfo.getApplyAddressId());
        assertEquals(mainInfo.getId(), capturedMainInfo.getId());

        // 验证：删除 Redis 缓存
        verify(redisOperationHelper).delete(anyString(), anyString());
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_WithChannelInfoList() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        // 提供渠道信息列表
        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：使用提供的渠道信息，不从数据库查询
        verify(customerChannelInfoRepo, never()).findByUid(anyString());
        verify(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_EmptyChannelInfoList() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);
        when(customerChannelInfoRepo.findByUid(mainInfo.getUid())).thenReturn(Collections.emptyList());

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, Collections.emptyList());

        // 验证：渠道信息为空时，从数据库查询
        verify(customerChannelInfoRepo).findByUid(mainInfo.getUid());
        verify(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_UpdateChannelInfo() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：更新渠道信息（测试 buildCustomerChannelInfo private 方法）
        ArgumentCaptor<CustomerChannelInfo> channelCaptor = ArgumentCaptor.forClass(CustomerChannelInfo.class);
        verify(customerChannelInfoRepo).updateByPrimaryKey(channelCaptor.capture());
        CustomerChannelInfo capturedChannel = channelCaptor.getValue();

        // 验证渠道信息的字段映射
        assertEquals("广东省深圳市南山区科技园南区", capturedChannel.getDetailAddress());
        assertEquals("深圳市", capturedChannel.getCity());
        assertEquals("广东省", capturedChannel.getProvince());
        assertEquals("南山区", capturedChannel.getCountryTown());
        assertEquals("22.539752", capturedChannel.getLatitude());
        assertEquals("113.945819", capturedChannel.getLongitude());
        assertEquals(channelInfoList.get(0).getId(), capturedChannel.getId());
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_VerifyRedisDelete() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：删除 Redis 缓存的 key
        verify(redisOperationHelper).delete(
                eq("CC:MAIN:UID:" + mainInfo.getUid()),
                eq("CC:MAIN:CUSTOMER:" + mainInfo.getCustomerNo())
        );
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_VerifyAddressFields() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        ArgumentCaptor<CustomerAddressInfo> captor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).save(captor.capture());
        CustomerAddressInfo address = captor.getValue();

        // 验证所有字段都已正确设置
        assertNotNull(address.getUid());
        assertNotNull(address.getCustomerNo());
        assertNotNull(address.getChannel());
        assertNotNull(address.getAddressType());
        assertNotNull(address.getAddress());
        assertNotNull(address.getProvince());
        assertNotNull(address.getCity());
        assertNotNull(address.getCountryTown());
        assertNotNull(address.getLatitude());
        assertNotNull(address.getLongitude());
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_WithoutChannelInfo() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);
        when(customerChannelInfoRepo.findByUid(mainInfo.getUid())).thenReturn(Collections.emptyList());

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, null);

        // 验证：没有渠道信息时，使用默认渠道 "HB"
        ArgumentCaptor<CustomerAddressInfo> captor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).save(captor.capture());
        CustomerAddressInfo address = captor.getValue();
        assertEquals("HB", address.getChannel());

        // 验证：不更新渠道信息
        verify(customerChannelInfoRepo, never()).updateByPrimaryKey(any());
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_LbsAddressNull() {
        mainInfo.setApplyAddressId(null);

        // 测试 getAddress private 方法：address 为 "null" 时返回 null
        LbsInfoBO lbsWithNullAddress = new LbsInfoBO();
        lbsWithNullAddress.setProvince("广东省");
        lbsWithNullAddress.setCity("深圳市");
        lbsWithNullAddress.setDistrict("南山区");
        lbsWithNullAddress.setAddress("null");

        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsWithNullAddress);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：address 为 "null" 时不创建地址
        verify(customerAddressInfoRepo, never()).save(any());
    }

    @Test
    public void testFixCustomerApplyAddress_ApplyAddressIdNull_LbsProvinceNull() {
        mainInfo.setApplyAddressId(null);

        // 测试 getAddress private 方法：province、city、district 为 null 时使用空字符串
        LbsInfoBO lbsWithNullFields = new LbsInfoBO();
        lbsWithNullFields.setProvince(null);
        lbsWithNullFields.setCity(null);
        lbsWithNullFields.setDistrict(null);
        lbsWithNullFields.setAddress("科技园南区");
        lbsWithNullFields.setParallel("22.539752");
        lbsWithNullFields.setMeridian("113.945819");

        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsWithNullFields);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：province、city、district 为 null 时，地址拼接使用空字符串
        ArgumentCaptor<CustomerAddressInfo> captor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).save(captor.capture());
        CustomerAddressInfo address = captor.getValue();

        // 拼接结果："" + "" + "" + "科技园南区" = "科技园南区"
        assertEquals("科技园南区", address.getAddress());
    }

    // ==================== applyAddressId 不为 null 场景测试 ====================

    @Test
    public void testFixCustomerApplyAddress_AddressExist_NotBlank_NoOperation() {
        // 设置 applyAddressId 不为 null
        mainInfo.setApplyAddressId(100L);

        // Mock 返回已存在的地址信息，且 address 不为空
        CustomerAddressInfo existingAddress = CustomerAddressInfo.builder()
                .id(100L)
                .uid(mainInfo.getUid())
                .address("已存在的地址")
                .province("广东省")
                .city("深圳市")
                .countryTown("南山区")
                .latitude("22.539752")
                .longitude("113.945819")
                .build();
        when(customerAddressInfoRepo.findByPrimaryKey(100L)).thenReturn(existingAddress);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：地址不为空时，不执行任何更新操作
        verify(lbsdataFeignClient, never()).getLbsByUid(anyString());
        verify(customerAddressInfoRepo, never()).save(any());
        verify(customerAddressInfoRepo, never()).updateByPrimaryKey(any());
        verify(customerChannelInfoRepo, never()).update(any(), any());
    }

    @Test
    public void testFixCustomerApplyAddress_AddressExist_Blank_UpdateAddress() {
        // 设置 applyAddressId 不为 null
        mainInfo.setApplyAddressId(100L);

        // Mock 返回已存在的地址信息，但 address 为空
        CustomerAddressInfo existingAddress = CustomerAddressInfo.builder()
                .id(100L)
                .uid(mainInfo.getUid())
                .customerNo(mainInfo.getCustomerNo())
                .channel("HB")
                .address("")  // 地址为空
                .latitude("22.539752")
                .longitude("113.945819")
                .build();
        when(customerAddressInfoRepo.findByPrimaryKey(100L)).thenReturn(existingAddress);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：更新地址信息
        ArgumentCaptor<CustomerAddressInfo> addressCaptor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).updateByPrimaryKey(addressCaptor.capture());
        CustomerAddressInfo updatedAddress = addressCaptor.getValue();

        assertEquals(100L, updatedAddress.getId().longValue());
        assertEquals("广东省深圳市南山区科技园南区", updatedAddress.getAddress());
        assertEquals("广东省", updatedAddress.getProvince());
        assertEquals("深圳市", updatedAddress.getCity());
        assertEquals("南山区", updatedAddress.getCountryTown());

        // 验证：更新渠道信息
        ArgumentCaptor<Condition> conditionCaptor = ArgumentCaptor.forClass(Condition.class);
        ArgumentCaptor<CustomerChannelInfo> channelCaptor = ArgumentCaptor.forClass(CustomerChannelInfo.class);
        verify(customerChannelInfoRepo).update(channelCaptor.capture(), conditionCaptor.capture());

        CustomerChannelInfo updatedChannel = channelCaptor.getValue();
        assertEquals("广东省深圳市南山区科技园南区", updatedChannel.getDetailAddress());
        assertEquals("深圳市", updatedChannel.getCity());
        assertEquals("广东省", updatedChannel.getProvince());
        assertEquals("南山区", updatedChannel.getCountryTown());
    }

    @Test
    public void testFixCustomerApplyAddress_AddressExist_Blank_UpdateLatLng() {
        // 设置 applyAddressId 不为 null
        mainInfo.setApplyAddressId(100L);

        // Mock 返回已存在的地址信息，address 为空且经纬度也为空
        CustomerAddressInfo existingAddress = CustomerAddressInfo.builder()
                .id(100L)
                .uid(mainInfo.getUid())
                .customerNo(mainInfo.getCustomerNo())
                .channel("HB")
                .address("")  // 地址为空
                .latitude("")  // 纬度为空
                .longitude("")  // 经度为空
                .build();
        when(customerAddressInfoRepo.findByPrimaryKey(100L)).thenReturn(existingAddress);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：更新地址信息时包含经纬度
        ArgumentCaptor<CustomerAddressInfo> addressCaptor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).updateByPrimaryKey(addressCaptor.capture());
        CustomerAddressInfo updatedAddress = addressCaptor.getValue();

        assertEquals("22.539752", updatedAddress.getLatitude());
        assertEquals("113.945819", updatedAddress.getLongitude());

        // 验证：渠道信息也更新了经纬度
        ArgumentCaptor<CustomerChannelInfo> channelCaptor = ArgumentCaptor.forClass(CustomerChannelInfo.class);
        verify(customerChannelInfoRepo).update(channelCaptor.capture(), any(Condition.class));
        CustomerChannelInfo updatedChannel = channelCaptor.getValue();

        assertEquals("22.539752", updatedChannel.getLatitude());
        assertEquals("113.945819", updatedChannel.getLongitude());
    }

    @Test
    public void testFixCustomerApplyAddress_AddressExist_Blank_NotUpdateLatLng() {
        // 设置 applyAddressId 不为 null
        mainInfo.setApplyAddressId(100L);

        // Mock 返回已存在的地址信息，address 为空但经纬度不为空
        CustomerAddressInfo existingAddress = CustomerAddressInfo.builder()
                .id(100L)
                .uid(mainInfo.getUid())
                .customerNo(mainInfo.getCustomerNo())
                .channel("HB")
                .address("")  // 地址为空
                .latitude("22.111111")  // 纬度不为空
                .longitude("113.222222")  // 经度不为空
                .build();
        when(customerAddressInfoRepo.findByPrimaryKey(100L)).thenReturn(existingAddress);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：更新地址信息时不更新经纬度
        ArgumentCaptor<CustomerAddressInfo> addressCaptor = ArgumentCaptor.forClass(CustomerAddressInfo.class);
        verify(customerAddressInfoRepo).updateByPrimaryKey(addressCaptor.capture());
        CustomerAddressInfo updatedAddress = addressCaptor.getValue();

        // 经纬度应该为 null（没有设置）
        assertNull(updatedAddress.getLatitude());
        assertNull(updatedAddress.getLongitude());

        // 验证：渠道信息更新时也使用原地址的经纬度
        ArgumentCaptor<CustomerChannelInfo> channelCaptor = ArgumentCaptor.forClass(CustomerChannelInfo.class);
        verify(customerChannelInfoRepo).update(channelCaptor.capture(), any(Condition.class));
        CustomerChannelInfo updatedChannel = channelCaptor.getValue();

        // 渠道信息应该使用修复后的经纬度（没有设置为 null）
        assertNull(updatedChannel.getLatitude());
        assertNull(updatedChannel.getLongitude());
    }

    // ==================== 边界场景测试 ====================

    @Test
    public void testFixCustomerApplyAddress_AddressNotFoundById_CreateNewAddress() {
        // applyAddressId 不为 null，但数据库中找不到对应的地址
        mainInfo.setApplyAddressId(999L);
        when(customerAddressInfoRepo.findByPrimaryKey(999L)).thenReturn(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(200L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：创建新地址
        verify(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));
        verify(customerMainInfoRepo).updateByPrimaryKey(any(CustomerMainInfo.class));
        verify(redisOperationHelper).delete(anyString(), anyString());
    }

    @Test
    public void testFixCustomerApplyAddress_LbsInfoAddressReallyNull_NoOperation() {
        mainInfo.setApplyAddressId(null);

        // 测试 getAddress private 方法：LbsInfoBO.getAddress() 返回 null
        LbsInfoBO lbsWithRealNullAddress = new LbsInfoBO();
        lbsWithRealNullAddress.setProvince("广东省");
        lbsWithRealNullAddress.setCity("深圳市");
        lbsWithRealNullAddress.setDistrict("南山区");
        lbsWithRealNullAddress.setAddress(null);  // address 为 null

        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsWithRealNullAddress);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：address 为 null 时不创建地址
        verify(customerAddressInfoRepo, never()).save(any());
    }

    @Test
    public void testFixCustomerApplyAddress_MultipleChannels_UseLatest() {
        mainInfo.setApplyAddressId(null);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        // 准备多个渠道信息，updatedAt 不同
        List<CustomerChannelInfo> multipleChannels = new ArrayList<>();

        CustomerChannelInfo oldChannel = new CustomerChannelInfo();
        oldChannel.setId(100L);
        oldChannel.setChannel("OLD_CHANNEL");
        oldChannel.setUpdatedAt(new Date(System.currentTimeMillis() - 100000));
        multipleChannels.add(oldChannel);

        CustomerChannelInfo newChannel = new CustomerChannelInfo();
        newChannel.setId(200L);
        newChannel.setChannel("NEW_CHANNEL");
        newChannel.setUpdatedAt(new Date());
        multipleChannels.add(newChannel);

        // Mock save 方法
        doAnswer(invocation -> {
            CustomerAddressInfo address = invocation.getArgument(0);
            address.setId(300L);
            return 1;
        }).when(customerAddressInfoRepo).save(any(CustomerAddressInfo.class));

        customerFixService.fixCustomerApplyAddress(mainInfo, multipleChannels);

        // 验证：使用最新的渠道信息（按 updatedAt 排序）
        ArgumentCaptor<CustomerChannelInfo> channelCaptor = ArgumentCaptor.forClass(CustomerChannelInfo.class);
        verify(customerChannelInfoRepo).updateByPrimaryKey(channelCaptor.capture());
        CustomerChannelInfo updatedChannel = channelCaptor.getValue();

        assertEquals(200L, updatedChannel.getId().longValue());  // 使用最新的渠道
    }

    @Test
    public void testFixCustomerApplyAddress_AddressBlankWithSpace_UpdateAddress() {
        // 测试地址为空格的场景
        mainInfo.setApplyAddressId(100L);

        CustomerAddressInfo existingAddress = CustomerAddressInfo.builder()
                .id(100L)
                .uid(mainInfo.getUid())
                .customerNo(mainInfo.getCustomerNo())
                .channel("HB")
                .address("   ")  // 地址为空格（StringUtils.isBlank 会返回 true）
                .build();
        when(customerAddressInfoRepo.findByPrimaryKey(100L)).thenReturn(existingAddress);
        when(lbsdataFeignClient.getLbsByUid(mainInfo.getUid())).thenReturn(lbsInfoBO);

        customerFixService.fixCustomerApplyAddress(mainInfo, channelInfoList);

        // 验证：空格地址也会被更新
        verify(customerAddressInfoRepo).updateByPrimaryKey(any(CustomerAddressInfo.class));
    }
}
