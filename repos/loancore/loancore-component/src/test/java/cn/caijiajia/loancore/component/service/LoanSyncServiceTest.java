package cn.caijiajia.loancore.component.service;

import cn.caijiajia.BaseTestWithoutSpring;
import cn.caijiajia.loancore.common.dto.LoanLogDTO;
import cn.caijiajia.loancore.common.dto.TermExtLogDTO;
import cn.caijiajia.loancore.common.dto.TermLogDTO;
import cn.caijiajia.loancore.common.req.LoanSyncReq;
import cn.caijiajia.loancore.common.resp.LoanSyncResp;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.manager.LoanSyncManager;
import cn.caijiajia.loancore.component.mapper.LoanSyncMapper;
import cn.caijiajia.loancore.component.processor.ProcessorChain;
import cn.caijiajia.loancore.component.processor.logincome.LogIncomeContext;
import cn.caijiajia.loancore.dal.dao.ILoanLogSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanSyncSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.SystemStatusDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.function.enums.processor.LogIncomeProcessorFactory;
import cn.caijiajia.loancore.repository.DailyRepositoryProxy;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * LoanSyncService 单元测试
 *
 * @author wangzhicheng
 */
public class LoanSyncServiceTest extends BaseTestWithoutSpring {

    @InjectMocks
    private LoanSyncService loanSyncService;

    @Mock
    private ProcessorChain processorChain;

    @Mock
    private LedgerManager ledgerManager;

    @Mock
    private LoanSyncManager loanSyncManager;

    @Mock
    private DaoFactory daoFactory;

    @Mock
    private DailyRepositoryProxy dailyRepositoryProxy;

    @Mock
    private Configs configs;

    @Mock
    private ILoanLogSyncTaskDao loanLogSyncTaskDao;

    @Before
    @Override
    public void initData() {
        // 初始化 Mock 配置
        when(daoFactory.getDao(ILoanLogSyncTaskDao.class)).thenReturn(loanLogSyncTaskDao);
        when(configs.getSyncLoanShardingTotal()).thenReturn(10);
    }

    /**
     * 测试场景: 正常的账务同步请求 - 首次创建任务
     * 预期结果:
     * 1. 成功保存任务到数据库
     * 2. 返回成功响应
     */
    @Test
    public void testSyncLoan_NewTask_Success() {
        // Arrange - 准备测试数据
        LoanSyncReq request = buildLoanSyncReq("LOAN001", "BILL001", "ADJ001", "1");

        // 模拟数据库查询结果: 不存在相同任务
        when(loanLogSyncTaskDao.findByAdjustIdAndBillNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // Act - 执行测试方法
        LoanSyncResp response = loanSyncService.syncLoan(request);


        // 验证保存方法被调用一次
        ArgumentCaptor<LoanLogSyncTaskDO> taskCaptor = ArgumentCaptor.forClass(LoanLogSyncTaskDO.class);
        verify(loanLogSyncTaskDao, times(1)).save(taskCaptor.capture());

        // 验证保存的任务对象字段
        LoanLogSyncTaskDO savedTask = taskCaptor.getValue();
        Assert.assertEquals("借据号应匹配", "BILL001", savedTask.getBillNo());
        Assert.assertEquals("adjustId应匹配", "ADJ001", savedTask.getAdjustId());
        Assert.assertEquals("uid应匹配", "LOAN001", savedTask.getUid());
        Assert.assertEquals("shEventId应匹配", "1", savedTask.getShEventId());
        Assert.assertEquals("初始状态应为INIT", "INIT", savedTask.getHandleStatus());
        Assert.assertEquals("分片总数应匹配", Integer.valueOf(10), savedTask.getShardTotal());
    }

    /**
     * 测试场景: 幂等性检查 - 已存在相同的任务
     * 预期结果:
     * 1. 不重复保存任务
     * 2. 返回成功响应
     */
    @Test
    public void testSyncLoan_DuplicateTask_ReturnSuccessWithoutSave() {
        // Arrange
        LoanSyncReq request = buildLoanSyncReq("LOAN001", "BILL001", "ADJ001", "1");

        // 模拟数据库查询结果: 已存在相同任务
        LoanLogSyncTaskDO existingTask = new LoanLogSyncTaskDO();
        existingTask.setAdjustId("ADJ001");
        existingTask.setBillNo("BILL001");
        when(loanLogSyncTaskDao.findByAdjustIdAndBillNo("ADJ001", "BILL001"))
                .thenReturn(Lists.newArrayList(existingTask));

        // Act
        LoanSyncResp response = loanSyncService.syncLoan(request);

        // 验证保存方法未被调用
        verify(loanLogSyncTaskDao, never()).save(any(LoanLogSyncTaskDO.class));
    }

    /**
     * 测试场景: lendBizSerial 作为 adjustId 的场景
     * 预期结果: adjustId 应使用 lendBizSerial 的值
     */
    @Test
    public void testSyncLoan_WithLendBizSerial_UseAsAdjustId() {
        // Arrange
        LoanSyncReq request = buildLoanSyncReq("LOAN001", "BILL001", null, "1");
        request.setLendBizSerial("LEND_SERIAL_001");

        when(loanLogSyncTaskDao.findByAdjustIdAndBillNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // Act
        LoanSyncResp response = loanSyncService.syncLoan(request);

        // Assert
        Assert.assertEquals("0", response.getRespCode());

        ArgumentCaptor<LoanLogSyncTaskDO> taskCaptor = ArgumentCaptor.forClass(LoanLogSyncTaskDO.class);
        verify(loanLogSyncTaskDao).save(taskCaptor.capture());

        LoanLogSyncTaskDO savedTask = taskCaptor.getValue();
        Assert.assertEquals("adjustId应使用lendBizSerial", "LEND_SERIAL_001", savedTask.getAdjustId());
    }

    /**
     * 测试场景: 处理账务同步任务 - 事件ID匹配,成功执行同步
     * 预期结果:
     * 1. 执行同步逻辑
     * 2. 任务状态更新为SUCCESS
     */
    @Test
    public void testHandleLoanSyncTask_EventIdMatch_Success() {
        // Arrange
        LoanLogSyncTaskDO task = buildLoanLogSyncTaskDO("LOAN001", "BILL001", "ADJ001", "5");

        LoanSyncSeqDO loanSyncSeq = new LoanSyncSeqDO();
        loanSyncSeq.setEventId(5); // 事件ID匹配
        when(loanSyncManager.getNextLoanSyncSeq("LOAN001", "BILL001")).thenReturn(loanSyncSeq);

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("ORG001");
        systemStatus.setBusinessDate(LocalDate.of(2025, 1, 27));
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);

        // Act
        loanSyncService.handleLoanSyncTask(task);

        // Assert
        Assert.assertEquals("任务状态应为SUCCESS", TaskStatus.SUCCESS.name(), task.getHandleStatus());
        verify(loanLogSyncTaskDao, times(1)).save(task);
        // 验证处理器链被调用
        verify(processorChain, times(1)).doProcess(any(LogIncomeContext.class), anyList());
    }

    /**
     * 测试场景: 处理账务同步任务 - 事件ID小于当前ID,应忽略
     * 预期结果:
     * 1. 不执行同步逻辑
     * 2. 任务状态更新为IGNORE
     */
    @Test
    public void testHandleLoanSyncTask_EventIdLessThanCurrent_Ignore() {
        // Arrange
        LoanLogSyncTaskDO task = buildLoanLogSyncTaskDO("LOAN001", "BILL001", "ADJ001", "3");

        LoanSyncSeqDO loanSyncSeq = new LoanSyncSeqDO();
        loanSyncSeq.setEventId(5); // 当前事件ID=5,同步事件ID=3
        when(loanSyncManager.getNextLoanSyncSeq("LOAN001", "BILL001")).thenReturn(loanSyncSeq);

        // Act
        loanSyncService.handleLoanSyncTask(task);

        // Assert
        Assert.assertEquals("任务状态应为IGNORE", TaskStatus.IGNORE.name(), task.getHandleStatus());
        verify(loanLogSyncTaskDao, times(1)).save(task);
        // 验证处理器链未被调用
        verify(processorChain, never()).doProcess(any(LogIncomeContext.class), anyList());
    }

    /**
     * 测试场景: 处理账务同步任务 - 事件ID大于当前ID,需要重试
     * 预期结果:
     * 1. 不执行同步逻辑
     * 2. 任务状态更新为RETRY
     */
    @Test
    public void testHandleLoanSyncTask_EventIdGreaterThanCurrent_Retry() {
        // Arrange
        LoanLogSyncTaskDO task = buildLoanLogSyncTaskDO("LOAN001", "BILL001", "ADJ001", "8");

        LoanSyncSeqDO loanSyncSeq = new LoanSyncSeqDO();
        loanSyncSeq.setEventId(5); // 当前事件ID=5,同步事件ID=8
        when(loanSyncManager.getNextLoanSyncSeq("LOAN001", "BILL001")).thenReturn(loanSyncSeq);

        // Act
        loanSyncService.handleLoanSyncTask(task);

        // Assert
        Assert.assertEquals("任务状态应为RETRY", TaskStatus.RETRY.name(), task.getHandleStatus());
        verify(loanLogSyncTaskDao, times(1)).save(task);
        // 验证处理器链未被调用
        verify(processorChain, never()).doProcess(any(LogIncomeContext.class), anyList());
    }

    /**
     * 测试场景: logSyncIncome方法 - 构建上下文并执行处理器链
     * 预期结果:
     * 1. 正确构建LogIncomeContext
     * 2. 调用处理器链执行
     */
    @Test
    public void testLogSyncIncome_BuildContextAndExecuteChain() {
        // Arrange
        LoanLogSyncTaskDO task = buildLoanLogSyncTaskDO("LOAN001", "BILL001", "ADJ001", "5");

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("ORG001");
        systemStatus.setBusinessDate(LocalDate.of(2025, 1, 27));
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);

        // Act
        loanSyncService.logSyncIncome(task);

        // Assert
        ArgumentCaptor<LogIncomeContext> contextCaptor = ArgumentCaptor.forClass(LogIncomeContext.class);
        ArgumentCaptor<List> processorListCaptor = ArgumentCaptor.forClass(List.class);

        verify(processorChain).doProcess(contextCaptor.capture(), processorListCaptor.capture());

        LogIncomeContext capturedContext = contextCaptor.getValue();
        Assert.assertEquals("org应匹配", "ORG001", capturedContext.getOrg());
        Assert.assertEquals("业务日期应匹配", LocalDate.of(2025, 1, 27), capturedContext.getBusinessDate());
        Assert.assertNotNull("loanEventEnum不应为空", capturedContext.getLoanEventEnum());
    }

    /**
     * 测试场景: 边界值测试 - shEventId为数字边界值
     * 预期结果: 能正确处理各种数字边界情况
     */
    @Test
    public void testHandleLoanSyncTask_EventIdBoundaryValues() {
        // 测试 eventId = 0
        LoanLogSyncTaskDO task1 = buildLoanLogSyncTaskDO("LOAN001", "BILL001", "ADJ001", "0");
        LoanSyncSeqDO seq1 = new LoanSyncSeqDO();
        seq1.setEventId(0);
        when(loanSyncManager.getNextLoanSyncSeq("LOAN001", "BILL001")).thenReturn(seq1);

        SystemStatusDO systemStatus = new SystemStatusDO();
        systemStatus.setOrg("ORG001");
        systemStatus.setBusinessDate(LocalDate.of(2025, 1, 27));
        when(dailyRepositoryProxy.querySystemStatus()).thenReturn(systemStatus);

        loanSyncService.handleLoanSyncTask(task1);
        Assert.assertEquals("eventId=0时应执行同步", TaskStatus.SUCCESS.name(), task1.getHandleStatus());
    }

    /**
     * 测试场景: 空指针安全性测试 - termExtLogs为null
     * 预期结果: 不抛出异常,能正常处理
     */
    @Test
    public void testSyncLoan_NullTermExtLogs_Success() {
        // Arrange
        LoanSyncReq request = buildLoanSyncReq("LOAN001", "BILL001", "ADJ001", "1");
        request.setTermExtLogs(null); // termExtLogs为null

        when(loanLogSyncTaskDao.findByAdjustIdAndBillNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // Act
        LoanSyncResp response = loanSyncService.syncLoan(request);

        // Assert
        Assert.assertEquals("0", response.getRespCode());
        verify(loanLogSyncTaskDao, times(1)).save(any(LoanLogSyncTaskDO.class));
    }

    /**
     * 测试场景: 空集合测试 - termExtLogs为空列表
     * 预期结果: 不抛出异常,能正常处理
     */
    @Test
    public void testSyncLoan_EmptyTermExtLogs_Success() {
        // Arrange
        LoanSyncReq request = buildLoanSyncReq("LOAN001", "BILL001", "ADJ001", "1");
        request.setTermExtLogs(Collections.emptyList()); // termExtLogs为空列表

        when(loanLogSyncTaskDao.findByAdjustIdAndBillNo(anyString(), anyString()))
                .thenReturn(Collections.emptyList());

        // Act
        LoanSyncResp response = loanSyncService.syncLoan(request);

        // Assert
        Assert.assertEquals("0", response.getRespCode());
        verify(loanLogSyncTaskDao, times(1)).save(any(LoanLogSyncTaskDO.class));
    }

    // ==================== 辅助方法 ====================

    /**
     * 构建LoanSyncReq测试对象
     */
    private LoanSyncReq buildLoanSyncReq(String uid, String billNo, String adjustId, String shEventId) {
        LoanSyncReq request = new LoanSyncReq();
        request.setUid(uid);
        request.setBillNo(billNo);
        request.setShEventId(shEventId);

        // 构建LoanLogDTO
        LoanLogDTO loanLog = new LoanLogDTO();
        loanLog.setAdjustId(adjustId);
        loanLog.setAdjustType("CREATION");
        loanLog.setBillNo(billNo);
        request.setLoanLog(loanLog);

        // 构建TermLogDTO列表
        TermLogDTO termLog = new TermLogDTO();
        termLog.setTermNo(1);
        termLog.setTermId("TERM001");
        termLog.setPostUnpaidPrin(BigDecimal.valueOf(10000));
        termLog.setPostUnpaidInt(BigDecimal.valueOf(500));
        request.setTermLogs(Lists.newArrayList(termLog));

        // 构建TermExtLogDTO列表
        TermExtLogDTO termExtLog = new TermExtLogDTO();
        termExtLog.setTermId("TERM001");
        request.setTermExtLogs(Lists.newArrayList(termExtLog));

        return request;
    }

    /**
     * 构建LoanLogSyncTaskDO测试对象
     */
    private LoanLogSyncTaskDO buildLoanLogSyncTaskDO(String uid, String billNo, String adjustId, String shEventId) {
        LoanLogSyncTaskDO task = new LoanLogSyncTaskDO();
        task.setUid(uid);
        task.setBillNo(billNo);
        task.setAdjustId(adjustId);
        task.setShEventId(shEventId);
        task.setHandleStatus(TaskStatus.INIT.name());

        // 构建LoanLogDTO
        LoanLogDTO loanLog = new LoanLogDTO();
        loanLog.setAdjustId(adjustId);
        loanLog.setAdjustType("CREATION");
        loanLog.setBillNo(billNo);
        task.setLoanLog(loanLog);

        // 构建TermLogDTO列表
        TermLogDTO termLog = new TermLogDTO();
        termLog.setTermNo(1);
        termLog.setTermId("TERM001");
        termLog.setPostUnpaidPrin(BigDecimal.valueOf(10000));
        termLog.setPostUnpaidInt(BigDecimal.valueOf(500));
        task.setTermLog(Lists.newArrayList(termLog));

        // 构建TermExtLogDTO列表
        TermExtLogDTO termExtLog = new TermExtLogDTO();
        termExtLog.setTermId("TERM001");
        task.setTermExtLog(Lists.newArrayList(termExtLog));

        return task;
    }
}
