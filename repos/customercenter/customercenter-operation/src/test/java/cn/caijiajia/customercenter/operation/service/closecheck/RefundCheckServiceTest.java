package cn.caijiajia.customercenter.operation.service.closecheck;

import base.BaseMockTest;
import cn.caijiajia.customeroperation.common.enums.CloseCheckTypeEnum;
import cn.caijiajia.customeroperation.common.resp.CustomerCloseAuditReport;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.resp.TNQBillResp;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 功能描述：退款服务校验
 *
 * @author 刘豪
 * @date 2024/5/29 15:58
 **/

public class RefundCheckServiceTest extends BaseMockTest {

    @InjectMocks
    private RefundCheckService refundCheckService;

    @Mock
    private LoanCoreFeignClient loanCoreFeignClient;

    @Test
    public void testCheckClose_withSuccessfulRefundCheck() {
        // 准备订单信息模拟数据
        TNQBillResp mockBillResp = toObject("mockData/operation/closeCheck/refundBill.json", TNQBillResp.class);

        // 模拟获取订单信息的行为
        when(loanCoreFeignClient.tnqBill(any())).thenReturn(mockBillResp);

        // 执行测试方法
        CustomerCloseAuditReport auditReport = refundCheckService.checkClose("testUid");

        // 验证返回的审核报告内容
        assertNotNull(auditReport);
        assertEquals(CloseCheckTypeEnum.REFUND.name(), auditReport.getStepType());
        assertEquals(CloseCheckTypeEnum.REFUND.getDesc(), auditReport.getStepName());
        assertEquals(auditReport.getAuditFlag(), false);
        assertEquals(auditReport.getNeedConfirm(), false);
        assertEquals(auditReport.getSkipAuditFlag(), false);
        assertTrue(auditReport.getAuditReason().contains("存在1笔未退款完成的订单"));
        assertTrue(auditReport.getAuditReason().contains("无返现订单分期"));
    }

    @Test
    public void testCheckClose_withException() {
        // 模拟获取订单信息时抛出异常
        when(loanCoreFeignClient.tnqBill(any())).thenThrow(new RuntimeException("获取订单信息失败"));

        // 执行测试方法
        CustomerCloseAuditReport auditReport = refundCheckService.checkClose("testUid");

        // 验证返回的审核报告内容
        assertNotNull(auditReport);
        assertFalse(auditReport.getAuditFlag()); // 异常情况下审核不通过
        assertNotNull(auditReport.getAuditReason()); // 审核原因不为空
        assertTrue(auditReport.getAuditReason().contains("请求失败")); // 审核原因包含异常信息
    }

}
