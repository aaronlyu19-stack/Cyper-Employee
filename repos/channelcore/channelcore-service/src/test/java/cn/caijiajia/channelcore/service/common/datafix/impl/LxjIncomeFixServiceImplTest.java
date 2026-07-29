package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.service.common.delegator.ApplyCenterDelegator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author lianting
 * @date 2025/07/04 17:45
 */
public class LxjIncomeFixServiceImplTest {

    @InjectMocks
    private LxjIncomeFixServiceImpl lxjIncomeFixServiceImpl;

    @Mock
    private ApplyCenterDelegator applyCenterDelegator;

    @Mock
    private UserApplyLogWrapMapper userApplyLogWrapMapper;

    /**
     * 初始化测试环境
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.initMocks(this);

        // 设置applyCenterDelegator到被测服务中
        try {
            lxjIncomeFixServiceImpl = new LxjIncomeFixServiceImpl();
            ReflectionTestUtils.setField(lxjIncomeFixServiceImpl, "applyCenterDelegator", applyCenterDelegator);
        } catch (Exception e) {
            fail("初始化applyCenterDelegator失败: " + e.getMessage());
        }
    }

    /**
     * 测试正常情况下的fixByJob方法
     * 输入：包含一个修复项的有效数据
     */
    @Test
    void testFixByJob_WithSingleValidItem() {
        String testData = "{\"fixType\":\"FIX_LXJ_APPLY_INCOME\",\"fixBy\":\"JOB\",\"fixData\":[{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"channel\":\"LXJ\",\"income\":\"4500\"}]}";

        doNothing().when(applyCenterDelegator).supplementInformation(any(CustomerReq.class));

        assertDoesNotThrow(() -> lxjIncomeFixServiceImpl.fixByJob(testData));

        verify(applyCenterDelegator, times(1)).supplementInformation(any(CustomerReq.class));
    }

    /**
     * 测试fixByJob方法处理多个修复项的情况
     */
    @Test
    void testFixByJob_WithMultipleItems() {
        String testData = "{\"fixType\":\"FIX_LXJ_APPLY_INCOME\",\"fixBy\":\"JOB\",\"fixData\":[{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"channel\":\"LXJ\",\"income\":\"4500\"},{\"uid\":\"another-uid\",\"channel\":\"OTHER\",\"income\":\"5500\"}]}";

        doNothing().when(applyCenterDelegator).supplementInformation(any(CustomerReq.class));

        assertDoesNotThrow(() -> lxjIncomeFixServiceImpl.fixByJob(testData));

        verify(applyCenterDelegator, times(2)).supplementInformation(any(CustomerReq.class));
    }

    /**
     * 测试空输入的情况
     */
    @Test
    void testFixByJob_WithEmptyInput() {
        assertDoesNotThrow(() -> lxjIncomeFixServiceImpl.fixByJob(null));
        verify(applyCenterDelegator, never()).supplementInformation(any(CustomerReq.class));

        assertDoesNotThrow(() -> lxjIncomeFixServiceImpl.fixByJob(""));
        verify(applyCenterDelegator, never()).supplementInformation(any(CustomerReq.class));
    }


    /**
     * 测试异常情况下的日志记录（通过验证是否抛出异常）
     */
    @Test
    void testFixByJob_ExceptionHandling() {
        String testData = "{\"fixType\":\"FIX_LXJ_APPLY_INCOME\",\"fixBy\":\"JOB\",\"fixData\":[{\"uid\":\"3a600b60-2df4-4f0e-9a11-8e7b00b9120c\",\"channel\":\"LXJ\",\"income\":\"4500\"}]}";

        doThrow(new RuntimeException("模拟异常")).when(applyCenterDelegator).supplementInformation(any(CustomerReq.class));

        assertDoesNotThrow(() -> lxjIncomeFixServiceImpl.fixByJob(testData));
        // 可以添加日志验证，但由于日志是静态成员且没有mock，这里只验证不抛出异常
    }



}