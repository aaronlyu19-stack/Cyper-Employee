package cn.caijiajia.channelcoreapi.job;

import cn.caijiajia.channelcoreapi.api.job.recon.AccountReconFileJob;
import cn.caijiajia.channelcoreapi.constants.file.TradeBatchFileType;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * AccountReconFileJob 单元测试类
 *
 * @author liuchenglong
 * @date 2025-06-05 10:22
 */
class AccountReconFileJobTest {

    /**
     * 测试 getFileType() 方法是否正确返回 ACCOUNT_FILE 枚举值
     */
    @Test
    void testGetFileType_shouldReturnAccountFile() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        // Arrange: 创建被测类实例
        AccountReconFileJob job = new AccountReconFileJob();
        Method method = AccountReconFileJob.class.getDeclaredMethod("getFileType");
        method.setAccessible(true);

        // Act: 调用被测方法
        TradeBatchFileType result = (TradeBatchFileType) method.invoke(job);

        // Assert: 验证返回值是否为 ACCOUNT_FILE
        assertEquals(TradeBatchFileType.ACCOUNT_FILE, result, "getFileType 应返回 ACCOUNT_FILE");
    }
}
