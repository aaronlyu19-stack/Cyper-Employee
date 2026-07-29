package cn.caijiajia.channelcore.components.service.loan;

import cn.caijiajia.channelcore.components.domain.loan.LoanSyncBO;
import cn.caijiajia.channelcore.constants.enums.LoanSyncStatus;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.LoanSyncRecord;
import cn.caijiajia.channelcore.repository.settlerule.LoanSyncRecordRepo;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

/**
 * LoanDbService 单元测试
 *
 * @author wangtaotao
 * @date 2025/12/29
 */
public class LoanDbServiceTest {

    @InjectMocks
    private LoanDbService loanDbService;

    @Mock
    private LoanConvertor loanConvertor;

    @Mock
    private LoanSyncRecordRepo loanSyncRecordRepo;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * 测试保存账务同步记录 - 正常场景
     */
    @Test
    public void testSaveLoanSyncRecord_Success() {
        // 准备测试数据
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncRecord loanSyncRecord = createTestLoanSyncRecord();

        // Mock 行为
        when(loanConvertor.convertLoanSyncRecord(any(LoanSyncBO.class))).thenReturn(loanSyncRecord);
        doNothing().when(loanSyncRecordRepo).save(any(LoanSyncRecord.class));

        // 执行测试
        loanDbService.saveLoanSyncRecord(loanSyncBO);

        // 验证转换器被调用
        verify(loanConvertor, times(1)).convertLoanSyncRecord(loanSyncBO);

        // 验证 repository 保存被调用
        verify(loanSyncRecordRepo, times(1)).save(loanSyncRecord);
    }

    /**
     * 测试保存账务同步记录 - null 参数抛出异常
     */
    @Test
    public void testSaveLoanSyncRecord_NullParameter() {
        // 执行测试并验证异常
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            loanDbService.saveLoanSyncRecord(null);
        });

        // 验证异常信息
        assertEquals("loanSyncBO cannot be null", exception.getMessage());

        // 验证没有调用转换器和 repository
        verify(loanConvertor, never()).convertLoanSyncRecord(any());
        verify(loanSyncRecordRepo, never()).save(any());
    }

    /**
     * 测试保存账务同步记录 - msg 字段超过 2000 字符被截断
     */
    @Test
    public void testSaveLoanSyncRecord_MsgTruncated() {
        // 准备测试数据 - msg 超过 2000 字符
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncRecord loanSyncRecord = createTestLoanSyncRecord();

        // 创建超过 2000 字符的 msg
        String longMsg = StringUtils.repeat("A", 2500);
        loanSyncRecord.setMsg(longMsg);

        // Mock 行为
        when(loanConvertor.convertLoanSyncRecord(any(LoanSyncBO.class))).thenReturn(loanSyncRecord);
        doNothing().when(loanSyncRecordRepo).save(any(LoanSyncRecord.class));

        // 执行测试
        loanDbService.saveLoanSyncRecord(loanSyncBO);

        // 捕获保存时的参数
        ArgumentCaptor<LoanSyncRecord> captor = ArgumentCaptor.forClass(LoanSyncRecord.class);
        verify(loanSyncRecordRepo).save(captor.capture());

        // 验证 msg 被截断为 2000 字符
        LoanSyncRecord savedRecord = captor.getValue();
        assertNotNull(savedRecord.getMsg());
        assertEquals(2000, savedRecord.getMsg().length());
        assertEquals(longMsg.substring(0, 2000), savedRecord.getMsg());
    }

    /**
     * 测试保存账务同步记录 - msg 字段未超过 2000 字符不截断
     */
    @Test
    public void testSaveLoanSyncRecord_MsgNotTruncated() {
        // 准备测试数据 - msg 未超过 2000 字符
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncRecord loanSyncRecord = createTestLoanSyncRecord();

        String normalMsg = "正常长度的消息";
        loanSyncRecord.setMsg(normalMsg);

        // Mock 行为
        when(loanConvertor.convertLoanSyncRecord(any(LoanSyncBO.class))).thenReturn(loanSyncRecord);
        doNothing().when(loanSyncRecordRepo).save(any(LoanSyncRecord.class));

        // 执行测试
        loanDbService.saveLoanSyncRecord(loanSyncBO);

        // 捕获保存时的参数
        ArgumentCaptor<LoanSyncRecord> captor = ArgumentCaptor.forClass(LoanSyncRecord.class);
        verify(loanSyncRecordRepo).save(captor.capture());

        // 验证 msg 未被改变
        LoanSyncRecord savedRecord = captor.getValue();
        assertEquals(normalMsg, savedRecord.getMsg());
    }

    /**
     * 测试保存账务同步记录 - msg 字段为 null
     */
    @Test
    public void testSaveLoanSyncRecord_MsgNull() {
        // 准备测试数据 - msg 为 null
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncRecord loanSyncRecord = createTestLoanSyncRecord();
        loanSyncRecord.setMsg(null);

        // Mock 行为
        when(loanConvertor.convertLoanSyncRecord(any(LoanSyncBO.class))).thenReturn(loanSyncRecord);
        doNothing().when(loanSyncRecordRepo).save(any(LoanSyncRecord.class));

        // 执行测试
        loanDbService.saveLoanSyncRecord(loanSyncBO);

        // 捕获保存时的参数
        ArgumentCaptor<LoanSyncRecord> captor = ArgumentCaptor.forClass(LoanSyncRecord.class);
        verify(loanSyncRecordRepo).save(captor.capture());

        // 验证 msg 仍为 null (substring 对 null 返回 null)
        LoanSyncRecord savedRecord = captor.getValue();
        assertNull(savedRecord.getMsg());
    }

    /**
     * 测试保存账务同步记录 - msg 恰好 2000 字符
     */
    @Test
    public void testSaveLoanSyncRecord_MsgExactly2000() {
        // 准备测试数据 - msg 恰好 2000 字符
        LoanSyncBO loanSyncBO = createTestLoanSyncBO();
        LoanSyncRecord loanSyncRecord = createTestLoanSyncRecord();

        String exactMsg = StringUtils.repeat("B", 2000);
        loanSyncRecord.setMsg(exactMsg);

        // Mock 行为
        when(loanConvertor.convertLoanSyncRecord(any(LoanSyncBO.class))).thenReturn(loanSyncRecord);
        doNothing().when(loanSyncRecordRepo).save(any(LoanSyncRecord.class));

        // 执行测试
        loanDbService.saveLoanSyncRecord(loanSyncBO);

        // 捕获保存时的参数
        ArgumentCaptor<LoanSyncRecord> captor = ArgumentCaptor.forClass(LoanSyncRecord.class);
        verify(loanSyncRecordRepo).save(captor.capture());

        // 验证 msg 未被改变
        LoanSyncRecord savedRecord = captor.getValue();
        assertEquals(exactMsg, savedRecord.getMsg());
        assertEquals(2000, savedRecord.getMsg().length());
    }

    /**
     * 测试根据请求流水号和渠道查询 - 正常场景
     */
    @Test
    public void testGetByRequestSerialAndChannel_Success() {
        // 准备测试数据
        String requestSerial = "REQ20251229001";
        String channel = "YQG";
        LoanSyncRecord expectedRecord = createTestLoanSyncRecord();

        // Mock 行为
        when(loanSyncRecordRepo.getByRequestSerialAndChannel(requestSerial, channel))
                .thenReturn(expectedRecord);

        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel(requestSerial, channel);

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedRecord, result);

        // 验证 repository 被调用
        verify(loanSyncRecordRepo, times(1)).getByRequestSerialAndChannel(requestSerial, channel);
    }

    /**
     * 测试根据请求流水号和渠道查询 - requestSerial 为 null
     */
    @Test
    public void testGetByRequestSerialAndChannel_RequestSerialNull() {
        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel(null, "YQG");

        // 验证返回 null
        assertNull(result);

        // 验证 repository 未被调用
        verify(loanSyncRecordRepo, never()).getByRequestSerialAndChannel(any(), any());
    }

    /**
     * 测试根据请求流水号和渠道查询 - channel 为 null
     */
    @Test
    public void testGetByRequestSerialAndChannel_ChannelNull() {
        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel("REQ20251229001", null);

        // 验证返回 null
        assertNull(result);

        // 验证 repository 未被调用
        verify(loanSyncRecordRepo, never()).getByRequestSerialAndChannel(any(), any());
    }

    /**
     * 测试根据请求流水号和渠道查询 - 两个参数都为 null
     */
    @Test
    public void testGetByRequestSerialAndChannel_BothNull() {
        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel(null, null);

        // 验证返回 null
        assertNull(result);

        // 验证 repository 未被调用
        verify(loanSyncRecordRepo, never()).getByRequestSerialAndChannel(any(), any());
    }

    /**
     * 测试根据请求流水号和渠道查询 - requestSerial 为空字符串
     */
    @Test
    public void testGetByRequestSerialAndChannel_RequestSerialBlank() {
        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel("", "YQG");

        // 验证返回 null
        assertNull(result);

        // 验证 repository 未被调用
        verify(loanSyncRecordRepo, never()).getByRequestSerialAndChannel(any(), any());
    }

    /**
     * 测试根据请求流水号和渠道查询 - channel 为空字符串
     */
    @Test
    public void testGetByRequestSerialAndChannel_ChannelBlank() {
        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel("REQ20251229001", "");

        // 验证返回 null
        assertNull(result);

        // 验证 repository 未被调用
        verify(loanSyncRecordRepo, never()).getByRequestSerialAndChannel(any(), any());
    }

    /**
     * 测试根据请求流水号和渠道查询 - requestSerial 为空白字符串
     */
    @Test
    public void testGetByRequestSerialAndChannel_RequestSerialWhitespace() {
        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel("   ", "YQG");

        // 验证返回 null
        assertNull(result);

        // 验证 repository 未被调用
        verify(loanSyncRecordRepo, never()).getByRequestSerialAndChannel(any(), any());
    }

    /**
     * 测试根据请求流水号和渠道查询 - 查询不到记录
     */
    @Test
    public void testGetByRequestSerialAndChannel_NotFound() {
        // 准备测试数据
        String requestSerial = "REQ_NOT_EXIST";
        String channel = "YQG";

        // Mock 行为 - 返回 null
        when(loanSyncRecordRepo.getByRequestSerialAndChannel(requestSerial, channel))
                .thenReturn(null);

        // 执行测试
        LoanSyncRecord result = loanDbService.getByRequestSerialAndChannel(requestSerial, channel);

        // 验证返回 null
        assertNull(result);

        // 验证 repository 被调用
        verify(loanSyncRecordRepo, times(1)).getByRequestSerialAndChannel(requestSerial, channel);
    }

    // ==================== 辅助方法 ====================

    /**
     * 创建测试用的 LoanSyncBO
     */
    private LoanSyncBO createTestLoanSyncBO() {
        LoanSyncBO loanSyncBO = new LoanSyncBO();
        loanSyncBO.setChannel("YQG");
        loanSyncBO.setRequestSerial("REQ20251229001");
        loanSyncBO.setLendSerial("LEND20251229001");
        loanSyncBO.setUid("U123456789");
        loanSyncBO.setOpenId("U123456789");
        loanSyncBO.setChannelOrderNo("ORDER20251229001");
        loanSyncBO.setOrderNo("ORDER_SH_001");
        loanSyncBO.setChannelLoanEventId("EVENT20251229001");
        loanSyncBO.setLendIncome(Indicator.Y);
        loanSyncBO.setLoanSyncStatus(LoanSyncStatus.SUCCESS);
        loanSyncBO.setCode(ChannelBusinessErrorEnum.SUCCESS.name());
        loanSyncBO.setMsg(ChannelBusinessErrorEnum.SUCCESS.getMsg());
        return loanSyncBO;
    }

    /**
     * 创建测试用的 LoanSyncRecord
     */
    private LoanSyncRecord createTestLoanSyncRecord() {
        LoanSyncRecord record = new LoanSyncRecord();
        record.setChannel("YQG");
        record.setRequestSerial("REQ20251229001");
        record.setCuid("U123456789");
        record.setChannelOrderNo("ORDER20251229001");
        record.setSyncStatus(LoanSyncStatus.SUCCESS.name());
        record.setCode(ChannelBusinessErrorEnum.SUCCESS.name());
        record.setMsg(ChannelBusinessErrorEnum.SUCCESS.getMsg());
        record.setLoanSyncInfo("{\"channel\":\"YQG\"}");
        return record;
    }
}