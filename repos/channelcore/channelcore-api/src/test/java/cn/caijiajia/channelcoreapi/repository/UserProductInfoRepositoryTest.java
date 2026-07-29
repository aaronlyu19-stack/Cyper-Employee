package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.UserProductInfoMapper;
import cn.caijiajia.channelcoreapi.repository.po.UserProductInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UserProductInfoRepository 单元测试类
 *
 * @author wangtaotao
 * @date 2025/12/2
 */
public class UserProductInfoRepositoryTest {

    @InjectMocks
    private UserProductInfoRepository repository;

    @Mock
    private UserProductInfoMapper userProductInfoMapper;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ==================== findAllByUid 方法测试 ====================

    /**
     * 测试场景：findAllByUid - 成功查询到多条记录
     */
    @Test
    public void testFindAllByUid_Success_MultipleRecords() {
        // 准备数据
        String uid = "user123";
        UserProductInfo record1 = new UserProductInfo();
        record1.setId(1L);
        record1.setUid(uid);
        record1.setChannel("CHANNEL_A");
        record1.setLawId("LAW001");

        UserProductInfo record2 = new UserProductInfo();
        record2.setId(2L);
        record2.setUid(uid);
        record2.setChannel("CHANNEL_B");
        record2.setLawId("LAW002");

        List<UserProductInfo> expectedList = Arrays.asList(record1, record2);

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(expectedList);

        // 执行方法
        List<UserProductInfo> result = repository.findAllByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(record1.getId(), result.get(0).getId());
        assertEquals(record2.getId(), result.get(1).getId());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findAllByUid - 成功查询到一条记录
     */
    @Test
    public void testFindAllByUid_Success_SingleRecord() {
        // 准备数据
        String uid = "user123";
        UserProductInfo userProductInfo = new UserProductInfo();
        userProductInfo.setId(1L);
        userProductInfo.setUid(uid);
        userProductInfo.setChannel("CHANNEL_A");
        userProductInfo.setLawId("LAW001");

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.singletonList(userProductInfo));

        // 执行方法
        List<UserProductInfo> result = repository.findAllByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(userProductInfo.getId(), result.get(0).getId());
        assertEquals(userProductInfo.getUid(), result.get(0).getUid());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findAllByUid - 未查询到记录
     */
    @Test
    public void testFindAllByUid_NoRecordFound() {
        // 准备数据
        String uid = "user999";

        // Mock行为 - 返回空列表
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        // 执行方法
        List<UserProductInfo> result = repository.findAllByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findAllByUid - uid为null
     */
    @Test
    public void testFindAllByUid_NullUid() {
        // 执行方法
        List<UserProductInfo> result = repository.findAllByUid(null);

        // 验证结果 - 应该返回空列表
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证交互 - 不应该调用mapper
        verify(userProductInfoMapper, never()).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findAllByUid - uid为空字符串
     */
    @Test
    public void testFindAllByUid_EmptyUid() {
        // 执行方法
        List<UserProductInfo> result = repository.findAllByUid("");

        // 验证结果 - 应该返回空列表
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证交互 - 不应该调用mapper
        verify(userProductInfoMapper, never()).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findAllByUid - uid为空白字符串
     */
    @Test
    public void testFindAllByUid_BlankUid() {
        // 执行方法
        List<UserProductInfo> result = repository.findAllByUid("   ");

        // 验证结果 - 应该返回空列表
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证交互 - 不应该调用mapper
        verify(userProductInfoMapper, never()).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findAllByUid - mapper抛出异常
     */
    @Test
    public void testFindAllByUid_MapperThrowsException() {
        // 准备数据
        String uid = "user123";

        // Mock行为 - 抛出数据库异常
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenThrow(new RuntimeException("数据库连接异常"));

        // 执行方法并验证异常
        RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
                () -> repository.findAllByUid(uid));
        assertEquals("数据库连接异常", exception.getMessage());
    }

    // ==================== findOneByUid 方法测试 ====================

    /**
     * 测试场景：根据uid查询用户信息 - 成功查询到一条记录
     */
    @Test
    public void testFindOneByUid_Success() {
        // 准备数据
        String uid = "user123";
        UserProductInfo userProductInfo = new UserProductInfo();
        userProductInfo.setId(1L);
        userProductInfo .setUid(uid);
        userProductInfo.setChannel("CHANNEL_A");
        userProductInfo.setLawId("LAW001");
        userProductInfo.setAuditStatus("APPROVED");
        userProductInfo.setAuditAt(LocalDateTime.now());
        userProductInfo .setDefaultRepayCard("6222021234567890");
        userProductInfo.setDefaultRepayCardBankName("工商银行");
        userProductInfo.setDefaultLendCard("6222029876543210");
        userProductInfo.setCreatedAt(LocalDateTime.now());
        userProductInfo.setUpdatedAt(LocalDateTime.now());

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.singletonList(userProductInfo));

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(userProductInfo.getId(), result.getId());
        assertEquals(userProductInfo.getUid(), result.getUid());
        assertEquals(userProductInfo.getChannel(), result.getChannel());
        assertEquals(userProductInfo.getLawId(), result.getLawId());
        assertEquals(userProductInfo.getAuditStatus(), result.getAuditStatus());
        assertEquals(userProductInfo.getDefaultRepayCard(), result.getDefaultRepayCard());
        assertEquals(userProductInfo.getDefaultLendCard(), result.getDefaultLendCard());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：根据uid查询用户信息 - 查询到多条记录时返回第一条
     */
    @Test
    public void testFindOneByUid_MultipleRecords_ReturnsFirst() {
        // 准备数据
        String uid = "user123";
        UserProductInfo firstRecord = new UserProductInfo();
        firstRecord.setId(1L);
        firstRecord.setUid(uid);
        firstRecord.setChannel("CHANNEL_A");
        firstRecord.setLawId("LAW001");
        firstRecord.setCreatedAt(LocalDateTime.now());

        UserProductInfo secondRecord = new UserProductInfo();
        secondRecord.setId(2L);
        secondRecord.setUid(uid);
        secondRecord.setChannel("CHANNEL_B");
        secondRecord.setLawId("LAW002");
        secondRecord.setCreatedAt(LocalDateTime.now().minusDays(1));

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Arrays.asList(firstRecord, secondRecord));

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果 - 应该返回第一条记录
        assertNotNull(result);
        assertEquals(firstRecord.getId(), result.getId());
        assertEquals(firstRecord.getLawId(), result.getLawId());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景:根据uid查询用户信息 - 未查询到任何记录
     */
    @Test
    public void testFindOneByUid_NoRecordFound() {
        // 准备数据
        String uid = "user999";

        // Mock行为 - 返回空列表
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果 - 应该返回null
        assertNull(result);

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：根据uid查询用户信息 - mapper返回null
     */
    @Test
    public void testFindOneByUid_MapperReturnsNull() {
        // 准备数据
        String uid = "user999";

        // Mock行为 - 返回null
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(null);

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果 - 应该返回null
        assertNull(result);

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：根据uid查询用户信息 - mapper抛出异常
     */
    @Test
    public void testFindOneByUid_MapperThrowsException() {
        // 准备数据
        String uid = "user123";

        // Mock行为 - 抛出数据库异常
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenThrow(new RuntimeException("数据库连接异常"));

        // 执行方法并验证异常
        RuntimeException exception = Assertions.assertThrows(RuntimeException.class,
                () -> repository.findOneByUid(uid));
        assertEquals("数据库连接异常", exception.getMessage());
    }

    /**
     * 测试场景：验证查询条件的正确性
     */
    @Test
    public void testFindOneByUid_VerifyCondition() {
        // 准备数据
        String uid = "user123";

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.emptyList());

        // 执行方法
        repository.findOneByUid(uid);

        // 验证交互 - 确保调用了findAllByCondition方法
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：测试所有字段的完整性
     */
    @Test
    public void testFindOneByUid_AllFields() {
        // 准备数据
        String uid = "user123";
        LocalDateTime now = LocalDateTime.now();

        UserProductInfo userProductInfo = new UserProductInfo();
        userProductInfo.setId(100L);
        userProductInfo.setUid(uid);
        userProductInfo.setLawId("LAW20251202001");
        userProductInfo.setChannel("JD");
        userProductInfo.setAuditStatus("APPROVED");
        userProductInfo.setAuditAt(now.minusHours(2));
        userProductInfo.setRefuseReason(null);
        userProductInfo.setDefaultRepayCard("6222021234567890");
        userProductInfo.setDefaultRepayCardBankName("中国工商银行");
        userProductInfo.setDefaultLendCard("6222029876543210");
        userProductInfo.setCreatedAt(now.minusDays(1));
        userProductInfo.setUpdatedAt(now);
        userProductInfo.setExtInfo("{\"key\":\"value\"}");

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.singletonList(userProductInfo));

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证所有字段
        assertNotNull(result);
        assertEquals(Long.valueOf(100L), result.getId());
        assertEquals(uid, result.getUid());
        assertEquals("LAW20251202001", result.getLawId());
        assertEquals("JD", result.getChannel());
        assertEquals("APPROVED", result.getAuditStatus());
        assertEquals(now.minusHours(2), result.getAuditAt());
        assertNull(result.getRefuseReason());
        assertEquals("6222021234567890", result.getDefaultRepayCard());
        assertEquals("中国工商银行", result.getDefaultRepayCardBankName());
        assertEquals("6222029876543210", result.getDefaultLendCard());
        assertEquals(now.minusDays(1), result.getCreatedAt());
        assertEquals(now, result.getUpdatedAt());
        assertEquals("{\"key\":\"value\"}", result.getExtInfo());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：测试被拒绝的审批记录
     */
    @Test
    public void testFindOneByUid_RejectedAudit() {
        // 准备数据
        String uid = "user456";
        UserProductInfo rejectedInfo = new UserProductInfo();
        rejectedInfo.setId(2L);
        rejectedInfo.setUid(uid);
        rejectedInfo.setChannel("ZA");
        rejectedInfo.setLawId("LAW002");
        rejectedInfo.setAuditStatus("REJECTED");
        rejectedInfo.setRefuseReason("信用评分不足");
        rejectedInfo.setAuditAt(LocalDateTime.now());
        rejectedInfo.setCreatedAt(LocalDateTime.now());
        rejectedInfo.setUpdatedAt(LocalDateTime.now());

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.singletonList(rejectedInfo));

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals("REJECTED", result.getAuditStatus());
        assertEquals("信用评分不足", result.getRefuseReason());
        assertNull(result.getDefaultRepayCard());
        assertNull(result.getDefaultLendCard());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findOneByUid - uid为null (参数校验)
     */
    @Test
    public void testFindOneByUid_NullUid() {
        // 执行方法
        UserProductInfo result = repository.findOneByUid(null);

        // 验证结果 - 应该返回null
        assertNull(result);

        // 验证交互 - 不应该调用mapper
        verify(userProductInfoMapper, never()).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findOneByUid - uid为空字符串 (参数校验)
     */
    @Test
    public void testFindOneByUid_EmptyUid() {
        // 执行方法
        UserProductInfo result = repository.findOneByUid("");

        // 验证结果 - 应该返回null
        assertNull(result);

        // 验证交互 - 不应该调用mapper
        verify(userProductInfoMapper, never()).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findOneByUid - uid为空白字符串 (参数校验)
     */
    @Test
    public void testFindOneByUid_BlankUid() {
        // 执行方法
        UserProductInfo result = repository.findOneByUid("   ");

        // 验证结果 - 应该返回null
        assertNull(result);

        // 验证交互 - 不应该调用mapper
        verify(userProductInfoMapper, never()).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findOneByUid - 验证调用了findAllByUid方法
     */
    @Test
    public void testFindOneByUid_CallsFindAllByUid() {
        // 准备数据
        String uid = "user123";
        UserProductInfo userProductInfo = new UserProductInfo();
        userProductInfo.setId(1L);
        userProductInfo.setUid(uid);
        userProductInfo.setChannel("CHANNEL_A");

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.singletonList(userProductInfo));

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(userProductInfo.getId(), result.getId());

        // 验证交互 - findOneByUid内部应该调用findAllByUid,进而调用mapper
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }

    /**
     * 测试场景：findOneByUid - uid包含特殊字符 (边界场景)
     */
    @Test
    public void testFindOneByUid_SpecialCharacters() {
        // 准备数据 - uid包含特殊字符
        String uid = "user-123_test@domain.com";
        UserProductInfo userProductInfo = new UserProductInfo();
        userProductInfo.setId(1L);
        userProductInfo.setUid(uid);

        // Mock行为
        when(userProductInfoMapper.findAllByCondition(any(Condition.class)))
                .thenReturn(Collections.singletonList(userProductInfo));

        // 执行方法
        UserProductInfo result = repository.findOneByUid(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(uid, result.getUid());

        // 验证交互
        verify(userProductInfoMapper, times(1)).findAllByCondition(any(Condition.class));
    }
}