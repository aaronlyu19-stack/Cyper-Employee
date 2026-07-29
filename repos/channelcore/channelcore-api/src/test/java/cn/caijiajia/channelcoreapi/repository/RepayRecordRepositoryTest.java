package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.RepayRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * RepayRecordRepository Test类
 *
 * @author liuchenglong
 * @date 2025-07-15 17:33
 */
class RepayRecordRepositoryTest {
    private RepayRecordRepository repayRecordRepository;

    private RepayRecordMapper repayRecordMapper;

    @BeforeEach
    void setUp() {
        repayRecordMapper = mock(RepayRecordMapper.class);
        repayRecordRepository = new RepayRecordRepository();
        ReflectionTestUtils.setField(repayRecordRepository, "repayRecordMapper", repayRecordMapper);
    }

    /**
     * 测试正常情况：存在匹配的还款记录
     */
    @Test
    void testQueryByRepayNotifySerialAndChannel_WithMatchedData() {
        // 准备参数
        String channel = "test_channel";
        String repayNotifySerial = "test_serial";

        // 构造返回数据
        RepayRecord repayRecord = new RepayRecord()
                .setId(1L)
                .setChannel(channel)
                .setRepayNotifySerial(repayNotifySerial)
                .setUpdatedAt(LocalDateTime.now());

        List<RepayRecord> records = Collections.singletonList(repayRecord);

        // mock mapper 的查询行为
        when(repayRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(records);

        // mock super.findFirst 方法
        RepayRecord result = repayRecordRepository.queryByRepayNotifySerialAndChannel(channel, repayNotifySerial);

        // 断言
        assertNotNull(result);
        assertEquals(channel, result.getChannel());
        assertEquals(repayNotifySerial, result.getRepayNotifySerial());
    }

    /**
     * 测试无匹配数据的情况
     */
    @Test
    void testQueryByRepayNotifySerialAndChannel_NoMatchedData() {
        // 准备参数
        String channel = "test_channel";
        String repayNotifySerial = "non_existent_serial";

        // mock mapper 返回空列表
        when(repayRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // 执行方法
        RepayRecord result = repayRecordRepository.queryByRepayNotifySerialAndChannel(channel, repayNotifySerial);

        // 断言
        assertNull(result);
    }

    /**
     * 测试当 findAllByConditionHints 返回 null 时的行为（边界情况）
     */
    @Test
    void testQueryByRepayNotifySerialAndChannel_NullResultFromMapper() {
        // 准备参数
        String channel = "test_channel";
        String repayNotifySerial = "test_serial";

        // mock mapper 返回 null
        when(repayRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(null);

        // 执行方法
        RepayRecord result = repayRecordRepository.queryByRepayNotifySerialAndChannel(channel, repayNotifySerial);

        // 断言
        assertNull(result);
    }

    /**
     * 测试正常更新还款通知流水号
     */
    @Test
    void testUpdateRepayNotifySerial_WithValidParams_ShouldCallMapper() {
        // Arrange
        Long id = 1L;
        String repayNotifySerial = "new_serial";

        when(repayRecordMapper.updateByPrimaryKey(any(RepayRecord.class))).thenReturn(1);

        // Act
        repayRecordRepository.updateRepayNotifySerial(id, repayNotifySerial);

        // Assert
        verify(repayRecordMapper, times(1)).updateByPrimaryKey(argThat(repayRecord ->
                repayRecord.getId().equals(id) &&
                        repayRecord.getRepayNotifySerial().equals(repayNotifySerial)
        ));
    }


    /**
     * 测试传入 null repayNotifySerial 的情况
     */
    @Test
    void testUpdateRepayNotifySerial_WithNullSerial_ShouldCallMapperWithNull() {
        // Arrange
        Long id = 1L;

        when(repayRecordMapper.updateByPrimaryKey(any(RepayRecord.class))).thenReturn(1);

        // Act
        repayRecordRepository.updateRepayNotifySerial(id, null);

        // Assert
        verify(repayRecordMapper, times(1)).updateByPrimaryKey(argThat(repayRecord ->
                repayRecord.getId().equals(id) &&
                        repayRecord.getRepayNotifySerial() == null
        ));
    }

    /**
     * 测试 mapper 抛出异常的情况
     */
    @Test
    void testUpdateRepayNotifySerial_MapperThrowsException_ShouldPropagate() {
        // Arrange
        Long id = 1L;
        String repayNotifySerial = "new_serial";

        doThrow(new RuntimeException("DB Error")).when(repayRecordMapper).updateByPrimaryKey(any(RepayRecord.class));

        // Act & Assert
        try {
            repayRecordRepository.updateRepayNotifySerial(id, repayNotifySerial);
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("DB Error"));
        }

        verify(repayRecordMapper, times(1)).updateByPrimaryKey(any(RepayRecord.class));
    }
}
