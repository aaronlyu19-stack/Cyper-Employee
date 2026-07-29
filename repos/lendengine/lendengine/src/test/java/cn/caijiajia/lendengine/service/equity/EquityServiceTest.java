package cn.caijiajia.lendengine.service.equity;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendEquityBo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.EquityNoticeReq;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.domain.TLendEquity;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.mapper.TLendEquityMapper;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.impl.cache.CacheService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.modelmapper.ModelMapper;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * EquityService 单元测试
 * 测试权益操作服务的各项功能
 *
 */
class EquityServiceTest {

    @InjectMocks
    private EquityService equityService;

    @Mock
    private TLendEquityMapper tLendEquityMapper;

    @Mock
    private ILendApplyService lendApplyService;

    @Mock
    private ILendBizFlowClient lendBizFlowClient;

    @Mock
    private DistributedLock distributedLock;

    @Mock
    private Configs configs;

    @Mock
    private CacheService cacheService;

    @Mock
    private ModelMapper mapper;

    @Mock
    private IExtendService extendService;

    private static final String TEST_UID = "test_uid_123456";
    private static final String TEST_BIZ_SERIAL = "test_serial_20251126";
    private static final String TEST_ORDER_NO = "order_001";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // 清理 ThreadLocal
        ParameterThreadLocal.clear();
    }

    // ==================== 新增：测试权益配置获取（缓存命中场景） ====================

    @Test
    public void testGetHeavyEquityConf_CacheHit_Success() {
        // Arrange
        String bizSerial = "BIZ123";
        String uid = "user123";
        String equityType = VipProductClassEnum.FEE_PACKAGE.name();

        EquityConf expectedConf = new EquityConf();
        expectedConf.setIsOpen(true);
        expectedConf.setEquityRate("12.99");
        expectedConf.setIsHold(true);

        String cachedJson = JSON.toJSONString(expectedConf);
        when(cacheService.get(anyString())).thenReturn(cachedJson);

        // Act
        EquityConf result = equityService.getHeavyEquityConf(bizSerial, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(expectedConf.getIsOpen(), result.getIsOpen());
        assertEquals(expectedConf.getEquityRate(), result.getEquityRate());
        assertEquals(expectedConf.getIsHold(), result.getIsHold());
        verify(cacheService).get(anyString());
        verify(configs, never()).getEquityHoldConf(); // 不应该访问配置
    }

    @Test
    public void testGetHeavyEquityConf_CacheHit_InvalidJson() {
        // Arrange
        String bizSerial = "BIZ123";
        String uid = "user123";
        String equityType = VipProductClassEnum.VIPSHIP.name();

        when(cacheService.get(anyString())).thenReturn("invalid json");

        // Act
        EquityConf result = equityService.getHeavyEquityConf(bizSerial, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(false, result.getIsOpen()); // 返回默认对象
    }

    // ==================== 新增：测试权益配置获取（缓存未命中场景） ====================

    @Test
    public void testGetHeavyEquityConf_CacheMiss_ConfigExists() {
        // Arrange
        String bizSerial = "BIZ123";
        String uid = "user123";
        String equityType = VipProductClassEnum.INSURE.name();

        when(cacheService.get(anyString())).thenReturn(null); // 缓存未命中

        EquityConf conf = new EquityConf();
        conf.setIsOpen(true);
        conf.setEquityRate("15.5");

        when(configs.getEquityHoldConf()).thenReturn(conf);

        // Act
        EquityConf result = equityService.getHeavyEquityConf(bizSerial, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(true, result.getIsOpen());
        assertEquals("15.5", result.getEquityRate());
        verify(cacheService).set(anyString(), anyString(), anyLong(), any());
    }

    @Test
    public void testGetHeavyEquityConf_CacheMiss_ConfigNotExists() {
        // Arrange
        String bizSerial = "BIZ123";
        String uid = "user123";
        String equityType = "NON_EXISTENT_TYPE";

        when(cacheService.get(anyString())).thenReturn(null);


        when(configs.getEquityHoldConf()).thenReturn(new EquityConf());

        // Act
        EquityConf result = equityService.getHeavyEquityConf(bizSerial, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(false, result.getIsOpen()); // 返回默认对象
        verify(cacheService, never()).set(anyString(), anyString(), anyLong(), any()); // 不应该缓存
    }

    @Test
    public void testGetHeavyEquityConf_CacheMiss_ConfigMapIsNull() {
        // Arrange
        String bizSerial = "BIZ123";
        String uid = "user123";
        String equityType = VipProductClassEnum.FEE_PACKAGE.name();

        when(cacheService.get(anyString())).thenReturn(null);
        when(configs.getEquityHoldConf()).thenReturn(null);

        // Act
        EquityConf result = equityService.getHeavyEquityConf(bizSerial, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(false, result.getIsOpen());
    }

    // ==================== 新增：测试getEquityConf方法（重资产场景） ====================

    @Test
    public void testGetEquityConf_HeavyAsset_ConfigExists() {
        // Arrange
        String bank = "ZYB";
        String uid = "user123";
        String equityType = VipProductClassEnum.VIPSHIP.name();

        EquityConf conf = new EquityConf();
        conf.setIsHold(true);

        when(configs.getEquityHoldConf()).thenReturn(conf);

        // Act
        EquityConf result = equityService.getEquityConf(bank, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(true, result.getIsHold());
    }

    @Test
    public void testGetEquityConf_HeavyAsset_ConfigNotExists() {
        // Arrange
        String bank = "ZYB";
        String uid = "user123";
        String equityType = "UNKNOWN_TYPE";
        when(configs.getEquityHoldConf()).thenReturn(null);

        // Act
        EquityConf result = equityService.getEquityConf(bank, uid, equityType);

        // Assert
        assertNotNull(result);
        assertEquals(false, result.getIsOpen()); // 默认值
    }

    // ==================== 新增：测试 isHitEquityFlag 方法 ====================

    /**
     * 测试场景1: API渠道 - 直接返回上游传入的值(true)
     */
    @Test
    public void testIsHitEquityFlag_ApiChannel_SupportEquityTrue_ReturnsTrue() {
        // Arrange
        String uid = "user123";
        String bizSerial = "BIZ123";
        String lendSource = "api_channel";
        boolean supportEquity = true;

        // Act
        boolean result = equityService.isHitEquityFlag(uid, bizSerial, lendSource, supportEquity);

        // Assert
        assertTrue(result, "API渠道应该直接返回上游传入的值true");
        verify(configs, never()).getEquityHoldConf(); // 不应该查询配置
    }

    /**
     * 测试场景2: API渠道 - 直接返回上游传入的值(false)
     */
    @Test
    public void testIsHitEquityFlag_ApiChannel_SupportEquityFalse_ReturnsFalse() {
        // Arrange
        String uid = "user123";
        String bizSerial = "BIZ123";
        String lendSource = "api_channel";
        boolean supportEquity = false;

        // Act
        boolean result = equityService.isHitEquityFlag(uid, bizSerial, lendSource, supportEquity);

        // Assert
        assertFalse(result, "API渠道应该直接返回上游传入的值false");
        verify(configs, never()).getEquityHoldConf(); // 不应该查询配置
    }

    /**
     * 测试场景3: 主营渠道 - supportEquity为false时直接返回false
     */
    @Test
    public void testIsHitEquityFlag_MainChannel_SupportEquityFalse_ReturnsFalse() {
        // Arrange
        String uid = "user123";
        String bizSerial = "BIZ123";
        String lendSource = "main_channel";
        boolean supportEquity = false;

        // Act
        boolean result = equityService.isHitEquityFlag(uid, bizSerial, lendSource, supportEquity);

        // Assert
        assertFalse(result, "主营渠道supportEquity为false时应该返回false");
        verify(configs, never()).getEquityHoldConf(); // 不应该查询配置
    }

    /**
     * 测试场景4: 主营渠道 - supportEquity为true且权益配置开启时返回true
     */
    @Test
    public void testIsHitEquityFlag_MainChannel_SupportEquityTrue_EquityConfOpen_ReturnsTrue() {
        // Arrange
        String uid = "user123";
        String bizSerial = "BIZ123";
        String lendSource = "main_channel";
        boolean supportEquity = true;

        // Mock 缓存返回
        EquityConf equityConf = new EquityConf();
        equityConf.setIsOpen(true);
        String cachedJson = JSON.toJSONString(equityConf);
        when(cacheService.get(anyString())).thenReturn(cachedJson);

        // Act
        boolean result = equityService.isHitEquityFlag(uid, bizSerial, lendSource, supportEquity);

        // Assert
        assertTrue(result, "主营渠道supportEquity为true且权益配置开启时应该返回true");
    }

    /**
     * 测试场景5: 主营渠道 - supportEquity为true但权益配置关闭时返回false
     */
    @Test
    public void testIsHitEquityFlag_MainChannel_SupportEquityTrue_EquityConfClosed_ReturnsFalse() {
        // Arrange
        String uid = "user123";
        String bizSerial = "BIZ123";
        String lendSource = "main_channel";
        boolean supportEquity = true;

        // Mock 缓存返回
        EquityConf equityConf = new EquityConf();
        equityConf.setIsOpen(false);
        String cachedJson = JSON.toJSONString(equityConf);
        when(cacheService.get(anyString())).thenReturn(cachedJson);

        // Act
        boolean result = equityService.isHitEquityFlag(uid, bizSerial, lendSource, supportEquity);

        // Assert
        assertFalse(result, "主营渠道supportEquity为true但权益配置关闭时应该返回false");
    }

    /**
     * 测试场景6: 主营渠道 - supportEquity为true但权益配置为null时返回false
     */
    @Test
    public void testIsHitEquityFlag_MainChannel_SupportEquityTrue_EquityConfNull_ReturnsFalse() {
        // Arrange
        String uid = "user123";
        String bizSerial = "BIZ123";
        String lendSource = "main_channel";
        boolean supportEquity = true;

        // Mock 缓存返回
        EquityConf equityConf = new EquityConf();
        equityConf.setIsOpen(null);
        String cachedJson = JSON.toJSONString(equityConf);
        when(cacheService.get(anyString())).thenReturn(cachedJson);

        // Act
        boolean result = equityService.isHitEquityFlag(uid, bizSerial, lendSource, supportEquity);

        // Assert
        assertFalse(result, "主营渠道权益配置isOpen为null时应该返回false");
    }

    // ==================== 原有测试 ====================

    // ==================== equityNoticeProcess 测试 ====================

    /**
     * 测试场景1: 不支持权益时不处理
     */
    @Test
    public void testEquityNoticeProcess_NotSupportEquity_NoProcessing() {
        // Given: 设置不支持权益
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setCanUseEquity(false);
        lendApplyBo.setEquityInfo(equityInfo);

        LendApplyBo.EquityInfo equityNoticeInfo = new LendApplyBo.EquityInfo();
        equityNoticeInfo.setHasUsedEquity(true);

        LendApplyCommitInput input = new LendApplyCommitInput();

        // When: 调用方法
        equityService.equityNoticeProcess(equityNoticeInfo, lendApplyBo, input);

        // Then: 验证不会更新
        assertFalse(lendApplyBo.fetchEquityInfo().isEquityNotice(), "不应该设置权益通知标志");
        assertNull(input.getHasUsedEquity(), "不应该设置 hasUsedEquity");
    }

    /**
     * 测试场景2: 已使用权益时不处理
     */
    @Test
    public void testEquityNoticeProcess_AlreadyUsedEquity_NoProcessing() {
        // Given: 设置已使用权益
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setCanUseEquity(true);
        equityInfo.setHasUsedEquity(true);
        lendApplyBo.setEquityInfo(equityInfo);

        LendApplyBo.EquityInfo equityNoticeInfo = new LendApplyBo.EquityInfo();
        LendApplyCommitInput input = new LendApplyCommitInput();

        // When: 调用方法
        equityService.equityNoticeProcess(equityNoticeInfo, lendApplyBo, input);

        // Then: 验证不会更新
        assertFalse(lendApplyBo.fetchEquityInfo().isEquityNotice(), "不应该设置权益通知标志");
    }

    /**
     * 测试场景3: 权益通知为空时不处理
     */
    @Test
    public void testEquityNoticeProcess_NullEquityNotice_NoProcessing() {
        // Given: 权益通知为空
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setCanUseEquity(true);
        equityInfo.setHasUsedEquity(false);
        lendApplyBo.setEquityInfo(equityInfo);

        LendApplyCommitInput input = new LendApplyCommitInput();

        // When: 调用方法
        equityService.equityNoticeProcess(null, lendApplyBo, input);

        // Then: 验证不会更新
        assertFalse(lendApplyBo.fetchEquityInfo().isEquityNotice(), "不应该设置权益通知标志");
    }

    /**
     * 测试场景4: 正常场景 - 使用权益并更新信息
     */
    @Test
    public void testEquityNoticeProcess_ValidEquityNotice_UpdateSuccessfully() {
        // Given: 准备权益通知信息
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setCanUseEquity(true);
        equityInfo.setHasUsedEquity(false);
        lendApplyBo.setEquityInfo(equityInfo);

        LendApplyBo.EquityInfo equityNoticeInfo = new LendApplyBo.EquityInfo();
        equityNoticeInfo.setHasUsedEquity(true);
        equityNoticeInfo.setEquityProductCd("product_001");
        equityNoticeInfo.setEquityToken("token_abc123");
        equityNoticeInfo.setSceneType("scene_type_1");

        LendApplyCommitInput input = new LendApplyCommitInput();

        // When: 调用方法
        equityService.equityNoticeProcess(equityNoticeInfo, lendApplyBo, input);

        // Then: 验证更新结果
        LendApplyBo.EquityInfo resultEquityInfo = lendApplyBo.fetchEquityInfo();
        assertTrue(resultEquityInfo.isEquityNotice(), "应该设置权益通知标志");
        assertTrue(resultEquityInfo.isHasUsedEquity(), "应该设置 hasUsedEquity");
        assertEquals("product_001", resultEquityInfo.getEquityProductCd(), "应该设置产品编码");
        assertEquals("token_abc123", resultEquityInfo.getEquityToken(), "应该设置 token");
        assertEquals("scene_type_1", resultEquityInfo.getSceneType(), "应该设置场景类型");

        // 验证 input 也被更新
        assertTrue(input.getHasUsedEquity(), "input 应该设置 hasUsedEquity");
        assertEquals("product_001", input.getEquityProductCd(), "input 应该设置产品编码");
        assertEquals("token_abc123", input.getEquityToken(), "input 应该设置 token");
        assertEquals("scene_type_1", input.getSceneType(), "input 应该设置场景类型");
    }

    // ==================== getHeavyEquityConfByCache 测试 ====================

    /**
     * 测试场景5: 缓存不存在时从配置获取并缓存
     */
    @Test
    public void testGetHeavyEquityConfByCache_CacheNotExists_FetchFromConfig() {
        // Given: 缓存不存在
        when(cacheService.get(anyString())).thenReturn(null);

        EquityConf mockEquityConf = new EquityConf();
        when(configs.getEquityHoldConf()).thenReturn(mockEquityConf);

        // When: 调用方法
        EquityConf result = equityService.getHeavyEquityConf(TEST_BIZ_SERIAL, TEST_UID, VipProductClassEnum.FEE_PACKAGE.name());

        // Then: 验证结果
        assertNotNull(result, "结果不应为空");

        // 验证缓存被设置
        verify(cacheService, times(1)).set(anyString(), anyString(), eq(30L), eq(TimeUnit.MINUTES));
    }

    /**
     * 测试场景6: 缓存存在时直接从缓存获取
     */
    @Test
    public void testGetHeavyEquityConfByCache_CacheExists_FetchFromCache() {
        // Given: 缓存存在
        EquityConf cachedConf = new EquityConf();
        Map<String, EquityConf> map = new HashMap<>();
        map.put(VipProductClassEnum.FEE_PACKAGE.name(), cachedConf);
        map.put(VipProductClassEnum.INSURE.name(), cachedConf);
        when(cacheService.get(anyString())).thenReturn(JSON.toJSONString(map));

        // When: 调用方法
        EquityConf result = equityService.getHeavyEquityConf(TEST_BIZ_SERIAL, TEST_UID, VipProductClassEnum.FEE_PACKAGE.name());

        // Then: 验证结果
        assertNotNull(result, "结果不应为空");

        // 验证不会调用配置服务
        verify(configs, never());
        // 验证不会设置缓存
        verify(cacheService, never()).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }

    // ==================== firstLendRouteUsedEquity 测试 ====================

    /**
     * 测试场景7: 首次路由使用权益配置为1
     */
    @Test
    public void testFirstLendRouteUsedEquity_ConfigIsOne_ReturnsTrue() {
        // Given: 配置为1
        when(configs.getFirstTrialSchemeSelectedEquity()).thenReturn(1);

        // When: 调用方法
        boolean result = equityService.firstLendRouteUsedEquity(TEST_UID);

        // Then: 验证结果
        assertTrue(result, "应该返回 true");
    }

    /**
     * 测试场景8: 首次路由不使用权益配置为0
     */
    @Test
    public void testFirstLendRouteUsedEquity_ConfigIsZero_ReturnsFalse() {
        // Given: 配置为0
        when(configs.getFirstTrialSchemeSelectedEquity()).thenReturn(0);

        // When: 调用方法
        boolean result = equityService.firstLendRouteUsedEquity(TEST_UID);

        // Then: 验证结果
        assertFalse(result, "应该返回 false");
    }

    /**
     * 测试场景9: 首次路由权益配置为null
     */
    @Test
    public void testFirstLendRouteUsedEquity_ConfigIsNull_ReturnsFalse() {
        // Given: 配置为null
        when(configs.getFirstTrialSchemeSelectedEquity()).thenReturn(null);

        // When: 调用方法
        boolean result = equityService.firstLendRouteUsedEquity(TEST_UID);

        // Then: 验证结果
        assertFalse(result, "应该返回 false");
    }

    // ==================== getEquityConf 测试 ====================


    @Test
    public void testUpdateEquityAmount_Exists() {
        String equityOrderNo = "EQUITY123";
        int newAmount = 200;

        TLendEquity mockEquity = new TLendEquity();
        mockEquity.setEquityOrderNo(equityOrderNo);
        mockEquity.setEquityValue(100);

        when(tLendEquityMapper.selectByEquityOrderNo(equityOrderNo)).thenReturn(mockEquity);
        when(tLendEquityMapper.updateByPrimaryKeySelective(any(TLendEquity.class))).thenReturn(1);

        boolean result = equityService.updateEquityAmount(equityOrderNo, newAmount);

        assertTrue(result);
        assertEquals(newAmount, mockEquity.getEquityValue());
        assertNotNull(mockEquity.getUpdatedAt());
        verify(tLendEquityMapper).selectByEquityOrderNo(equityOrderNo);
        verify(tLendEquityMapper).updateByPrimaryKeySelective(mockEquity);
    }

    @Test
    public void testUpdateEquityAmount_NotFound() {
        when(tLendEquityMapper.selectByEquityOrderNo(anyString())).thenReturn(null);
        assertFalse(equityService.updateEquityAmount("NON_EXISTENT", 100));
    }

    @Test
    public void testUpdateEquityAmount_NullInput() {
        assertThrows(IllegalArgumentException.class, () -> equityService.updateEquityAmount(null, 100));
    }

    @Test
    public void testCreateOrUpdateEquity_Insert() {
        TLendEquity equity = new TLendEquity();
        equity.setBizSerial("BIZ123");
        equity.setId(null);

        when(tLendEquityMapper.selectByBizSerial("BIZ123")).thenReturn(null);
        when(tLendEquityMapper.insertSelective(equity)).thenReturn(1);

        equityService.createOrUpdateEquity(equity);

        verify(tLendEquityMapper).insertSelective(equity);
    }

    @Test
    public void testCreateOrUpdateEquity_Update() {
        TLendEquity existing = new TLendEquity();
        existing.setId(1L);
        existing.setBizSerial("BIZ123");

        TLendEquity update = new TLendEquity();
        update.setBizSerial("BIZ123");
        update.setId(null);
        update.setEquityValue(200);

        when(tLendEquityMapper.selectByBizSerial("BIZ123")).thenReturn(existing);
        when(tLendEquityMapper.updateByPrimaryKeySelective(update)).thenReturn(1);

        equityService.createOrUpdateEquity(update);

        verify(tLendEquityMapper).updateByPrimaryKeySelective(update);
    }

    // ==================== queryEquity 测试 ====================

    /**
     * 测试场景14: 查询权益成功返回列表
     */
    @Test
    public void testQueryEquity_ValidOrderNos_ReturnsEquityList() {
        // Given: 准备权益数据
        List<String> orderNos = Arrays.asList(TEST_ORDER_NO, "order_002");

        TLendEquity equity1 = new TLendEquity();
        equity1.setOrderNo(TEST_ORDER_NO);
        equity1.setEquityValue(5000);

        TLendEquity equity2 = new TLendEquity();
        equity2.setOrderNo("order_002");
        equity2.setEquityValue(10000);

        List<TLendEquity> tLendEquities = Arrays.asList(equity1, equity2);
        when(tLendEquityMapper.selectByExample(any())).thenReturn(tLendEquities);

        LendEquityBo bo1 = new LendEquityBo();
        bo1.setOrderNo(TEST_ORDER_NO);
        LendEquityBo bo2 = new LendEquityBo();
        bo2.setOrderNo("order_002");

        when(mapper.map(equity1, LendEquityBo.class)).thenReturn(bo1);
        when(mapper.map(equity2, LendEquityBo.class)).thenReturn(bo2);

        // When: 调用方法
        List<LendEquityBo> result = equityService.queryEquity(orderNos);

        // Then: 验证结果
        assertNotNull(result, "结果不应为空");
        assertEquals(2, result.size(), "应该返回2条记录");
        assertEquals(TEST_ORDER_NO, result.get(0).getOrderNo(), "第一条记录订单号正确");
        assertEquals("order_002", result.get(1).getOrderNo(), "第二条记录订单号正确");
    }

    /**
     * 测试场景15: 查询权益时订单号列表为空返回空列表
     */
    @Test
    public void testQueryEquity_EmptyResult_ReturnsEmptyList() {
        // Given: 查询结果为空
        List<String> orderNos = List.of(TEST_ORDER_NO);
        when(tLendEquityMapper.selectByExample(any())).thenReturn(Collections.emptyList());

        // When: 调用方法
        List<LendEquityBo> result = equityService.queryEquity(orderNos);

        // Then: 验证结果
        assertNotNull(result, "结果不应为空");
        assertTrue(result.isEmpty(), "应该返回空列表");
    }

    // ==================== equityNotice 测试 ====================

    @Test
    public void testEquityNotice_AlreadyUsedAndSameRequest() {
        EquityNoticeReq req = new EquityNoticeReq();
        req.setBizSerial("BIZ123");
        req.setHasUsedEquity(true);

        LendApply mockApply = mock(LendApply.class);
        when(mockApply.getBizTypeTag()).thenReturn(BizTypeTagCode.USED_EQUITY.getTag());
        when(lendApplyService.getByBizSerial("BIZ123", true)).thenReturn(mockApply);

        LendengineBaseResp resp = equityService.equityNotice(req);

        assertTrue(resp.isSuccess());
        verify(lendBizFlowClient, never()).resumeRun(any(), any(), any());
    }

    @Test
    public void testEquityNotice_RequestToUseEquity_Success() {
        EquityNoticeReq req = new EquityNoticeReq();
        req.setBizSerial("BIZ123");
        req.setHasUsedEquity(true);
        req.setEquityProductCd("product_001");
        req.setEquityToken("token_abc");

        LendApply mockApply = mock(LendApply.class);
        when(mockApply.getBizTypeTag()).thenReturn("");
        when(mockApply.getApplyStatus()).thenReturn(LendApplyStatus.init);

        when(lendApplyService.getByBizSerial("BIZ123", true)).thenReturn(mockApply);
        doNothing().when(extendService).update(anyString(), anyString());

        LendengineBaseResp resp = equityService.equityNotice(req);

        assertTrue(resp.isSuccess());
        verify(lendBizFlowClient).resumeRun(eq(BizFlowKeyEnum.LEND_APPLY_HEAVY_ASSET_COMMIT), eq("BIZ123"), anyMap());
    }

    @Test
    public void testEquityNotice_AlreadyUsedButTryToRemove() {
        EquityNoticeReq req = new EquityNoticeReq();
        req.setBizSerial("BIZ123");
        req.setHasUsedEquity(false);

        LendApply mockApply = mock(LendApply.class);
        when(mockApply.getBizTypeTag()).thenReturn(BizTypeTagCode.USED_EQUITY.getTag());

        when(lendApplyService.getByBizSerial("BIZ123", true)).thenReturn(mockApply);

        LendengineBaseResp resp = equityService.equityNotice(req);

        assertFalse(resp.isSuccess());
        assertEquals(ErrorRspCode.ENE_HAS_USED_EQUITY_ERROR.getCode(), resp.getRespCode());
    }

    @Test
    public void testEquityNotice_OrderNotInInitState() {
        EquityNoticeReq req = new EquityNoticeReq();
        req.setBizSerial("BIZ123");
        req.setHasUsedEquity(true);

        LendApply mockApply = mock(LendApply.class);
        when(mockApply.getBizTypeTag()).thenReturn("");
        when(mockApply.getApplyStatus()).thenReturn(LendApplyStatus.lending);

        when(lendApplyService.getByBizSerial("BIZ123", true)).thenReturn(mockApply);

        LendengineBaseResp resp = equityService.equityNotice(req);

        assertFalse(resp.isSuccess());
        assertEquals(ErrorRspCode.ENE_LEND_ORDER_CONFIRMED_ERROR.getCode(), resp.getRespCode());
    }

    // ==================== getEquityNotice 测试 ====================

    /**
     * 测试场景16: 获取权益通知结果成功
     */
    @Test
    public void testGetEquityNotice_ValidBizSerial_ReturnsEquityInfo() {
        // Given: 准备借款申请单
        LendApply lendApply = new LendApply();
        lendApply.setBizSerial(TEST_BIZ_SERIAL);

        Map<String, Object> extField = new HashMap<>();
        LendApplyBo.EquityInfo equityInfo = new LendApplyBo.EquityInfo();
        equityInfo.setHasUsedEquity(true);
        equityInfo.setEquityProductCd("product_001");
        extField.put(BizFlowFactEnum.EQUITY_NOTICE_RESULT.getKey(), JSON.toJSONString(equityInfo));
        lendApply.setExtField(extField);

        when(lendApplyService.getByBizSerial(TEST_BIZ_SERIAL, true)).thenReturn(lendApply);

        // When: 调用方法
        LendApplyBo.EquityInfo result = equityService.getEquityNotice(TEST_BIZ_SERIAL);

        // Then: 验证结果
        assertNotNull(result, "结果不应为空");
        assertTrue(result.isHasUsedEquity(), "应该使用了权益");
        assertEquals("product_001", result.getEquityProductCd(), "产品编码正确");
    }

    /**
     * 测试场景17: 获取权益通知结果为空
     */
    @Test
    public void testGetEquityNotice_NoEquityNotice_ReturnsNull() {
        // Given: 扩展字段中没有权益通知结果
        LendApply lendApply = new LendApply();
        lendApply.setBizSerial(TEST_BIZ_SERIAL);
        lendApply.setExtField(new HashMap<>());

        when(lendApplyService.getByBizSerial(TEST_BIZ_SERIAL, true)).thenReturn(lendApply);

        // When: 调用方法
        LendApplyBo.EquityInfo result = equityService.getEquityNotice(TEST_BIZ_SERIAL);

        // Then: 验证结果
        assertNull(result, "结果应为空");
    }
}
