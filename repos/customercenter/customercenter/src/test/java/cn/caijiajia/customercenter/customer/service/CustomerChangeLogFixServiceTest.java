package cn.caijiajia.customercenter.customer.service;

import base.BaseMockTest;
import cn.caijiajia.customercenter.customer.po.CustomerChangeLog;
import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerChangeLogRepo;
import cn.caijiajia.customercenter.customer.repository.CustomerMainInfoRepo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.*;

/**
 * CustomerChangeLogFixService 单元测试
 * <p>
 * 测试数据修复服务的核心逻辑
 *
 * @author 付晓飞
 * @date 2025-11-06
 */
public class CustomerChangeLogFixServiceTest extends BaseMockTest {

    @Mock
    private CustomerChangeLogRepo customerChangeLogRepo;

    @Mock
    private CustomerMainInfoRepo customerMainInfoRepo;

    @InjectMocks
    private CustomerChangeLogFixService serviceUnderTest;

    private SimpleDateFormat dateFormat;

    @Before
    public void setUp() {
        dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 测试正常场景：修复中间记录
     * 场景：第N条的currInfo和第N+1条的lastInfo不一致，需要修复
     */
    @Test
    public void testFixChangeLog_MiddleRecord_Success() throws ParseException {
        // Setup - 准备测试数据
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备3条uid相同的变更记录
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsForMiddleRecord.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - 验证应该调用save方法更新记录
        verify(customerChangeLogRepo, times(1)).updateByPrimaryKey(any(CustomerChangeLog.class));
    }

    /**
     * 测试最后一条记录：找到后续变更记录
     * 场景：问题时间段的最后一条记录，在时间段之后有新的变更记录
     */
    @Test
    public void testFixChangeLog_LastRecord_WithNextLog_Success() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备问题时间段的最后一条记录
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsForLastRecord.json",
                CustomerChangeLog.class
        );

        // 准备时间段之后的下一条记录
        List<CustomerChangeLog> nextLogs = toList(
                "mockData/customer/changeLogFixService/nextLogAfterPeriod.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);
        when(customerChangeLogRepo.findByUidAfterDate(anyString(), any(Date.class), anyInt()))
                .thenReturn(nextLogs);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify
        verify(customerChangeLogRepo, times(1)).updateByPrimaryKey(any(CustomerChangeLog.class));
        verify(customerChangeLogRepo, times(1)).findByUidAfterDate(anyString(), any(Date.class), eq(1));
    }

    /**
     * 测试最后一条记录：没有后续变更记录，使用当前主数据
     * 场景：问题时间段的最后一条记录，时间段之后没有新的变更记录
     */
    @Test
    public void testFixChangeLog_LastRecord_WithoutNextLog_UseCurrentData() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备问题时间段的最后一条记录
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsForLastRecordNoNext.json",
                CustomerChangeLog.class
        );

        // 准备当前主数据
        CustomerMainInfo mockMainInfo = toObject(
                "mockData/customer/changeLogFixService/currentMainInfo.json",
                CustomerMainInfo.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);
        when(customerChangeLogRepo.findByUidAfterDate(anyString(), any(Date.class), anyInt()))
                .thenReturn(Collections.emptyList()); // 没有后续记录
        when(customerMainInfoRepo.findOneByUid(anyString()))
                .thenReturn(mockMainInfo);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify
        verify(customerChangeLogRepo, times(1)).updateByPrimaryKey(any(CustomerChangeLog.class));
        verify(customerMainInfoRepo, times(1)).findOneByUid(anyString());
    }

    /**
     * 测试数据已经一致的情况
     * 场景：currInfo和期望的数据一致，不需要修复
     */
    @Test
    public void testFixChangeLog_DataAlreadyConsistent_NoUpdate() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备已经一致的数据
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsConsistent.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - 数据一致，不应该调用update
        verify(customerChangeLogRepo, never()).updateByPrimaryKey(any(CustomerChangeLog.class));
    }

    /**
     * 测试空数据场景
     * 场景：查询不到需要修复的数据
     */
    @Test
    public void testFixChangeLog_NoDataFound() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(Collections.emptyList());

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - 没有数据，不应该调用update
        verify(customerChangeLogRepo, never()).updateByPrimaryKey(any(CustomerChangeLog.class));
    }

    /**
     * 测试多个uid的场景
     * 场景：批量处理多个用户的变更记录
     */
    @Test
    public void testFixChangeLog_MultipleUids_Success() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备多个uid的数据
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsMultipleUids.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - 应该按uid分组处理
        verify(customerChangeLogRepo, atLeastOnce()).updateByPrimaryKey(any(CustomerChangeLog.class));
    }

    /**
     * 测试JSON解析异常的场景
     * 场景：currInfo或lastInfo的JSON格式错误
     */
    @Test
    public void testFixChangeLog_JsonParseError_Skip() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备包含错误JSON的数据
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsWithInvalidJson.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);

        // Execute - 应该不抛出异常，跳过错误数据
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - JSON解析失败的记录应该被跳过，不调用update
        verify(customerChangeLogRepo, never()).updateByPrimaryKey(any(CustomerChangeLog.class));
    }

    /**
     * 测试customerMainInfo为null的场景
     * 场景：currInfo中的customerMainInfo为null
     */
    @Test
    public void testFixChangeLog_NullCustomerMainInfo_Skip() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备customerMainInfo为null的数据
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsWithNullMainInfo.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - customerMainInfo为null的记录应该被跳过
        verify(customerChangeLogRepo, never()).updateByPrimaryKey(any(CustomerChangeLog.class));
    }

    /**
     * 测试单条记录处理失败不影响其他记录
     * 场景：某条记录处理失败，其他记录继续处理
     */
    @Test
    public void testFixChangeLog_SingleRecordError_ContinueOthers() throws ParseException {
        // Setup
        Long minId = 1L;
        Long maxId = 100L;
        Date startDate = dateFormat.parse("2025-03-24 00:00:00");
        Date endDate = dateFormat.parse("2025-05-12 23:59:59");

        // 准备混合数据：正常数据 + 异常数据
        List<CustomerChangeLog> mockChangeLogs = toList(
                "mockData/customer/changeLogFixService/changeLogsMixedData.json",
                CustomerChangeLog.class
        );

        when(customerChangeLogRepo.findByIdRangeAndDateRange(minId, maxId, startDate, endDate))
                .thenReturn(mockChangeLogs);

        // Execute
        serviceUnderTest.fixChangeLog(minId, maxId);

        // Verify - 至少有一条正常数据被处理
        verify(customerChangeLogRepo, atLeastOnce()).updateByPrimaryKey(any(CustomerChangeLog.class));
    }
}
