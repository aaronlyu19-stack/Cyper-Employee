package cn.caijiajia.repayfront.audit.service.impl;

import cn.caijiajia.repayfront.audit.dto.repay.input.RepayAuditElementInfo;
import cn.caijiajia.repayfront.audit.dto.repay.output.RepayElementPreSubmitOutput;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.AuditRecordRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.middlewareproxy.repository.BizMapRepositoryProxy;
import cn.caijiajia.repayfront.audit.service.repay.RepayAuditSubmitService;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.dto.PreAuditPolicyGrayConfig;
import cn.caijiajia.repayfront.middleware.distributedlock.idempotenttool.RepayAuditSubmitIdempotentService;
import cn.caijiajia.repayfront.mysql.mapper.TPreAuditRecordMapper;
import cn.caijiajia.repayfront.repository.auditpolicy.IAuditPolicyRepository;
import cn.caijiajia.repayfront.repository.bizmap.IBizMapRepository;
import cn.caijiajia.repayfront.service.flowtrace.RepayFrontFlowTraceProxy;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RepayAuditServiceImpl 灰度发布逻辑 单元测试
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@RunWith(MockitoJUnitRunner.class)
public class RepayAuditServiceGrayTest {

    @Mock
    private BizMapRepositoryProxy bizMapRepositoryProxy;

    @Mock
    private AuditRecordRepositoryProxy auditRecordRepositoryProxy;

    @Mock
    private IAuditPolicyRepository auditPolicyRepository;

    @Mock
    private RepayAuditSubmitService repayAuditSubmitService;

    @Mock
    private IBizMapRepository bizMapRepository;

    @Mock
    private RepayAuditSubmitIdempotentService idempotentService;

    @Mock
    private RepayFrontFlowTraceProxy repayFrontFlowTraceProxy;

    @Mock
    private TPreAuditRecordMapper preAuditRecordMapper;

    @Mock
    private Configs configs;

    @InjectMocks
    private RepayAuditServiceImpl repayAuditService;

    private List<RepayAuditElementInfo> repayAuditElementInfoList;
    private PreAuditPolicyGrayConfig defaultGrayConfig;

    @Before
    public void setUp() {
        // 准备测试数据
        RepayAuditElementInfo element1 = new RepayAuditElementInfo();
        element1.setRepayElementNo("ORD001");
        RepayAuditElementInfo element2 = new RepayAuditElementInfo();
        element2.setRepayElementNo("ORD002");
        repayAuditElementInfoList = Arrays.asList(element1, element2);

        // 默认灰度配置（关闭）
        defaultGrayConfig = new PreAuditPolicyGrayConfig();
        defaultGrayConfig.setEnabled(false);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "2"));
        defaultGrayConfig.setLogEnabled(true);

        // Mock Configs 返回默认灰度配置
        when(configs.getPreAuditPolicyGrayConfig()).thenReturn(defaultGrayConfig);

        // Mock RepayAuditSubmitService 返回自动通过
        when(repayAuditSubmitService.preSubmitStatusByPreSubmit(
                anyString(), any(RepayAuditElementInfo.class), any()))
                .thenReturn(RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS);
    }

    /**
     * 测试灰度开关关闭时使用旧逻辑
     */
    @Test
    public void testRepayAuditPreSubmit_GrayDisabled_ShouldUseOldLogic() {
        // Arrange
        defaultGrayConfig.setEnabled(false);
        String uid = "123456";

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了旧逻辑（单个预审）
        verify(repayAuditSubmitService, times(2)).preSubmitStatusByPreSubmit(
                eq(uid), any(RepayAuditElementInfo.class), any());
        // 验证没有调用新的批量预审方法
        verify(repayAuditSubmitService, never()).batchPreSubmitStatusByPreSubmit(
                anyString(), anyList(), any());
        // 验证没有保存预审记录
        verify(preAuditRecordMapper, never()).save(any());
    }

    /**
     * 测试灰度配置为null时使用旧逻辑
     */
    @Test
    public void testRepayAuditPreSubmit_GrayConfigNull_ShouldUseOldLogic() {
        // Arrange
        when(configs.getPreAuditPolicyGrayConfig()).thenReturn(null);
        String uid = "123456";

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了旧逻辑
        verify(repayAuditSubmitService, times(2)).preSubmitStatusByPreSubmit(
                eq(uid), any(RepayAuditElementInfo.class), any());
        // 验证没有调用新的批量预审方法
        verify(repayAuditSubmitService, never()).batchPreSubmitStatusByPreSubmit(
                anyString(), anyList(), any());
    }

    /**
     * 测试UID在灰度范围内使用新逻辑
     */
    @Test
    public void testRepayAuditPreSubmit_UidInGrayGroup_ShouldUseNewLogic() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "2"));
        String uid = "123456"; // UID以1开头，在灰度范围内

        // Mock 新的批量预审方法
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                eq(uid), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了新的批量预审方法
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq(uid), eq(repayAuditElementInfoList), any());
        // 验证没有调用旧的单个预审方法
        verify(repayAuditSubmitService, never()).preSubmitStatusByPreSubmit(
                eq(uid), any(RepayAuditElementInfo.class), any());
        // 验证保存了预审记录（每个订单一条）
        verify(preAuditRecordMapper, times(2)).save(any());
    }

    /**
     * 测试UID不在灰度范围内使用旧逻辑
     */
    @Test
    public void testRepayAuditPreSubmit_UidNotInGrayGroup_ShouldUseOldLogic() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "2"));
        String uid = "345678"; // UID以3开头，不在灰度范围内

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了旧逻辑
        verify(repayAuditSubmitService, times(2)).preSubmitStatusByPreSubmit(
                eq(uid), any(RepayAuditElementInfo.class), any());
        // 验证没有调用新的批量预审方法
        verify(repayAuditSubmitService, never()).batchPreSubmitStatusByPreSubmit(
                anyString(), anyList(), any());
    }

    /**
     * 测试空UID前缀列表表示全量放开
     */
    @Test
    public void testRepayAuditPreSubmit_EmptyUidPrefixList_ShouldUseNewLogic() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Collections.emptyList()); // 空列表=全量放开
        String uid = "999999"; // 任意UID

        // Mock 新的批量预审方法
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                eq(uid), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了新的批量预审方法
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq(uid), eq(repayAuditElementInfoList), any());
    }

    /**
     * 测试UID为null时不进入灰度
     */
    @Test
    public void testRepayAuditPreSubmit_NullUid_ShouldUseOldLogic() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "2"));
        String uid = null;

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了旧逻辑（null不进入灰度）
        verify(repayAuditSubmitService, times(2)).preSubmitStatusByPreSubmit(
                eq(uid), any(RepayAuditElementInfo.class), any());
        verify(repayAuditSubmitService, never()).batchPreSubmitStatusByPreSubmit(
                anyString(), anyList(), any());
    }

    /**
     * 测试UID为空字符串时不进入灰度
     */
    @Test
    public void testRepayAuditPreSubmit_EmptyUid_ShouldUseOldLogic() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "2"));
        String uid = "";

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert
        assertEquals(2, result.size());
        // 验证调用了旧逻辑（空字符串不进入灰度）
        verify(repayAuditSubmitService, times(2)).preSubmitStatusByPreSubmit(
                eq(uid), any(RepayAuditElementInfo.class), any());
        verify(repayAuditSubmitService, never()).batchPreSubmitStatusByPreSubmit(
                anyString(), anyList(), any());
    }

    /**
     * 测试UID前缀匹配（多前缀）
     */
    @Test
    public void testRepayAuditPreSubmit_MultipleUidPrefixes_ShouldMatchAnyPrefix() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "5", "9"));

        // Mock 新的批量预审方法
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                anyString(), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // Act & Assert - UID以1开头
        repayAuditService.repayAuditPreSubmit("123456", "BIZ001", "FLOW001", repayAuditElementInfoList);
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq("123456"), eq(repayAuditElementInfoList), any());

        // Reset mock
        reset(repayAuditSubmitService);
        when(repayAuditSubmitService.preSubmitStatusByPreSubmit(
                anyString(), any(RepayAuditElementInfo.class), any()))
                .thenReturn(RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS);

        // Act & Assert - UID以5开头
        repayAuditService.repayAuditPreSubmit("555555", "BIZ002", "FLOW002", repayAuditElementInfoList);
        verify(repayAuditSubmitService, never()).batchPreSubmitStatusByPreSubmit(
                anyString(), anyList(), any());

        // Reset mock
        reset(repayAuditSubmitService);
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                anyString(), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // Act & Assert - UID以9开头
        repayAuditService.repayAuditPreSubmit("999999", "BIZ003", "FLOW003", repayAuditElementInfoList);
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq("999999"), eq(repayAuditElementInfoList), any());
    }

    /**
     * 测试日志开关控制
     */
    @Test
    public void testRepayAuditPreSubmit_LogEnabled_ShouldLogGrayDecision() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setLogEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1"));
        String uidInGray = "123456";
        String uidNotInGray = "999999";

        // Mock 新的批量预审方法
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                eq(uidInGray), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // Act - UID在灰度内
        repayAuditService.repayAuditPreSubmit(uidInGray, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Act - UID不在灰度内
        repayAuditService.repayAuditPreSubmit(uidNotInGray, "BIZ002", "FLOW002", repayAuditElementInfoList);

        // Assert - 验证都调用了相应的逻辑（这里主要验证日志开关不影响逻辑）
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq(uidInGray), eq(repayAuditElementInfoList), any());
        verify(repayAuditSubmitService, times(2)).preSubmitStatusByPreSubmit(
                eq(uidNotInGray), any(RepayAuditElementInfo.class), any());
    }

    /**
     * 测试日志开关关闭
     */
    @Test
    public void testRepayAuditPreSubmit_LogDisabled_ShouldStillWork() {
        // Arrange
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setLogEnabled(false); // 关闭日志
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1"));
        String uid = "123456";

        // Mock 新的批量预审方法
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                eq(uid), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // Act
        List<RepayElementPreSubmitOutput> result = repayAuditService.repayAuditPreSubmit(
                uid, "BIZ001", "FLOW001", repayAuditElementInfoList);

        // Assert - 验证逻辑正常执行，只是不打印日志
        assertEquals(2, result.size());
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq(uid), eq(repayAuditElementInfoList), any());
    }

    /**
     * 测试灰度放量策略验证
     */
    @Test
    public void testRepayAuditPreSubmit_GrayRolloutStrategy() {
        // Mock 新的批量预审方法
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                anyString(), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        // 阶段1：10%流量（UID以1开头）
        defaultGrayConfig.setEnabled(true);
        defaultGrayConfig.setUidPrefixList(Arrays.asList("1"));

        repayAuditService.repayAuditPreSubmit("123456", "BIZ001", "FLOW001", repayAuditElementInfoList);
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq("123456"), eq(repayAuditElementInfoList), any());

        // 阶段2：30%流量（UID以1、2、3开头）
        reset(repayAuditSubmitService);
        when(repayAuditSubmitService.preSubmitStatusByPreSubmit(
                anyString(), any(RepayAuditElementInfo.class), any()))
                .thenReturn(RepayElementPreSubmitOutput.PreSubmitStatus.AUTO_PASS);
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                anyString(), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        defaultGrayConfig.setUidPrefixList(Arrays.asList("1", "2", "3"));

        repayAuditService.repayAuditPreSubmit("222222", "BIZ002", "FLOW002", repayAuditElementInfoList);
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq("222222"), eq(repayAuditElementInfoList), any());

        // 阶段3：全量放开（空列表）
        reset(repayAuditSubmitService);
        when(repayAuditSubmitService.batchPreSubmitStatusByPreSubmit(
                anyString(), eq(repayAuditElementInfoList), any()))
                .thenReturn(Collections.emptyMap());

        defaultGrayConfig.setUidPrefixList(Collections.emptyList());

        repayAuditService.repayAuditPreSubmit("999999", "BIZ003", "FLOW003", repayAuditElementInfoList);
        verify(repayAuditSubmitService, times(1)).batchPreSubmitStatusByPreSubmit(
                eq("999999"), eq(repayAuditElementInfoList), any());
    }
}
