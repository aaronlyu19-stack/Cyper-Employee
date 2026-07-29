package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.AuditStatusCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：风险审核注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class AuditStatusCheckServiceTest {

    @Mock
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @InjectMocks
    private AuditStatusCheckService auditStatusCheckService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_NoUnfinishedAudits() {
        // 准备测试数据
        String uid = "testUid";
        Integer unfinishedNum = 0;

        // 模拟Feign客户端行为
        when(riskbizcoreFeignClient.unfinishedNum(uid)).thenReturn(unfinishedNum);

        // 执行测试
        SystemCheckResult result = auditStatusCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.AUDIT_STATUS, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(riskbizcoreFeignClient, times(1)).unfinishedNum(uid);
    }

    @Test
    void testCheckClose_WithUnfinishedAudits() {
        // 准备测试数据
        String uid = "testUid";
        Integer unfinishedNum = 5;

        // 模拟Feign客户端行为
        when(riskbizcoreFeignClient.unfinishedNum(uid)).thenReturn(unfinishedNum);

        // 执行测试
        SystemCheckResult result = auditStatusCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.AUDIT_STATUS, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertNotNull(result.getDetail());

        CloseCheckDetail detail = result.getDetail();
        assertEquals(unfinishedNum, detail.getUnfinishedAuditNum());

        // 验证Feign客户端被调用
        verify(riskbizcoreFeignClient, times(1)).unfinishedNum(uid);
    }

    @Test
    void testCheckClose_NullResponseFromFeignClient() {
        // 准备测试数据
        String uid = "testUid";

        // 模拟Feign客户端返回null
        when(riskbizcoreFeignClient.unfinishedNum(uid)).thenReturn(null);

        // 执行测试
        SystemCheckResult result = auditStatusCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.AUDIT_STATUS, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(riskbizcoreFeignClient, times(1)).unfinishedNum(uid);
    }

    @Test
    void testCheckClose_FeignClientException() {
        // 准备测试数据
        String uid = "testUid";
        RuntimeException exception = new RuntimeException("Feign client error");

        // 模拟Feign客户端抛出异常
        when(riskbizcoreFeignClient.unfinishedNum(uid)).thenThrow(exception);

        // 执行测试
        SystemCheckResult result = auditStatusCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.AUDIT_STATUS, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertEquals(exception, result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(riskbizcoreFeignClient, times(1)).unfinishedNum(uid);
    }

    @Test
    void testGetSystemType() {
        // 执行测试
        InternalCheckSystemEnum systemType = auditStatusCheckService.getSystemType();

        // 验证结果
        assertEquals(InternalCheckSystemEnum.AUDIT_STATUS, systemType);
    }
}
