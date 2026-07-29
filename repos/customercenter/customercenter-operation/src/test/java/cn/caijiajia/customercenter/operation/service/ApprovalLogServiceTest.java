package cn.caijiajia.customercenter.operation.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.base.constants.GlobalConstants;
import cn.caijiajia.customercenter.base.po.CustomerTemplate;
import cn.caijiajia.customercenter.operation.bo.DiffBo;
import cn.caijiajia.customercenter.operation.bo.SysConfBo;
import cn.caijiajia.customercenter.operation.configuration.CustomerCenterOperationConfigs;
import cn.caijiajia.customercenter.operation.convert.CustomerTemplateConvert;
import cn.caijiajia.customercenter.operation.enums.ApprovalStatusEnum;
import cn.caijiajia.customercenter.operation.enums.ApprovalTypeEnum;
import cn.caijiajia.customercenter.operation.po.ApprovalLog;
import cn.caijiajia.customercenter.operation.repository.ApprovalLogRepository;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateQueryReq;
import cn.caijiajia.customeroperation.common.req.CustomerTemplateReq;
import cn.caijiajia.customeroperation.common.resp.base.CustomerPageInfo;
import cn.caijiajia.customeroperation.common.vo.ApprovalLogVo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.resp.flow.FlowProcessInstanceResp;
import com.github.pagehelper.PageInfo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：审批服务单元测试
 *
 * @author Claude Code
 * @date 2024/10/24
 */
public class ApprovalLogServiceTest extends BaseMockTest {

    @InjectMocks
    private ApprovalLogService approvalLogService;

    @Mock
    private ApprovalLogRepository approvalLogRepository;

    @Mock
    private CustomerTemplateService customerTemplateService;

    @Mock
    private CustomerTemplateLogService customerTemplateLogService;

    @Mock
    private CustomerTemplateConvert customerTemplateConvert;

    @Mock
    private CustomerCenterOperationConfigs configs;

    @Mock
    private ApprovalService approvalService;

    private CustomerTemplateReq templateReq;
    private ApprovalLog approvalLog;
    private CustomerTemplate customerTemplate;
    private CustomerTemplateQueryReq queryReq;

    @Before
    public void setUp() {
        // 设置 ParameterThreadLocal
        ParameterThreadLocal.setTenantCode("test-tenant");
        ParameterThreadLocal.setName("test-user");
        ParameterThreadLocal.setUid("test-uid");

        // 初始化基础测试数据
        templateReq = new CustomerTemplateReq();
        templateReq.setCode("TEST_CODE");
        templateReq.setName("测试模板");
        templateReq.setTemplateType("BASIC");

        approvalLog = new ApprovalLog();
        approvalLog.setId(1L);
        approvalLog.setApprovalNo("APPROVAL-001");
        approvalLog.setBizSerial("BIZ-001");
        approvalLog.setTenantId("test-tenant");
        approvalLog.setApprovalType(ApprovalTypeEnum.CUSTOMER_TEMPLATE.name());
        approvalLog.setCode("TEST_CODE");
        approvalLog.setTemplateType("BASIC");
        approvalLog.setApprovalStatus(ApprovalStatusEnum.PENDING.name());
        approvalLog.setOriginalConfig("{\"name\":\"旧名称\"}");
        approvalLog.setRequestConfig("{\"name\":\"新名称\"}");
        approvalLog.setCreatedBy("test-user");
        approvalLog.setCreatedUid("test-uid");
        approvalLog.setCreatedAt(new Date());
        approvalLog.setUpdatedAt(new Date());

        customerTemplate = new CustomerTemplate();
        customerTemplate.setCode("TEST_CODE");
        customerTemplate.setTemplateType("BASIC");

        queryReq = CustomerTemplateQueryReq.builder()
                .templateType("BASIC")
                .code("TEST_CODE")
                .currentPage(1)
                .pageSize(10)
                .build();
    }

    // ==================== createTemplateApprovalLog 测试（自动审批通过） ====================

    @Test
    public void testCreateTemplateApprovalLog_AutoApproval_Success() {
        // 准备测试数据
        String before = "{\"name\":\"旧名称\"}";
        when(configs.getApprovalPassConfig()).thenReturn(1);

        // 执行测试
        ApprovalLog result = approvalLogService.createTemplateApprovalLog(before, templateReq);

        // 验证结果
        verify(approvalLogRepository, times(1)).save(any(ApprovalLog.class));
        ArgumentCaptor<ApprovalLog> captor = ArgumentCaptor.forClass(ApprovalLog.class);
        verify(approvalLogRepository).save(captor.capture());
        ApprovalLog savedLog = captor.getValue();

        assertNotNull(savedLog);
        assertTrue(savedLog.getApprovalNo().startsWith("AUTO-"));
        assertEquals(templateReq.getCode(), savedLog.getCode());
        assertEquals(templateReq.getTemplateType(), savedLog.getTemplateType());
        assertEquals(ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(), savedLog.getApprovalType());
        assertEquals(ApprovalStatusEnum.PENDING.name(), savedLog.getApprovalStatus());
        assertEquals("test-user", savedLog.getCreatedBy());
        assertEquals("test-uid", savedLog.getCreatedUid());
        assertEquals("test-tenant", savedLog.getTenantId());
    }

    @Test
    public void testCreateTemplateApprovalLog_ManualApproval_Success() {
        // 准备测试数据
        String before = "{\"name\":\"旧名称\"}";
        when(configs.getApprovalPassConfig()).thenReturn(0);

        FlowProcessInstanceResp instanceResp = new FlowProcessInstanceResp();
        instanceResp.setOrderNo("BPM-ORDER-001");
        when(approvalService.submitBpm(anyString(), anyMap())).thenReturn(instanceResp);

        // 执行测试
        ApprovalLog result = approvalLogService.createTemplateApprovalLog(before, templateReq);

        // 验证结果
        verify(approvalLogRepository, times(1)).save(any(ApprovalLog.class));
        verify(approvalService, times(1)).buildBpmVariables(anyString(), anyString(), anyMap());
        verify(approvalService, times(1)).submitBpm(anyString(), anyMap());

        ArgumentCaptor<ApprovalLog> captor = ArgumentCaptor.forClass(ApprovalLog.class);
        verify(approvalLogRepository).save(captor.capture());
        ApprovalLog savedLog = captor.getValue();

        assertEquals("BPM-ORDER-001", savedLog.getApprovalNo());
        assertEquals(templateReq.getCode(), savedLog.getCode());
    }

    @Test
    public void testCreateTemplateApprovalLog_BeforeConfigNull_Success() {
        // 准备测试数据 - before 为 null
        when(configs.getApprovalPassConfig()).thenReturn(1);

        // 执行测试
        ApprovalLog result = approvalLogService.createTemplateApprovalLog(null, templateReq);

        // 验证结果
        verify(approvalLogRepository, times(1)).save(any(ApprovalLog.class));
        ArgumentCaptor<ApprovalLog> captor = ArgumentCaptor.forClass(ApprovalLog.class);
        verify(approvalLogRepository).save(captor.capture());
        ApprovalLog savedLog = captor.getValue();

        assertNull(savedLog.getOriginalConfig());
    }

    @Test
    public void testCreateTemplateApprovalLog_BeforeConfigEmpty_Success() {
        // 准备测试数据 - before 为空字符串
        when(configs.getApprovalPassConfig()).thenReturn(1);

        // 执行测试
        ApprovalLog result = approvalLogService.createTemplateApprovalLog("", templateReq);

        // 验证结果
        verify(approvalLogRepository, times(1)).save(any(ApprovalLog.class));
        ArgumentCaptor<ApprovalLog> captor = ArgumentCaptor.forClass(ApprovalLog.class);
        verify(approvalLogRepository).save(captor.capture());
        ApprovalLog savedLog = captor.getValue();

        assertEquals("", savedLog.getOriginalConfig());
    }

    // ==================== handleApprovalInfo 测试 ====================

    @Test
    public void testHandleApprovalInfo_ApprovedStatus_Success() {
        // 准备测试数据
        Condition<ApprovalLog> condition = new Condition<>(ApprovalLog.class);
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(approvalLog);

        List<DiffBo> diffBos = new ArrayList<>();
        DiffBo diffBo = new DiffBo();
        diffBo.setKey("name");
        diffBo.setName("名称");
        diffBo.setBefore("旧名称");
        diffBo.setAfter("新名称");
        diffBos.add(diffBo);
        when(approvalService.compareJSON(anyString(), anyString())).thenReturn(diffBos);

        // 执行测试
        approvalLogService.handleApprovalInfo("APPROVAL-001", ApprovalStatusEnum.APPROVED.name());

        // 验证结果
        verify(approvalLogRepository, times(1)).updateByPrimaryKey(any(ApprovalLog.class));
        verify(customerTemplateService, times(1)).updateCustomerTemplateByApprovalLog(any(ApprovalLog.class));
        verify(customerTemplateLogService, times(1)).saveCustomerTemplateLog(anyList(), any(ApprovalLog.class));

        ArgumentCaptor<ApprovalLog> captor = ArgumentCaptor.forClass(ApprovalLog.class);
        verify(approvalLogRepository).updateByPrimaryKey(captor.capture());
        ApprovalLog updatedLog = captor.getValue();
        assertEquals(ApprovalStatusEnum.APPROVED.name(), updatedLog.getApprovalStatus());
    }

    @Test
    public void testHandleApprovalInfo_RejectedStatus_Success() {
        // 准备测试数据
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(approvalLog);

        // 执行测试
        approvalLogService.handleApprovalInfo("APPROVAL-001", ApprovalStatusEnum.REJECTED.name());

        // 验证结果
        verify(approvalLogRepository, times(1)).updateByPrimaryKey(any(ApprovalLog.class));
        verify(customerTemplateService, never()).updateCustomerTemplateByApprovalLog(any(ApprovalLog.class));
        verify(customerTemplateLogService, never()).saveCustomerTemplateLog(anyList(), any(ApprovalLog.class));

        ArgumentCaptor<ApprovalLog> captor = ArgumentCaptor.forClass(ApprovalLog.class);
        verify(approvalLogRepository).updateByPrimaryKey(captor.capture());
        ApprovalLog updatedLog = captor.getValue();
        assertEquals(ApprovalStatusEnum.REJECTED.name(), updatedLog.getApprovalStatus());
    }

    @Test
    public void testHandleApprovalInfo_ApprovalNotExist_NoUpdate() {
        // 准备测试数据 - 审批记录不存在
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(null);

        // 执行测试
        approvalLogService.handleApprovalInfo("APPROVAL-NOT-EXIST", ApprovalStatusEnum.APPROVED.name());

        // 验证结果 - 不应该有任何更新操作
        verify(approvalLogRepository, never()).updateByPrimaryKey(any(ApprovalLog.class));
        verify(customerTemplateService, never()).updateCustomerTemplateByApprovalLog(any(ApprovalLog.class));
    }

    @Test
    public void testHandleApprovalInfo_NullApprovalNo_NoUpdate() {
        // 准备测试数据 - approvalNo 为 null
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(null);

        // 执行测试
        approvalLogService.handleApprovalInfo(null, ApprovalStatusEnum.APPROVED.name());

        // 验证结果
        verify(approvalLogRepository, never()).updateByPrimaryKey(any(ApprovalLog.class));
    }

    @Test
    public void testHandleApprovalInfo_EmptyDiffList_NoLogSave() {
        // 准备测试数据 - diff 列表为空
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(approvalLog);
        when(approvalService.compareJSON(anyString(), anyString())).thenReturn(new ArrayList<>());

        // 执行测试
        approvalLogService.handleApprovalInfo("APPROVAL-001", ApprovalStatusEnum.APPROVED.name());

        // 验证结果 - 不应该调用 saveCustomerTemplateLog
        verify(approvalLogRepository, times(1)).updateByPrimaryKey(any(ApprovalLog.class));
        verify(customerTemplateService, never()).updateCustomerTemplateByApprovalLog(any(ApprovalLog.class));
        verify(customerTemplateLogService, never()).saveCustomerTemplateLog(anyList(), any(ApprovalLog.class));
    }

    @Test
    public void testHandleApprovalInfo_NullDiffList_NoLogSave() {
        // 准备测试数据 - diff 列表为 null
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(approvalLog);
        when(approvalService.compareJSON(anyString(), anyString())).thenReturn(null);

        // 执行测试
        approvalLogService.handleApprovalInfo("APPROVAL-001", ApprovalStatusEnum.APPROVED.name());

        // 验证结果
        verify(approvalLogRepository, times(1)).updateByPrimaryKey(any(ApprovalLog.class));
        verify(customerTemplateService, never()).updateCustomerTemplateByApprovalLog(any(ApprovalLog.class));
    }

    @Test
    public void testHandleApprovalInfo_PendingStatus_NoUpdate() {
        // 准备测试数据 - 状态为 PENDING（不处理）
        when(approvalLogRepository.findOne(any(Condition.class))).thenReturn(approvalLog);

        // 执行测试
        approvalLogService.handleApprovalInfo("APPROVAL-001", ApprovalStatusEnum.PENDING.name());

        // 验证结果 - PENDING 状态不做任何更新
        verify(approvalLogRepository, never()).updateByPrimaryKey(any(ApprovalLog.class));
    }

    // ==================== queryApprovalLogs 测试 ====================

    @Test
    public void testQueryApprovalLogs_Success() {
        // 准备测试数据
        List<ApprovalLog> approvalLogs = Arrays.asList(approvalLog);
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(approvalLogs);

        Map<String, SysConfBo> systemHostConfigs = new HashMap<>();
        SysConfBo sysConfBo = new SysConfBo();
        sysConfBo.setHost("http://test.com");
        systemHostConfigs.put("test-tenant", sysConfBo);
        when(configs.getSystemHostConfigs()).thenReturn(systemHostConfigs);

        List<ApprovalLogVo> voList = new ArrayList<>();
        ApprovalLogVo vo = new ApprovalLogVo();
        vo.setApprovalNo("APPROVAL-001");
        voList.add(vo);
        when(customerTemplateConvert.convertApprovalLogVoList(anyList(), any(SysConfBo.class)))
                .thenReturn(voList);

        // 执行测试（注意：PageHelper.startPage 是静态方法，这里测试不会真正分页）
        CustomerPageInfo<ApprovalLogVo> result = approvalLogService.queryApprovalLogs(queryReq);

        // 验证结果
        assertNotNull(result);
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
        verify(customerTemplateConvert, times(1)).convertApprovalLogVoList(anyList(), any(SysConfBo.class));
    }

    @Test
    public void testQueryApprovalLogs_EmptyResult_Success() {
        // 准备测试数据 - 空结果
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(new ArrayList<>());

        Map<String, SysConfBo> systemHostConfigs = new HashMap<>();
        SysConfBo sysConfBo = new SysConfBo();
        systemHostConfigs.put("test-tenant", sysConfBo);
        when(configs.getSystemHostConfigs()).thenReturn(systemHostConfigs);

        when(customerTemplateConvert.convertApprovalLogVoList(anyList(), any(SysConfBo.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试
        CustomerPageInfo<ApprovalLogVo> result = approvalLogService.queryApprovalLogs(queryReq);

        // 验证结果
        assertNotNull(result);
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    @Test
    public void testQueryApprovalLogs_WithAllQueryParams_Success() {
        // 准备测试数据 - 包含所有查询参数
        CustomerTemplateQueryReq fullQueryReq = CustomerTemplateQueryReq.builder()
                .templateType("BASIC")
                .code("TEST_CODE")
                .startTime(new Date(System.currentTimeMillis() - 86400000)) // 1天前
                .endTime(new Date())
                .currentPage(1)
                .pageSize(20)
                .build();

        List<ApprovalLog> approvalLogs = Arrays.asList(approvalLog);
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(approvalLogs);

        Map<String, SysConfBo> systemHostConfigs = new HashMap<>();
        SysConfBo sysConfBo = new SysConfBo();
        systemHostConfigs.put("test-tenant", sysConfBo);
        when(configs.getSystemHostConfigs()).thenReturn(systemHostConfigs);

        when(customerTemplateConvert.convertApprovalLogVoList(anyList(), any(SysConfBo.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试
        CustomerPageInfo<ApprovalLogVo> result = approvalLogService.queryApprovalLogs(fullQueryReq);

        // 验证结果
        assertNotNull(result);
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    @Test
    public void testQueryApprovalLogs_WithNullQueryParams_Success() {
        // 准备测试数据 - 查询参数为 null
        CustomerTemplateQueryReq nullParamReq = CustomerTemplateQueryReq.builder()
                .templateType(null)
                .code(null)
                .startTime(null)
                .endTime(null)
                .currentPage(1)
                .pageSize(10)
                .build();

        List<ApprovalLog> approvalLogs = Arrays.asList(approvalLog);
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(approvalLogs);

        Map<String, SysConfBo> systemHostConfigs = new HashMap<>();
        SysConfBo sysConfBo = new SysConfBo();
        systemHostConfigs.put("test-tenant", sysConfBo);
        when(configs.getSystemHostConfigs()).thenReturn(systemHostConfigs);

        when(customerTemplateConvert.convertApprovalLogVoList(anyList(), any(SysConfBo.class)))
                .thenReturn(new ArrayList<>());

        // 执行测试
        CustomerPageInfo<ApprovalLogVo> result = approvalLogService.queryApprovalLogs(nullParamReq);

        // 验证结果
        assertNotNull(result);
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    // ==================== getApprovalLogs 测试 ====================

    @Test
    public void testGetApprovalLogs_WithApprovalStatus_Success() {
        // 准备测试数据
        List<ApprovalLog> approvalLogs = Arrays.asList(approvalLog);
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(approvalLogs);

        // 执行测试
        List<ApprovalLog> result = approvalLogService.getApprovalLogs(
                customerTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(),
                ApprovalStatusEnum.PENDING.name()
        );

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    @Test
    public void testGetApprovalLogs_WithoutApprovalStatus_Success() {
        // 准备测试数据 - approvalStatus 为 null
        List<ApprovalLog> approvalLogs = Arrays.asList(approvalLog);
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(approvalLogs);

        // 执行测试
        List<ApprovalLog> result = approvalLogService.getApprovalLogs(
                customerTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(),
                null
        );

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    @Test
    public void testGetApprovalLogs_EmptyResult_Success() {
        // 准备测试数据 - 空结果
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(new ArrayList<>());

        // 执行测试
        List<ApprovalLog> result = approvalLogService.getApprovalLogs(
                customerTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(),
                ApprovalStatusEnum.PENDING.name()
        );

        // 验证结果
        assertNotNull(result);
        assertEquals(0, result.size());
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    @Test
    public void testGetApprovalLogs_NullCustomerTemplate_Success() {
        // 准备测试数据 - customerTemplate 为 null（测试边界场景）
        CustomerTemplate nullTemplate = new CustomerTemplate();
        nullTemplate.setCode(null);
        nullTemplate.setTemplateType(null);

        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(new ArrayList<>());

        // 执行测试
        List<ApprovalLog> result = approvalLogService.getApprovalLogs(
                nullTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(),
                null
        );

        // 验证结果
        assertNotNull(result);
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    @Test
    public void testGetApprovalLogs_MultipleResults_Success() {
        // 准备测试数据 - 多条记录
        ApprovalLog log2 = new ApprovalLog();
        log2.setId(2L);
        log2.setApprovalNo("APPROVAL-002");
        log2.setCode("TEST_CODE");

        List<ApprovalLog> approvalLogs = Arrays.asList(approvalLog, log2);
        when(approvalLogRepository.getApprovalLogs(any(Condition.class))).thenReturn(approvalLogs);

        // 执行测试
        List<ApprovalLog> result = approvalLogService.getApprovalLogs(
                customerTemplate,
                ApprovalTypeEnum.CUSTOMER_TEMPLATE.name(),
                ApprovalStatusEnum.APPROVED.name()
        );

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(approvalLogRepository, times(1)).getApprovalLogs(any(Condition.class));
    }

    // ==================== Private 方法间接测试说明 ====================
    /**
     * Private 方法测试覆盖说明：
     *
     * 1. buildApprovalLog 方法通过以下测试间接覆盖：
     *    - testCreateTemplateApprovalLog_AutoApproval_Success (自动审批分支)
     *    - testCreateTemplateApprovalLog_ManualApproval_Success (手动审批分支)
     *    - testCreateTemplateApprovalLog_BeforeConfigNull_Success (before为null分支)
     *    - testCreateTemplateApprovalLog_BeforeConfigEmpty_Success (before为空分支)
     *
     * 2. handleApprovalSuccess 方法通过以下测试间接覆盖：
     *    - testHandleApprovalInfo_ApprovedStatus_Success (正常审批通过分支)
     *    - testHandleApprovalInfo_EmptyDiffList_NoLogSave (diff列表为空分支)
     *    - testHandleApprovalInfo_NullDiffList_NoLogSave (diff列表为null分支)
     *
     * 3. buildApprovalLogCondition 方法通过以下测试间接覆盖：
     *    - testQueryApprovalLogs_WithAllQueryParams_Success (所有参数分支)
     *    - testQueryApprovalLogs_WithNullQueryParams_Success (参数为null分支)
     *    - testGetApprovalLogs_WithApprovalStatus_Success (有状态参数)
     *    - testGetApprovalLogs_WithoutApprovalStatus_Success (无状态参数)
     */
}
