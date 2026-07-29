package cn.caijiajia.channelcoreapi.api.job;

import cn.caijiajia.channelcoreapi.common.datafix.impl.MZYHLendRecordSyncService;
import cn.caijiajia.channelcoreapi.domain.file.LendRecordSyncBO;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * SyncLendRecordJob单元测试
 *
 * @author YR
 * @date 2025/12/24
 */
public class SyncLendRecordJobTest {

    @InjectMocks
    private SyncLendRecordJob syncLendRecordJob;

    @Mock
    private MZYHLendRecordSyncService lendRecordSyncService;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试用例 TC001: 使用有效的JSON数据执行任务
     * 验证当传入有效的JSON数据时，任务应该成功执行
     */
    @Test
    public void testExecute_WithValidJson_ShouldReturnSuccess() {
        // Arrange
        String externalData = "{\"batchNo\":\"RD_MZYH-20251224-0\"}";
        doNothing().when(lendRecordSyncService).execute(any(LendRecordSyncBO.class));

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE.intValue(), result.getCode());
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        verify(lendRecordSyncService, times(1)).execute(any(LendRecordSyncBO.class));
    }

    /**
     * 测试用例 TC002: 使用空字符串执行任务
     * 验证当传入空字符串时，应该使用默认批次号并成功执行
     */
    @Test
    public void testExecute_WithEmptyString_ShouldUseDefaultBatchNo() {
        // Arrange
        String externalData = "";
        ArgumentCaptor<LendRecordSyncBO> captor = ArgumentCaptor.forClass(LendRecordSyncBO.class);
        doNothing().when(lendRecordSyncService).execute(captor.capture());

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE.intValue(), result.getCode());
        verify(lendRecordSyncService, times(1)).execute(any(LendRecordSyncBO.class));

        // 验证传入的BO对象不为null
        LendRecordSyncBO capturedBO = captor.getValue();
        assertNotNull(capturedBO);
    }

    /**
     * 测试用例 TC003: 使用null执行任务
     * 验证当传入null时，应该使用默认批次号并成功执行
     */
    @Test
    public void testExecute_WithNull_ShouldUseDefaultBatchNo() {
        // Arrange
        String externalData = null;
        ArgumentCaptor<LendRecordSyncBO> captor = ArgumentCaptor.forClass(LendRecordSyncBO.class);
        doNothing().when(lendRecordSyncService).execute(captor.capture());

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE.intValue(), result.getCode());
        verify(lendRecordSyncService, times(1)).execute(any(LendRecordSyncBO.class));

        // 验证传入的BO对象不为null
        LendRecordSyncBO capturedBO = captor.getValue();
        assertNotNull(capturedBO);
    }

    /**
     * 测试用例 TC004: 使用空白字符串执行任务
     * 验证当传入空白字符串时，应该使用默认批次号并成功执行
     */
    @Test
    public void testExecute_WithBlankString_ShouldUseDefaultBatchNo() {
        // Arrange
        String externalData = "   ";
        ArgumentCaptor<LendRecordSyncBO> captor = ArgumentCaptor.forClass(LendRecordSyncBO.class);
        doNothing().when(lendRecordSyncService).execute(captor.capture());

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE.intValue(), result.getCode());
        verify(lendRecordSyncService, times(1)).execute(any(LendRecordSyncBO.class));

        // 验证传入的BO对象不为null
        LendRecordSyncBO capturedBO = captor.getValue();
        assertNotNull(capturedBO);
    }

    /**
     * 测试用例 TC005: 执行任务时Service抛出异常
     * 验证当Service执行失败时，应该返回错误代码
     */
    @Test
    public void testExecute_WithServiceException_ShouldReturnErrorCode() {
        // Arrange
        String externalData = "{\"batchNo\":\"RD_MZYH-20251224-0\"}";
        doThrow(new RuntimeException("同步失败")).when(lendRecordSyncService).execute(any(LendRecordSyncBO.class));

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.EXECUTE_JOB_ERROR_CODE.intValue(), result.getCode());
        assertEquals(JobCodeMessages.FAIL_MESSAGE, result.getMessage());
        verify(lendRecordSyncService, times(1)).execute(any(LendRecordSyncBO.class));
    }

    /**
     * 测试用例 TC006: 使用无效的JSON格式
     * 验证当传入无效的JSON时，应该返回错误代码
     */
    @Test
    public void testExecute_WithInvalidJson_ShouldReturnErrorCode() {
        // Arrange
        String externalData = "{invalid json}";

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.EXECUTE_JOB_ERROR_CODE.intValue(), result.getCode());
        assertEquals(JobCodeMessages.FAIL_MESSAGE, result.getMessage());
    }

    /**
     * 测试用例 TC007: 验证批次号正确传递
     * 验证当传入指定批次号时，Service应该收到正确的批次号
     */
    @Test
    public void testExecute_WithBatchNo_ShouldPassCorrectBatchNo() {
        // Arrange
        String batchNo = "RD_MZYH-20251225-1";
        String externalData = "{\"batchNo\":\"" + batchNo + "\"}";
        ArgumentCaptor<LendRecordSyncBO> captor = ArgumentCaptor.forClass(LendRecordSyncBO.class);
        doNothing().when(lendRecordSyncService).execute(captor.capture());

        // Act
        JobResult result = syncLendRecordJob.execute(externalData);

        // Assert
        assertEquals(JobCodeMessages.SUCCESS_CODE.intValue(), result.getCode());

        LendRecordSyncBO capturedBO = captor.getValue();
        assertNotNull(capturedBO);
        assertEquals(batchNo, capturedBO.getBatchNo());
    }
}