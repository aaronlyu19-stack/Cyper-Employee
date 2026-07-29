package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.RiskAccountOperationRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.RiskAccountOperationRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * RiskAccountOperationRecordRepository 单元测试
 */
@ExtendWith(MockitoExtension.class)
public class RiskAccountOperationRecordRepositoryTest {

    @InjectMocks
    private RiskAccountOperationRecordRepository repository;

    @Mock
    private RiskAccountOperationRecordMapper riskAccountOperationRecordMapper;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        closeable.close();
    }

    /**
     * TC001: 正常流程 - 查询到数据并返回第一条
     */
    @Test
    void testFindByChannelAndRequestSerial_NormalCase_ReturnsFirstRecord() {
        // 准备数据
        String channel = "channel1";
        String requestSerial = "serial1";

        RiskAccountOperationRecord record1 = new RiskAccountOperationRecord()
                .setId(1L)
                .setChannel(channel)
                .setBizSerial(requestSerial)
                .setUpdatedAt(LocalDateTime.now());

        RiskAccountOperationRecord record2 = new RiskAccountOperationRecord()
                .setId(2L)
                .setChannel(channel)
                .setBizSerial(requestSerial)
                .setUpdatedAt(LocalDateTime.now().minusDays(1));

        List<RiskAccountOperationRecord> mockList = Arrays.asList(record1, record2);

        // Mock mapper 返回值
        when(riskAccountOperationRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(mockList);

        // 调用被测方法
        RiskAccountOperationRecord result = repository.findOneByChannelAndSerialAndType(channel, requestSerial, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(record1.getId(), result.getId());
        verify(riskAccountOperationRecordMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * TC002: 查询结果为空 - 返回 null
     */
    @Test
    void testFindByChannelAndRequestSerial_EmptyResult_ReturnsNull() {
        // 准备数据
        String channel = "channel1";
        String requestSerial = "serial1";

        // Mock mapper 返回空列表
        when(riskAccountOperationRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // 调用被测方法
        RiskAccountOperationRecord result = repository.findOneByChannelAndSerialAndType(channel, requestSerial, null, null);

        // 验证结果
        assertNull(result);
        verify(riskAccountOperationRecordMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * TC003: channel 为 null - 返回 null
     */
    @Test
    void testFindByChannelAndRequestSerial_ChannelIsNull_ReturnsNull() {
        String channel = null;
        String requestSerial = "serial1";

        when(riskAccountOperationRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        RiskAccountOperationRecord result = repository.findOneByChannelAndSerialAndType(channel, requestSerial, null, null);

        assertNull(result);
        verify(riskAccountOperationRecordMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * TC004: requestSerial 为 null - 返回 null
     */
    @Test
    void testFindByChannelAndRequestSerial_RequestSerialIsNull_ReturnsNull() {
        String channel = "channel1";
        String requestSerial = null;

        when(riskAccountOperationRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        RiskAccountOperationRecord result = repository.findOneByChannelAndSerialAndType(channel, requestSerial, null, null);

        assertNull(result);
        verify(riskAccountOperationRecordMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }
}
