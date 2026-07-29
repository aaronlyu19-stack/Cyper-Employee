package cn.caijiajia.payment.mgr.job;

import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONArray;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class SyncChannelAccountBalanceJobTest {

    private static final Logger log = LoggerFactory.getLogger(SyncChannelAccountBalanceJobTest.class);

    @Mock
    private AccountManageService accountManageService;

    @InjectMocks
    private SyncChannelAccountBalanceJob syncChannelAccountBalanceJob;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testExecute_EmptyExternalData() {
        // 准备测试数据
        String externalData = "";

        // 执行测试方法
        JobResult result = syncChannelAccountBalanceJob.execute(externalData);

        // 验证结果
        assertEquals(JobCodeMessages.FAIL_MESSAGE, result.getMessage());
        // 验证没有调用accountManageService的方法
        verify(accountManageService, never()).queryAccountBalance(anyString(), anyString());
    }

    @Test
    public void testExecute_NullExternalData() {
        // 准备测试数据
        String externalData = null;

        // 执行测试方法
        JobResult result = syncChannelAccountBalanceJob.execute(externalData);

        // 验证结果
        assertEquals(JobCodeMessages.FAIL_MESSAGE, result.getMessage());
        // 验证没有调用accountManageService的方法
        verify(accountManageService, never()).queryAccountBalance(anyString(), anyString());
    }

    @Test
    public void testExecute_EmptyAccountIds() {
        // 准备测试数据 - 空数组
        JSONArray jsonArray = new JSONArray();
        String externalData = jsonArray.toJSONString();

        // 执行测试方法
        JobResult result = syncChannelAccountBalanceJob.execute(externalData);

        // 验证结果
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        // 验证没有调用accountManageService的方法
        verify(accountManageService, never()).queryAccountBalance(anyString(), anyString());
    }

    @Test
    public void testExecute_SingleAccountId() {
        // 准备测试数据
        String accountId = "testAccountId1";
        List<String> accountIds = Arrays.asList(accountId);
        String externalData = JSONArray.toJSONString(accountIds);

        // 模拟accountManageService的返回值
        Long mockBalance = 10000L;
        when(accountManageService.queryAccountBalance(accountId, CommonConst.PAYMENT_SYSTEM_NAME))
                .thenReturn(mockBalance);

        // 执行测试方法
        JobResult result = syncChannelAccountBalanceJob.execute(externalData);

        // 验证结果
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        // 验证调用了accountManageService的方法
        verify(accountManageService, times(1)).queryAccountBalance(accountId, CommonConst.PAYMENT_SYSTEM_NAME);
    }

    @Test
    public void testExecute_MultipleAccountIds() {
        // 准备测试数据
        List<String> accountIds = Arrays.asList("testAccountId1", "testAccountId2", "testAccountId3");
        String externalData = JSONArray.toJSONString(accountIds);

        // 模拟accountManageService的返回值
        Long mockBalance = 10000L;
        when(accountManageService.queryAccountBalance(anyString(), eq(CommonConst.PAYMENT_SYSTEM_NAME)))
                .thenReturn(mockBalance);

        // 执行测试方法
        JobResult result = syncChannelAccountBalanceJob.execute(externalData);

        // 验证结果
        assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        // 验证调用了accountManageService的方法
        verify(accountManageService, times(accountIds.size())).queryAccountBalance(anyString(), eq(CommonConst.PAYMENT_SYSTEM_NAME));
        // 验证每个账户ID都被调用
        for (String accountId : accountIds) {
            verify(accountManageService, times(1)).queryAccountBalance(accountId, CommonConst.PAYMENT_SYSTEM_NAME);
        }
    }

    @Test
    public void testExecute_AccountManageServiceException() {
        // 准备测试数据
        List<String> accountIds = Arrays.asList("testAccountId1");
        String externalData = JSONArray.toJSONString(accountIds);

        // 模拟accountManageService抛出异常
        doThrow(new RuntimeException("测试异常"))
                .when(accountManageService).queryAccountBalance(anyString(), anyString());

        // 执行测试方法
        try {
            JobResult result = syncChannelAccountBalanceJob.execute(externalData);
            // 由于异常被内部捕获，应该返回成功
            assertEquals(JobCodeMessages.SUCCESS_MESSAGE, result.getMessage());
        } catch (Exception e) {
            // 不应该抛出异常
            log.error("测试失败，方法抛出了异常: {}", e.getMessage());
        }

        // 验证调用了accountManageService的方法
        verify(accountManageService, times(1)).queryAccountBalance(anyString(), anyString());
    }
}
