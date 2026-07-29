package cn.caijiajia.customercenter.operation.service;

import base.BaseMockTest;
import cn.caijiajia.confplus.starter.global.ConfVersionType;
import cn.caijiajia.customercenter.base.constants.BaseRedisKeyConstants;
import cn.caijiajia.customercenter.base.po.SystemConfig;
import cn.caijiajia.customercenter.base.repository.SystemConfigRepository;
import cn.caijiajia.customercenter.base.service.ConfPlusService;
import cn.caijiajia.customercenter.base.service.RedisOperationHelper;
import cn.caijiajia.customercenter.operation.enums.*;
import cn.caijiajia.customeroperation.common.enums.CodeEnum;
import cn.caijiajia.customeroperation.common.enums.TemplateTypeEnum;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.req.SystemConfigReq;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SystemConfigService 单元测试类
 *
 * 测试覆盖：
 * - 10 个 public 方法：
 *   1. getSystemConfigReq
 *   2. saveSystemConfig
 *   3. pushSystemConfig
 *   4. getSystemEnum
 *   5. getSystemConfig
 *   6. disableAllSystemConfig
 *   7. checkEnumData
 *   8. shouldEnumUpdate (protected)
 *   9. buildUpdateSystemConfigPo (protected)
 *   10. buildAddSystemConfig (protected)
 *   11. buildSystemEnums (private)
 *
 * @author Claude
 * @date 2025-10-24
 */
public class SystemConfigServiceTest extends BaseMockTest {

    @InjectMocks
    private SystemConfigService systemConfigService;

    @Mock
    private RedisOperationHelper redisOperationHelper;

    @Mock
    private SystemConfigRepository systemConfigRepository;

    @Mock
    private ConfPlusService confPlusService;

    private String testTemplateType;
    private String testTemplateCode;
    private String testOperator;
    private List<SystemConfig> mockSystemConfigs;
    private CustomerTemplateReq mockTemplateReq;

    @Before
    public void setUp() {
        testTemplateType = "CUSTOMER_INFO";
        testTemplateCode = "INCOME_LEVEL";
        testOperator = "test-operator";

        // 设置 ThreadLocal
        ParameterThreadLocal.setUid(testOperator);
        ParameterThreadLocal.setTenantCode("test-tenant");

        // 准备测试数据
        mockSystemConfigs = new ArrayList<>();
        SystemConfig config1 = SystemConfig.builder()
                .id(1L)
                .key("KEY_001")
                .name("配置项1")
                .templateType(testTemplateType)
                .templateCode(testTemplateCode)
                .enable(true)
                .build();
        SystemConfig config2 = SystemConfig.builder()
                .id(2L)
                .key("KEY_002")
                .name("配置项2")
                .templateType(testTemplateType)
                .templateCode(testTemplateCode)
                .enable(false)
                .build();
        mockSystemConfigs.add(config1);
        mockSystemConfigs.add(config2);

        // 准备请求对象
        mockTemplateReq = new CustomerTemplateReq();
        mockTemplateReq.setTemplateType(testTemplateType);
        mockTemplateReq.setCode(testTemplateCode);
    }

    // ==================== getSystemConfigReq 测试 (4个测试) ====================

    @Test
    public void testGetSystemConfigReq_NormalData_Success() {
        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);

        List<SystemConfigReq> result = systemConfigService.getSystemConfigReq(testTemplateType, testTemplateCode);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("KEY_001", result.get(0).getKey());
        assertEquals("配置项1", result.get(0).getName());
        verify(systemConfigRepository, times(1)).getSystemConfig(testTemplateType, testTemplateCode);
    }

    @Test
    public void testGetSystemConfigReq_NullData_ReturnEmptyList() {
        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(null);

        List<SystemConfigReq> result = systemConfigService.getSystemConfigReq(testTemplateType, testTemplateCode);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetSystemConfigReq_EmptyList_ReturnEmptyList() {
        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());

        List<SystemConfigReq> result = systemConfigService.getSystemConfigReq(testTemplateType, testTemplateCode);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    public void testGetSystemConfigReq_OnlyDisabled_ReturnEmptyList() {
        List<SystemConfig> disabledConfigs = new ArrayList<>();
        disabledConfigs.add(mockSystemConfigs.get(1)); // 只包含禁用的配置
        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(disabledConfigs);

        List<SystemConfigReq> result = systemConfigService.getSystemConfigReq(testTemplateType, testTemplateCode);

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ==================== saveSystemConfig 测试 (8个测试) ====================

    @Test
    public void testSaveSystemConfig_AddNewConfig_Success() {
        List<SystemConfigReq> newReqs = new ArrayList<>();
        SystemConfigReq newReq = new SystemConfigReq();
        newReq.setKey("KEY_003");
        newReq.setName("新配置项");
        newReqs.add(newReq);
        mockTemplateReq.setEnumDatas(newReqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        verify(redisOperationHelper, times(1)).delete(BaseRedisKeyConstants.CUSTOMER_TEMPLATE);
        verify(systemConfigRepository, times(1)).saveAllByHints(anyList(), any(Hints.class));
    }

    @Test
    public void testSaveSystemConfig_DisableExistingConfig_Success() {
        mockTemplateReq.setEnumDatas(new ArrayList<>()); // 空列表，会禁用所有现有配置

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        verify(systemConfigRepository, times(1)).updateBatchByPrimaryKeyHints(anyList(), any(Hints.class));
    }

    @Test
    public void testSaveSystemConfig_EnableDisabledConfig_Success() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY_002"); // 这个配置在 setUp 中是禁用的
        req.setName("配置项2");
        reqs.add(req);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        verify(systemConfigRepository, times(1)).updateBatchByPrimaryKeyHints(anyList(), any(Hints.class));
    }

    @Test
    public void testSaveSystemConfig_NullOperator_UseThreadLocal() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY_NEW");
        req.setName("新配置");
        reqs.add(req);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, null);

        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).saveAllByHints(captor.capture(), any(Hints.class));

        List<SystemConfig> savedConfigs = captor.getValue();
        assertEquals(testOperator, savedConfigs.get(0).getCreatedBy());
    }

    @Test
    public void testSaveSystemConfig_NullEnumDatas_Success() {
        mockTemplateReq.setEnumDatas(null);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        verify(systemConfigRepository, times(1)).updateBatchByPrimaryKeyHints(anyList(), any(Hints.class));
    }

    @Test
    public void testSaveSystemConfig_MixedOperations_Success() {
        // 准备混合操作：新增、启用、禁用
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req1 = new SystemConfigReq();
        req1.setKey("KEY_001"); // 已存在且已启用
        req1.setName("配置项1");
        SystemConfigReq req2 = new SystemConfigReq();
        req2.setKey("KEY_002"); // 已存在但被禁用，需要启用
        req2.setName("配置项2");
        SystemConfigReq req3 = new SystemConfigReq();
        req3.setKey("KEY_NEW"); // 新配置
        req3.setName("新配置");
        reqs.add(req1);
        reqs.add(req2);
        reqs.add(req3);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        verify(systemConfigRepository, times(1)).updateBatchByPrimaryKeyHints(anyList(), any(Hints.class));
        verify(systemConfigRepository, times(1)).saveAllByHints(anyList(), any(Hints.class));
    }

    @Test
    public void testSaveSystemConfig_VerifyRedisDelete_Success() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY_NEW");
        req.setName("新配置");
        reqs.add(req);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        verify(redisOperationHelper, times(1)).delete(BaseRedisKeyConstants.CUSTOMER_TEMPLATE);
    }

    @Test
    public void testSaveSystemConfig_VerifyPushConfig_Success() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY_NEW");
        req.setName("新配置");
        reqs.add(req);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        // pushSystemConfig 会被调用
        verify(systemConfigRepository, times(1)).getAllEnableSystemConfig();
    }

    // ==================== pushSystemConfig 测试 (4个测试) ====================

    @Test
    public void testPushSystemConfig_NormalData_Success() {
        List<SystemConfig> enabledConfigs = new ArrayList<>();
        SystemConfig config = SystemConfig.builder()
                .id(1L)
                .templateCode("TYPE1")
                .key("KEY1")
                .name("名称1")
                .build();
        enabledConfigs.add(config);

        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(enabledConfigs);

        systemConfigService.pushSystemConfig();

        verify(systemConfigRepository, times(1)).getAllEnableSystemConfig();
        verify(confPlusService, times(1)).sendConfig(eq("customer_enum_config"), anyMap(), eq(ConfVersionType.MAP));
    }

    @Test
    public void testPushSystemConfig_NullData_NoSend() {
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(null);

        systemConfigService.pushSystemConfig();

        verify(systemConfigRepository, times(1)).getAllEnableSystemConfig();
        verify(confPlusService, never()).sendConfig(anyString(), anyMap(), any());
    }

    @Test
    public void testPushSystemConfig_EmptyList_NoSend() {
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.pushSystemConfig();

        verify(confPlusService, never()).sendConfig(anyString(), anyMap(), any());
    }

    @Test
    public void testPushSystemConfig_ExceptionOccurred_NoThrow() {
        when(systemConfigRepository.getAllEnableSystemConfig()).thenThrow(new RuntimeException("Test exception"));

        // 不应该抛出异常
        systemConfigService.pushSystemConfig();

        verify(systemConfigRepository, times(1)).getAllEnableSystemConfig();
    }

    // ==================== getSystemEnum 测试 (2个测试) ====================

    @Test
    public void testGetSystemEnum_Success() {
        Map<String, List<SystemConfig>> result = systemConfigService.getSystemEnum();

        assertNotNull(result);
        assertTrue(result.containsKey("sensitiveDataLevel"));
        assertTrue(result.containsKey("dataLevel"));
        assertTrue(result.containsKey("templateType"));
        assertTrue(result.containsKey("approvalStatus"));
        assertTrue(result.containsKey("changeType"));
        assertTrue(result.containsKey("reportType"));

        // 验证枚举数量
        assertEquals(SensitiveDataLevelEnum.values().length, result.get("sensitiveDataLevel").size());
        assertEquals(DataLevelEnum.values().length, result.get("dataLevel").size());
    }

    @Test
    public void testGetSystemEnum_AllEnumsHaveKeyAndName() {
        Map<String, List<SystemConfig>> result = systemConfigService.getSystemEnum();

        for (Map.Entry<String, List<SystemConfig>> entry : result.entrySet()) {
            for (SystemConfig config : entry.getValue()) {
                assertNotNull(config.getKey());
                assertNotNull(config.getName());
            }
        }
    }

    // ==================== getSystemConfig 测试 (3个测试) ====================

    @Test
    public void testGetSystemConfig_Success() {
        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);

        List<SystemConfig> result = systemConfigService.getSystemConfig(testTemplateType, testTemplateCode);

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(systemConfigRepository, times(1)).getSystemConfig(testTemplateType, testTemplateCode);
    }

    @Test
    public void testGetSystemConfig_NullTemplateType_Success() {
        when(systemConfigRepository.getSystemConfig(null, testTemplateCode))
                .thenReturn(new ArrayList<>());

        List<SystemConfig> result = systemConfigService.getSystemConfig(null, testTemplateCode);

        assertNotNull(result);
        verify(systemConfigRepository, times(1)).getSystemConfig(null, testTemplateCode);
    }

    @Test
    public void testGetSystemConfig_NullTemplateCode_Success() {
        when(systemConfigRepository.getSystemConfig(testTemplateType, null))
                .thenReturn(new ArrayList<>());

        List<SystemConfig> result = systemConfigService.getSystemConfig(testTemplateType, null);

        assertNotNull(result);
        verify(systemConfigRepository, times(1)).getSystemConfig(testTemplateType, null);
    }

    // ==================== disableAllSystemConfig 测试 (3个测试) ====================

    @Test
    public void testDisableAllSystemConfig_Success() {
        String createdUid = "test-uid";

        systemConfigService.disableAllSystemConfig(mockTemplateReq, createdUid);

        verify(redisOperationHelper, times(1)).delete(BaseRedisKeyConstants.CUSTOMER_TEMPLATE);
        verify(systemConfigRepository, times(1)).disableAllSystemConfig(mockTemplateReq, createdUid);
    }

    @Test
    public void testDisableAllSystemConfig_NullUid_Success() {
        systemConfigService.disableAllSystemConfig(mockTemplateReq, null);

        verify(systemConfigRepository, times(1)).disableAllSystemConfig(mockTemplateReq, null);
    }

    @Test
    public void testDisableAllSystemConfig_NullReq_Success() {
        systemConfigService.disableAllSystemConfig(null, testOperator);

        verify(systemConfigRepository, times(1)).disableAllSystemConfig(null, testOperator);
    }

    // ==================== checkEnumData 测试 (7个测试) ====================

    @Test
    public void testCheckEnumData_NormalData_Success() {
        List<SystemConfigReq> enumDatas = new ArrayList<>();
        SystemConfigReq req1 = new SystemConfigReq();
        req1.setKey("KEY1");
        req1.setName("名称1");
        SystemConfigReq req2 = new SystemConfigReq();
        req2.setKey("KEY2");
        req2.setName("名称2");
        enumDatas.add(req1);
        enumDatas.add(req2);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());

        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, enumDatas);

        verify(systemConfigRepository, times(1)).getSystemConfig(testTemplateType, testTemplateCode);
    }

    @Test
    public void testCheckEnumData_NullData_NoCheck() {
        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, null);

        verify(systemConfigRepository, never()).getSystemConfig(anyString(), anyString());
    }

    @Test
    public void testCheckEnumData_EmptyList_NoCheck() {
        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, new ArrayList<>());

        verify(systemConfigRepository, never()).getSystemConfig(anyString(), anyString());
    }

    @Test(expected = CjjClientException.class)
    public void testCheckEnumData_DuplicateKey_ThrowException() {
        List<SystemConfigReq> enumDatas = new ArrayList<>();
        SystemConfigReq req1 = new SystemConfigReq();
        req1.setKey("KEY1");
        req1.setName("名称1");
        SystemConfigReq req2 = new SystemConfigReq();
        req2.setKey("KEY1"); // 重复的 key
        req2.setName("名称2");
        enumDatas.add(req1);
        enumDatas.add(req2);

        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, enumDatas);
    }

    @Test(expected = CjjClientException.class)
    public void testCheckEnumData_DuplicateName_ThrowException() {
        List<SystemConfigReq> enumDatas = new ArrayList<>();
        SystemConfigReq req1 = new SystemConfigReq();
        req1.setKey("KEY1");
        req1.setName("名称1");
        SystemConfigReq req2 = new SystemConfigReq();
        req2.setKey("KEY2");
        req2.setName("名称1"); // 重复的 name
        enumDatas.add(req1);
        enumDatas.add(req2);

        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, enumDatas);
    }

    @Test(expected = CjjClientException.class)
    public void testCheckEnumData_ConflictWithHistory_ThrowException() {
        // 准备历史数据
        List<SystemConfig> historyConfigs = new ArrayList<>();
        SystemConfig historyConfig = SystemConfig.builder()
                .key("KEY1")
                .name("历史名称")
                .enable(true)
                .build();
        historyConfigs.add(historyConfig);

        // 准备新数据，key 相同但 name 不同
        List<SystemConfigReq> enumDatas = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY1");
        req.setName("新名称"); // 与历史不一致
        enumDatas.add(req);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(historyConfigs);

        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, enumDatas);
    }

    @Test
    public void testCheckEnumData_ConsistentWithHistory_Success() {
        // 准备历史数据
        List<SystemConfig> historyConfigs = new ArrayList<>();
        SystemConfig historyConfig = SystemConfig.builder()
                .key("KEY1")
                .name("名称1")
                .enable(true)
                .build();
        historyConfigs.add(historyConfig);

        // 准备新数据，key 和 name 都一致
        List<SystemConfigReq> enumDatas = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY1");
        req.setName("名称1");
        enumDatas.add(req);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(historyConfigs);

        systemConfigService.checkEnumData(testTemplateCode, testTemplateType, enumDatas);

        verify(systemConfigRepository, times(1)).getSystemConfig(testTemplateType, testTemplateCode);
    }

    // ==================== shouldEnumUpdate (protected方法) 通过 saveSystemConfig 间接测试 (3个测试) ====================

    @Test
    public void testShouldEnumUpdate_EnabledConfig_NoUpdate() {
        // 通过验证 updateBatchByPrimaryKeyHints 的调用内容来间接测试
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY_001");
        req.setName("配置项1");
        reqs.add(req);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        // KEY_001 已启用，不应该有更新操作（只有禁用或启用操作才会更新）
        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).updateBatchByPrimaryKeyHints(captor.capture(), any(Hints.class));

        // 只有 KEY_002 不在请求列表中，会被禁用
        List<SystemConfig> updatedConfigs = captor.getValue();
        assertEquals(1, updatedConfigs.size());
        assertFalse(updatedConfigs.get(0).getEnable());
    }

    @Test
    public void testShouldEnumUpdate_NullReqList_AllDisabled() {
        mockTemplateReq.setEnumDatas(null);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        // 所有现有配置都应该被禁用
        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).updateBatchByPrimaryKeyHints(captor.capture(), any(Hints.class));

        List<SystemConfig> updatedConfigs = captor.getValue();
        assertEquals(2, updatedConfigs.size());
        for (SystemConfig config : updatedConfigs) {
            assertFalse(config.getEnable());
        }
    }

    @Test
    public void testShouldEnumUpdate_EmptyExistingConfig_NoUpdate() {
        // shouldEnumUpdate 的参数检查分支
        // 通过不触发任何更新操作来验证空列表检查
        mockTemplateReq.setEnumDatas(new ArrayList<>());

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>()); // 返回空列表而不是 null
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        // 空列表不应该触发 updateBatchByPrimaryKeyHints（没有配置需要禁用）
        verify(systemConfigRepository, never()).updateBatchByPrimaryKeyHints(anyList(), any(Hints.class));
        verify(systemConfigRepository, never()).saveAllByHints(anyList(), any(Hints.class));
    }

    // ==================== buildUpdateSystemConfigPo (protected方法) 通过 saveSystemConfig 间接测试 (2个测试) ====================

    @Test
    public void testBuildUpdateSystemConfigPo_DisableList_Success() {
        mockTemplateReq.setEnumDatas(new ArrayList<>()); // 空列表会禁用所有配置

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).updateBatchByPrimaryKeyHints(captor.capture(), any(Hints.class));

        List<SystemConfig> updatedConfigs = captor.getValue();
        for (SystemConfig config : updatedConfigs) {
            assertFalse(config.getEnable());
            assertEquals(testOperator, config.getUpdatedBy());
            assertNotNull(config.getUpdatedAt());
        }
    }

    @Test
    public void testBuildUpdateSystemConfigPo_EnableList_Success() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req = new SystemConfigReq();
        req.setKey("KEY_002"); // 禁用的配置，需要启用
        req.setName("配置项2");
        reqs.add(req);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(mockSystemConfigs);
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).updateBatchByPrimaryKeyHints(captor.capture(), any(Hints.class));

        List<SystemConfig> updatedConfigs = captor.getValue();
        // 应该包含：禁用 KEY_001 和启用 KEY_002
        assertEquals(2, updatedConfigs.size());

        // 验证至少有一个被启用
        boolean hasEnabled = updatedConfigs.stream().anyMatch(SystemConfig::getEnable);
        assertTrue(hasEnabled);
    }

    // ==================== buildAddSystemConfig (protected方法) 通过 saveSystemConfig 间接测试 (2个测试) ====================

    @Test
    public void testBuildAddSystemConfig_NewConfig_Success() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq newReq = new SystemConfigReq();
        newReq.setKey("KEY_NEW");
        newReq.setName("新配置");
        reqs.add(newReq);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).saveAllByHints(captor.capture(), any(Hints.class));

        List<SystemConfig> newConfigs = captor.getValue();
        assertEquals(1, newConfigs.size());
        assertEquals("KEY_NEW", newConfigs.get(0).getKey());
        assertEquals("新配置", newConfigs.get(0).getName());
        assertEquals(testTemplateType, newConfigs.get(0).getTemplateType());
        assertEquals(testTemplateCode, newConfigs.get(0).getTemplateCode());
        assertTrue(newConfigs.get(0).getEnable());
        assertEquals(testOperator, newConfigs.get(0).getCreatedBy());
        assertEquals(testOperator, newConfigs.get(0).getUpdatedBy());
        assertNotNull(newConfigs.get(0).getCreatedAt());
        assertNotNull(newConfigs.get(0).getUpdatedAt());
    }

    @Test
    public void testBuildAddSystemConfig_MultipleNewConfigs_Success() {
        List<SystemConfigReq> reqs = new ArrayList<>();
        SystemConfigReq req1 = new SystemConfigReq();
        req1.setKey("KEY_NEW1");
        req1.setName("新配置1");
        SystemConfigReq req2 = new SystemConfigReq();
        req2.setKey("KEY_NEW2");
        req2.setName("新配置2");
        reqs.add(req1);
        reqs.add(req2);
        mockTemplateReq.setEnumDatas(reqs);

        when(systemConfigRepository.getSystemConfig(testTemplateType, testTemplateCode))
                .thenReturn(new ArrayList<>());
        when(systemConfigRepository.getAllEnableSystemConfig()).thenReturn(new ArrayList<>());

        systemConfigService.saveSystemConfig(mockTemplateReq, testOperator);

        ArgumentCaptor<List<SystemConfig>> captor = ArgumentCaptor.forClass(List.class);
        verify(systemConfigRepository).saveAllByHints(captor.capture(), any(Hints.class));

        List<SystemConfig> newConfigs = captor.getValue();
        assertEquals(2, newConfigs.size());
        assertTrue(newConfigs.stream().allMatch(SystemConfig::getEnable));
    }

    // ==================== buildSystemEnums (private方法) 通过 getSystemEnum 间接测试 (1个测试) ====================

    @Test
    public void testBuildSystemEnums_VerifyKeyAndName() {
        // 通过 getSystemEnum 间接测试 buildSystemEnums 方法
        Map<String, List<SystemConfig>> result = systemConfigService.getSystemEnum();

        // 验证所有枚举配置都有 key 和 name
        for (Map.Entry<String, List<SystemConfig>> entry : result.entrySet()) {
            for (SystemConfig config : entry.getValue()) {
                assertNotNull("Key should not be null", config.getKey());
                assertNotNull("Name should not be null", config.getName());
                assertFalse("Key should not be empty", config.getKey().isEmpty());
                assertFalse("Name should not be empty", config.getName().isEmpty());
            }
        }
    }
}
