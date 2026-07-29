package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.mapper.BindCardRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.BindCardRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 绑卡操作mysql测试
 *
 * @author liuchenglong
 * @date 2025-07-01 15:36
 */
@ExtendWith(MockitoExtension.class)
class BindCardRecordRepositoryTest {

    @InjectMocks
    private BindCardRecordRepository repository;
    @Mock
    private BindCardRecordMapper bindCardRecordMapper;

    /**
     * 测试用例：TC01 - 不带任何可选参数的查询
     */
    @Test
    void testFindByChannelAndCuid_NoOptionalParams() {
        // Arrange
        Condition<BindCardRecord> expectedCondition = new Condition<>(BindCardRecord.class);
        expectedCondition.and()
                .andEqual(BindCardRecord::getChannel, "test")
                .andEqual(BindCardRecord::getCuid, "123");

        BindCardRecord bindCardRecord = new BindCardRecord().setChannel("test").setCuid("123");
        when(bindCardRecordMapper.findAllByCondition(expectedCondition)).thenReturn(Collections.singletonList(bindCardRecord));

        // Act
        List<BindCardRecord> result = repository.findByChannelAndCuid("test", "123", null, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bindCardRecordMapper, times(1)).findAllByCondition(expectedCondition);
    }

    /**
     * 测试用例：TC02 - 同时带有 bindCardScene 和 signStatus 的查询
     */
    @Test
    void testFindByChannelAndCuid_WithAllParams() {
        BindCardRecord bindCardRecord = new BindCardRecord().setChannel("test").setCuid("123");
        when(bindCardRecordMapper.findAllByCondition(any())).thenReturn(Collections.singletonList(bindCardRecord));

        // Act
        List<BindCardRecord> result = repository.findByChannelAndCuid("test", "123", BindCardScene.LEND, SignStatus.S);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bindCardRecordMapper, times(1)).findAllByCondition(any());
    }

    /**
     * 测试用例：TC03 - 只有 bindCardScene 的查询
     */
    @Test
    void testFindByChannelAndCuid_OnlyBindCardScene() {

        BindCardRecord bindCardRecord = new BindCardRecord().setChannel("test").setCuid("123");
        when(bindCardRecordMapper.findAllByCondition(any())).thenReturn(Collections.singletonList(bindCardRecord));

        // Act
        List<BindCardRecord> result = repository.findByChannelAndCuid("test", "123", BindCardScene.REPAY, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bindCardRecordMapper, times(1)).findAllByCondition(any());
    }

    /**
     * 测试用例：TC04 - 只有 signStatus 的查询
     */
    @Test
    void testFindByChannelAndCuid_OnlySignStatus() {
        BindCardRecord bindCardRecord = new BindCardRecord().setChannel("test").setCuid("123");
        when(bindCardRecordMapper.findAllByCondition(any())).thenReturn(Collections.singletonList(bindCardRecord));

        // Act
        List<BindCardRecord> result = repository.findByChannelAndCuid("test", "123", null, SignStatus.F);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(bindCardRecordMapper, times(1)).findAllByCondition(any());
    }

    /**
     * 测试用例：TC06 - 存储层抛出异常
     */
    @Test
    void testFindByChannelAndCuid_MapperThrowsException() {

        doThrow(new RuntimeException("DB Error")).when(bindCardRecordMapper).findAllByCondition(any());

        // Act & Assert
        ApiBizException exception = assertThrows(ApiBizException.class, () -> {
            repository.findByChannelAndCuid("test", "123", null, null);
        });

        assertEquals(ResponseEnum.CALL_REPOSITORY_ERROR.getCode(), exception.getCode());
        assertTrue(exception.getErrorMsg().contains("调用存储层异常"));
    }
}
