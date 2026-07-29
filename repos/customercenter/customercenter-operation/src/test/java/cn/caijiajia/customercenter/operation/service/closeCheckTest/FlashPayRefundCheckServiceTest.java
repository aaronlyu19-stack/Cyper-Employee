package cn.caijiajia.customercenter.operation.service.closeCheckTest;

import cn.caijiajia.customercenter.operation.bo.close.SystemCheckResult;
import cn.caijiajia.customercenter.operation.enums.InternalCheckSystemEnum;
import cn.caijiajia.customercenter.operation.service.close.FlashPayRefundCheckService;
import cn.caijiajia.customeroperation.common.resp.CloseCheckDetail;
import cn.caijiajia.tradeorder.common.resp.refund.RefundCheckResp;
import cn.caijiajia.tradeorder.feignclient.RefundOrderFeignClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 功能描述：还享花退款注销校验单元测试
 *
 * @author 陈敬轩
 * @date 2025/8/3 17:08
 */
class FlashPayRefundCheckServiceTest {

    @Mock
    private RefundOrderFeignClient refundOrderFeignClient;

    @InjectMocks
    private FlashPayRefundCheckService flashPayRefundCheckService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCheckClose_RefundCheckPassed() {
        // 准备测试数据
        String uid = "testUid";
        RefundCheckResp refundCheckResp = new RefundCheckResp();
        refundCheckResp.setPassed(Boolean.TRUE);

        // 模拟Feign客户端行为
        when(refundOrderFeignClient.dcpRefundCheck(uid)).thenReturn(refundCheckResp);

        // 执行测试
        SystemCheckResult result = flashPayRefundCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.FLASH_PAY_REFUND, result.getSystemType());
        assertTrue(result.isPassed());
        assertNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(refundOrderFeignClient, times(1)).dcpRefundCheck(uid);
    }

    @Test
    void testCheckClose_RefundCheckNotPassed() {
        // 准备测试数据
        String uid = "testUid";
        List<String> refundOrderNos = Arrays.asList("RF001", "RF002");
        Long refundAmount = 1000L;

        RefundCheckResp refundCheckResp = new RefundCheckResp();
        refundCheckResp.setPassed(Boolean.FALSE);
        refundCheckResp.setRefundOrderNos(refundOrderNos);
        refundCheckResp.setRefundAmount(refundAmount);

        // 模拟Feign客户端行为
        when(refundOrderFeignClient.dcpRefundCheck(uid)).thenReturn(refundCheckResp);

        // 执行测试
        SystemCheckResult result = flashPayRefundCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.FLASH_PAY_REFUND, result.getSystemType());
        assertFalse(result.isPassed());
        assertNull(result.getError());
        assertNotNull(result.getDetail());

        CloseCheckDetail detail = result.getDetail();
        assertNotNull(detail.getRefundInfo());
        assertEquals(refundOrderNos, detail.getRefundInfo().getOrderNos());
        assertEquals(refundAmount, detail.getRefundInfo().getTotalRefundAmount());

        // 验证Feign客户端被调用
        verify(refundOrderFeignClient, times(1)).dcpRefundCheck(uid);
    }

    @Test
    void testCheckClose_NullResponseFromFeignClient() {
        // 准备测试数据
        String uid = "testUid";

        // 模拟Feign客户端返回null
        when(refundOrderFeignClient.dcpRefundCheck(uid)).thenReturn(null);

        // 执行测试
        SystemCheckResult result = flashPayRefundCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.FLASH_PAY_REFUND, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(refundOrderFeignClient, times(1)).dcpRefundCheck(uid);
    }

    @Test
    void testCheckClose_FeignClientException() {
        // 准备测试数据
        String uid = "testUid";
        RuntimeException exception = new RuntimeException("Feign client error");

        // 模拟Feign客户端抛出异常
        when(refundOrderFeignClient.dcpRefundCheck(uid)).thenThrow(exception);

        // 执行测试
        SystemCheckResult result = flashPayRefundCheckService.checkClose(uid);

        // 验证结果
        assertNotNull(result);
        assertEquals(InternalCheckSystemEnum.FLASH_PAY_REFUND, result.getSystemType());
        assertFalse(result.isPassed());
        assertNotNull(result.getError());
        assertEquals(exception, result.getError());
        assertNull(result.getDetail());

        // 验证Feign客户端被调用
        verify(refundOrderFeignClient, times(1)).dcpRefundCheck(uid);
    }

    @Test
    void testGetSystemType() {
        // 执行测试
        InternalCheckSystemEnum systemType = flashPayRefundCheckService.getSystemType();

        // 验证结果
        assertEquals(InternalCheckSystemEnum.FLASH_PAY_REFUND, systemType);
    }
}
