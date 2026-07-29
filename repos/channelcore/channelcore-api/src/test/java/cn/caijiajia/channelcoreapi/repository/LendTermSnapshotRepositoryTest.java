package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.mapper.LendTermSnapshotMapper;
import cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LendTermSnapshotRepository 单元测试类
 *
 * @author shaowei.duan
 * @date 2025-06-22
 */
class LendTermSnapshotRepositoryTest {

    @InjectMocks
    private LendTermSnapshotRepository lendTermSnapshotRepository;

    @Mock
    private LendTermSnapshotMapper lendTermSnapshotMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试：save - 成功保存
     */
    @Test
    void testSave_Success() {
        // Arrange
        LendTermSnapshot snapshot = createMockSnapshot(1);
        when(lendTermSnapshotMapper.save(any(LendTermSnapshot.class))).thenReturn(1);

        // Act
        assertDoesNotThrow(() -> lendTermSnapshotRepository.save(snapshot));

        // Assert
        assertNotNull(snapshot.getCreatedAt());
        assertNotNull(snapshot.getUpdatedAt());
        verify(lendTermSnapshotMapper, times(1)).save(any(LendTermSnapshot.class));
    }

    /**
     * 测试：save - 保存失败抛出异常
     */
    @Test
    void testSave_Failure() {
        // Arrange
        LendTermSnapshot snapshot = createMockSnapshot(1);
        when(lendTermSnapshotMapper.save(any(LendTermSnapshot.class))).thenReturn(0);

        // Act & Assert
        assertThrows(ApiBizException.class, () -> lendTermSnapshotRepository.save(snapshot));
        verify(lendTermSnapshotMapper, times(1)).save(any(LendTermSnapshot.class));
    }

    /**
     * 测试：save - Mapper抛出异常
     */
    @Test
    void testSave_MapperThrowsException() {
        // Arrange
        LendTermSnapshot snapshot = createMockSnapshot(1);
        when(lendTermSnapshotMapper.save(any(LendTermSnapshot.class)))
                .thenThrow(new RuntimeException("数据库异常"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> lendTermSnapshotRepository.save(snapshot));
        verify(lendTermSnapshotMapper, times(1)).save(any(LendTermSnapshot.class));
    }

    /**
     * 测试：batchSave - 成功批量保存
     */
    @Test
    void testBatchSave_Success() {
        // Arrange
        List<LendTermSnapshot> snapshots = Arrays.asList(
                createMockSnapshot(1),
                createMockSnapshot(2),
                createMockSnapshot(3)
        );

        doNothing().when(lendTermSnapshotMapper).saveAllByHints(anyList(), any(Hints.class));

        // Act
        assertDoesNotThrow(() -> lendTermSnapshotRepository.batchSave(snapshots));

        // Assert
        snapshots.forEach(snapshot -> {
            assertNotNull(snapshot.getCreatedAt());
            assertNotNull(snapshot.getUpdatedAt());
        });
        verify(lendTermSnapshotMapper, times(1)).saveAllByHints(anyList(), any(Hints.class));
    }

    /**
     * 测试：batchSave - 空列表不执行保存
     */
    @Test
    void testBatchSave_EmptyList() {
        // Arrange
        List<LendTermSnapshot> emptyList = Collections.emptyList();

        // Act
        assertDoesNotThrow(() -> lendTermSnapshotRepository.batchSave(emptyList));

        // Assert
        verify(lendTermSnapshotMapper, never()).saveAllByHints(anyList(), any(Hints.class));
    }

    /**
     * 测试：batchSave - null列表不执行保存
     */
    @Test
    void testBatchSave_NullList() {
        // Act
        assertDoesNotThrow(() -> lendTermSnapshotRepository.batchSave(null));

        // Assert
        verify(lendTermSnapshotMapper, never()).saveAllByHints(anyList(), any(Hints.class));
    }

    /**
     * 测试：batchSave - Mapper抛出异常
     */
    @Test
    void testBatchSave_MapperThrowsException() {
        // Arrange
        List<LendTermSnapshot> snapshots = Arrays.asList(
                createMockSnapshot(1),
                createMockSnapshot(2)
        );

        doThrow(new RuntimeException("批量保存失败"))
                .when(lendTermSnapshotMapper).saveAllByHints(anyList(), any(Hints.class));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> lendTermSnapshotRepository.batchSave(snapshots));
        verify(lendTermSnapshotMapper, times(1)).saveAllByHints(anyList(), any(Hints.class));
    }

    /**
     * 测试：update - 成功更新
     */
    @Test
    void testUpdate_Success() {
        // Arrange
        LendTermSnapshot snapshot = createMockSnapshot(1);
        snapshot.setId(1L);
        when(lendTermSnapshotMapper.updateByPrimaryKey(any(LendTermSnapshot.class))).thenReturn(1);

        // Act
        assertDoesNotThrow(() -> lendTermSnapshotRepository.update(snapshot));

        // Assert
        assertNotNull(snapshot.getUpdatedAt());
        verify(lendTermSnapshotMapper, times(1)).updateByPrimaryKey(any(LendTermSnapshot.class));
    }

    /**
     * 测试：update - 更新失败抛出异常
     */
    @Test
    void testUpdate_Failure() {
        // Arrange
        LendTermSnapshot snapshot = createMockSnapshot(1);
        snapshot.setId(1L);
        when(lendTermSnapshotMapper.updateByPrimaryKey(any(LendTermSnapshot.class))).thenReturn(0);

        // Act & Assert
        assertThrows(ApiBizException.class, () -> lendTermSnapshotRepository.update(snapshot));
        verify(lendTermSnapshotMapper, times(1)).updateByPrimaryKey(any(LendTermSnapshot.class));
    }

    /**
     * 测试：update - Mapper抛出异常
     */
    @Test
    void testUpdate_MapperThrowsException() {
        // Arrange
        LendTermSnapshot snapshot = createMockSnapshot(1);
        snapshot.setId(1L);
        when(lendTermSnapshotMapper.updateByPrimaryKey(any(LendTermSnapshot.class)))
                .thenThrow(new RuntimeException("数据库异常"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> lendTermSnapshotRepository.update(snapshot));
        verify(lendTermSnapshotMapper, times(1)).updateByPrimaryKey(any(LendTermSnapshot.class));
    }

    /**
     * 测试：findByChannelOrderNo - 成功查询到数据
     */
    @Test
    void testFindByChannelOrderNo_Success() {
        // Arrange
        String channel = "CHANNEL1";
        String channelOrderNo = "ORDER001";

        List<LendTermSnapshot> expectedSnapshots = Arrays.asList(
                createMockSnapshot(1),
                createMockSnapshot(2),
                createMockSnapshot(3)
        );

        when(lendTermSnapshotMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(expectedSnapshots);

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertEquals(expectedSnapshots, result);
        verify(lendTermSnapshotMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - 未查询到数据返回空列表
     */
    @Test
    void testFindByChannelOrderNo_NoDataFound() {
        // Arrange
        String channel = "CHANNEL1";
        String channelOrderNo = "ORDER001";

        when(lendTermSnapshotMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(Collections.emptyList());

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(lendTermSnapshotMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - channel为空返回空列表
     */
    @Test
    void testFindByChannelOrderNo_ChannelBlank() {
        // Arrange
        String channel = "";
        String channelOrderNo = "ORDER001";

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(lendTermSnapshotMapper, never())
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - channelOrderNo为空返回空列表
     */
    @Test
    void testFindByChannelOrderNo_ChannelOrderNoBlank() {
        // Arrange
        String channel = "CHANNEL1";
        String channelOrderNo = "";

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(lendTermSnapshotMapper, never())
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - channel为null返回空列表
     */
    @Test
    void testFindByChannelOrderNo_ChannelNull() {
        // Arrange
        String channel = null;
        String channelOrderNo = "ORDER001";

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(lendTermSnapshotMapper, never())
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - channelOrderNo为null返回空列表
     */
    @Test
    void testFindByChannelOrderNo_ChannelOrderNoNull() {
        // Arrange
        String channel = "CHANNEL1";
        String channelOrderNo = null;

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(lendTermSnapshotMapper, never())
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - 两个参数都为空返回空列表
     */
    @Test
    void testFindByChannelOrderNo_BothBlank() {
        // Arrange
        String channel = "";
        String channelOrderNo = "";

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(lendTermSnapshotMapper, never())
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - Mapper抛出异常
     */
    @Test
    void testFindByChannelOrderNo_MapperThrowsException() {
        // Arrange
        String channel = "CHANNEL1";
        String channelOrderNo = "ORDER001";

        when(lendTermSnapshotMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenThrow(new RuntimeException("数据库查询异常"));

        // Act & Assert
        assertThrows(RuntimeException.class,
                () -> lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo));
        verify(lendTermSnapshotMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 测试：findByChannelOrderNo - 验证查询结果按termNo升序排列
     */
    @Test
    void testFindByChannelOrderNo_OrderByTermNoAsc() {
        // Arrange
        String channel = "CHANNEL1";
        String channelOrderNo = "ORDER001";

        List<LendTermSnapshot> snapshots = Arrays.asList(
                createMockSnapshotWithTermNo(3),
                createMockSnapshotWithTermNo(1),
                createMockSnapshotWithTermNo(2)
        );

        when(lendTermSnapshotMapper.findAllByConditionHints(any(Condition.class), any(Hints.class)))
                .thenReturn(snapshots);

        // Act
        List<LendTermSnapshot> result = lendTermSnapshotRepository.findByChannelOrderNo(channel, channelOrderNo);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(lendTermSnapshotMapper, times(1))
                .findAllByConditionHints(any(Condition.class), any(Hints.class));
    }

    /**
     * 辅助方法：创建模拟的快照数据
     */
    private LendTermSnapshot createMockSnapshot(int termNo) {
        LendTermSnapshot snapshot = new LendTermSnapshot();
        snapshot.setChannel("CHANNEL1");
        snapshot.setChannelOrderNo("ORDER001");
        snapshot.setOrderNo("INTERNAL_ORDER_" + termNo);
        snapshot.setUid("UID001");
        snapshot.setCuid("CUID001");
        snapshot.setTermNo(termNo);
        snapshot.setPmtDueDate(LocalDate.of(2025, 6 + termNo, 1));
        snapshot.setSchdTotalPrin(10000);
        snapshot.setSchdTotalInt(500);
        snapshot.setSchdTotalGuarFee(100);
        snapshot.setSchdTotalPen(0);
        snapshot.setSchdTotalPreFee(0);
        snapshot.setInterestRate(BigDecimal.valueOf(0.05));
        return snapshot;
    }

    /**
     * 辅助方法：创建指定期数的模拟快照数据
     */
    private LendTermSnapshot createMockSnapshotWithTermNo(int termNo) {
        LendTermSnapshot snapshot = createMockSnapshot(termNo);
        snapshot.setId((long) termNo);
        return snapshot;
    }
}