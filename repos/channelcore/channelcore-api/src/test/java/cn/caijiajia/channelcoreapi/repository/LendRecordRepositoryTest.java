package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.repository.mapper.LendRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.mockito.stubbing.Answer;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LendRecordRepository 单元测试类
 */
class LendRecordRepositoryTest {

    // 被测对象
    @InjectMocks
    private LendRecordRepository lendRecordRepository;

    // Mock依赖
    @Mock
    private LendRecordMapper lendRecordMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试场景：正常查询到一条记录
     */
    @Test
    void testQueryLastByChannelAndUid_Success() {
        // 准备数据
        String uid = "user123";
        String channel = "CHANNEL_A";

        LendRecord record = new LendRecord()
                .setId(1L)
                .setUid(uid)
                .setChannel(channel)
                .setLoanStatus(LendStatus.SUCCESS)
                .setLentTime(LocalDateTime.now());

        List<LendRecord> mockList = Arrays.asList(record);

        // Mock行为
        when(lendRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(mockList);

        // 执行方法
        LendRecord result = lendRecordRepository.queryLastByChannelAndUid(channel, uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(record.getId(), result.getId());
        assertEquals(record.getUid(), result.getUid());
        assertEquals(record.getChannel(), result.getChannel());
        assertEquals(record.getLoanStatus(), result.getLoanStatus());
        assertEquals(record.getLentTime(), result.getLentTime());

    }

    /**
     * 测试场景：未查询到任何记录
     */
    @Test
    void testQueryLastByChannelAndUid_NoRecordFound() {
        // 准备数据
        String uid = "user123";
        String channel = "CHANNEL_A";

        // Mock行为
        when(lendRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // 执行方法
        LendRecord result = lendRecordRepository.queryLastByChannelAndUid(channel, uid);

        // 验证结果
        assertNull(result);
    }

    /**
     * 测试场景：mapper 抛出异常
     */
    @Test
    void testQueryLastByChannelAndUid_MapperThrowsException() {
        // 准备数据
        String uid = "user123";
        String channel = "CHANNEL_A";

        // Mock行为
        when(lendRecordMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenThrow(new RuntimeException("数据库异常"));

        // 执行方法并验证异常
        assertThrows(RuntimeException.class, () -> {
            lendRecordRepository.queryLastByChannelAndUid(channel, uid);
        });
    }
}
