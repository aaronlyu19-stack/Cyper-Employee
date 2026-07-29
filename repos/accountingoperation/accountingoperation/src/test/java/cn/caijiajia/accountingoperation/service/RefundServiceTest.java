package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bo.RefundPaymentBo;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpFirstReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundChargeUpSecondReasonType;
import cn.caijiajia.accountingoperation.common.constants.RefundType;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.RefundAccountReq;
import cn.caijiajia.accountingoperation.common.req.RefundChargeUpSubmitReq;
import cn.caijiajia.accountingoperation.common.req.RefundOrderDetailReq;
import cn.caijiajia.accountingoperation.common.req.RefundVoucherReq;
import cn.caijiajia.accountingoperation.common.resp.RefundOrderDetailResp;
import cn.caijiajia.accountingoperation.constant.ChargeSubTypeEnum;
import cn.caijiajia.accountingoperation.domain.OverFlowPayment;
import cn.caijiajia.accountingoperation.domain.Refund;
import cn.caijiajia.accountingoperation.domain.RefundPayment;
import cn.caijiajia.accountingoperation.mapper.OverFlowPaymentMapper;
import cn.caijiajia.accountingoperation.repository.RefundRepository;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.paymentcore.common.constant.PayTradeHandleStatus;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.resp.QueryRefundBillResp;
import cn.caijiajia.repayengine.common.vo.RefundBillVo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.*;

/**
 * @author yuyizhao
 */
@Ignore
public class RefundServiceTest extends BaseTest {
    @Autowired
    private RefundPayService refundPayService;
    @Autowired
    private RefundService refundService;
    @Autowired
    private OverFlowPaymentMapper paymentMapper;
    @Autowired
    private RefundRepository refundRepository;
    @Mock
    private FlowplusRpcService flowplusRpcService;
    @Mock
    private RepayFeignClient repayFeignClient;

    private void mock(){
        ProcessInstanceResp resp = new ProcessInstanceResp();
        resp.setOrderNo("BT202162814865690");
        doReturn(resp).when(flowplusRpcService).startRefundWorkOrder(any(),any(),any(), false);
//        when(flowplusRpcService.startRefundWorkOrder(any(),any()))
//                .thenReturn(resp);
        refundService.setFlowplusRpcService(flowplusRpcService);

        RefundBillVo billVo = new RefundBillVo();
        billVo.setRefundStatus(RefundStatus.REFUND_FAILED);
        QueryRefundBillResp refundBillResp = new QueryRefundBillResp();
        refundBillResp.setRefundBillVoList(Lists.newArrayList(billVo));
//        doReturn(refundBillResp).when(repayFeignClient).queryRefundBill(any());
//        when(repayFeignClient.queryRefundBill(any()))
//                .thenReturn(refundBillResp);
        refundService.setRepayFeignClient(repayFeignClient);
    }

    @Test
    @Ignore
    public void submitRefund(){
        mock();
        ParameterThreadLocal.setUid("6b8c5540-f8f9-449c-9c8e-a46dec27d3fd");
        RefundChargeUpSubmitReq submitReq = new RefundChargeUpSubmitReq();
//        submitReq.setAttachmentNos(Lists.newArrayList("4c2fe2de-8545-4aef-9ac2-ba66a34641e2"));
        submitReq.setRefundType(RefundType.COMPENSATION_REFUND);
        submitReq.setSubmitBy("test");
        submitReq.setRefundFirstReason(RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE);
        submitReq.setRefundSecondReason(RefundChargeUpSecondReasonType.MANUAL_RECOUP_REFUND_REBATE);
        submitReq.setRefundReasonDetail("RefundReasonDetail");

        ArrayList<RefundVoucherReq> refundVoucherReqs = Lists.newArrayList(refundVoucherReq(9));
        submitReq.setVoucherReqs(refundVoucherReqs);
        submitReq.setAccountReqs(Lists.newArrayList(buildAccountReq(refundVoucherReqs)));
        System.out.println(JSON.toJSONString(submitReq));
        Refund refund = refundService.submitRefund(submitReq);

        FlowplusWorkOrderMsg msg = new FlowplusWorkOrderMsg();
        msg.setOrderNo(refund.getAuditNo());
        msg.setReason("abc");
        msg.setStatus("STATUS_APPROVED");
        refundService.onReceiveFlowplusMessage(msg, ChargeSubTypeEnum.MANUAL_CHARGE_OFF_WORK);

        List<RefundPayment> payment = refundRepository.getRefundPayment(refund.getRefundNo());
        RefundPayment refundPayment = payment.get(0);
        refundPayment.setStatus(PayTradeHandleStatus.SUCCESS.name());
        refundRepository.handleRefundPayment(refund, refundPayment, "", ChargeSubTypeEnum.MANUAL_CHARGE_OFF_WORK);

    }

    @Test
//    @Ignore
    public void submitRefundCompensation(){
        mock();
        ParameterThreadLocal.setUid("6b8c5540-f8f9-449c-9c8e-a46dec27d3fd");
        RefundChargeUpSubmitReq submitReq = new RefundChargeUpSubmitReq();
//        submitReq.setAttachmentNos(Lists.newArrayList("4c2fe2de-8545-4aef-9ac2-ba66a34641e2"));
        submitReq.setRefundType(RefundType.COMPENSATION_REFUND);
        submitReq.setSubmitBy("xiajiyun-test");
        submitReq.setRefundFirstReason(RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE);
        submitReq.setRefundSecondReason(RefundChargeUpSecondReasonType.MANUAL_RECOUP_REFUND_REBATE);
        submitReq.setRefundReasonDetail("测试333");

        submitReq.setAccountReqs(Lists.newArrayList(buildAccountReqCompensation(1)));
        System.out.println(JSON.toJSONString(submitReq));
        Refund refund = refundService.submitRefund(submitReq);

        FlowplusWorkOrderMsg msg = new FlowplusWorkOrderMsg();
        msg.setOrderNo(refund.getAuditNo());
        msg.setReason("abc");
        msg.setStatus("STATUS_APPROVED");
        refundService.onReceiveFlowplusMessage(msg, ChargeSubTypeEnum.MANUAL_CHARGE_OFF_WORK);

//        List<RefundPayment> payment = refundRepository.getRefundPayment(refund.getRefundNo());
//        RefundPayment refundPayment = payment.get(0);
//        refundPayment.setStatus(PayTradeHandleStatus.SUCCESS.name());
//        refundRepository.handleRefundPayment(refund, refundPayment);

    }

    @Test
//    @Ignore
    public void getOrderDetails(){
        RefundOrderDetailReq detailReq = new RefundOrderDetailReq();
        detailReq.setOrderNos(Lists.newArrayList("BT202102231000046"));
        RefundOrderDetailResp details = refundService.getOrderDetails(detailReq);
        assertNotNull(details);
    }

    private RefundVoucherReq refundVoucherReq(Integer id){
        RefundVoucherReq refundAccountReq = new RefundVoucherReq();
        OverFlowPayment overFlowPayment = paymentMapper.selectByPrimaryKey(id);
        BeanUtils.copyProperties(overFlowPayment,refundAccountReq);
        refundAccountReq.setSeq(1);
        return refundAccountReq;
    }

    private RefundAccountReq buildAccountReq(ArrayList<RefundVoucherReq> refundVoucherReqs){
        Integer amt = refundVoucherReqs.stream().map(it -> it.getOverFlowAmount()).reduce((l, r) -> l + r).orElse(0);
        RefundAccountReq refundAccountReq = new RefundAccountReq();
        refundAccountReq.setAmount(amt);
        refundAccountReq.setBank("CCB");
        refundAccountReq.setPayeeName("test");
        refundAccountReq.setPayeeAccount("6222082515000708315");
        refundAccountReq.setOrderNo("BT202102231000046");
        return refundAccountReq;
    }

    private RefundAccountReq buildAccountReqCompensation(int amt){
        RefundAccountReq refundAccountReq = new RefundAccountReq();
        refundAccountReq.setAmount(amt);
        refundAccountReq.setBank("招商银行");
        refundAccountReq.setPayeeName("伍先生");
        refundAccountReq.setPayeeAccount("4100620408864417");
        refundAccountReq.setOrderNo("BT202162814865690");
        return refundAccountReq;
    }

    @Test
    @Ignore
    public void pay(){
        RefundPayment payment = new RefundPayment();
        payment.setPayeeName("test");
        payment.setPayeeAccount("6222082515000708315");
        payment.setComment("test");
        payment.setRefundPaymentNo(UUID.randomUUID().toString());
        payment.setAmount(1);
        payment.setStatus(PayTradeHandleStatus.INIT.name());
        RefundPaymentBo paymentBo = refundPayService.pay( payment,null);
        RefundPayment result = new RefundPayment();
        BeanCopyUtil.copy(paymentBo, result);
        RefundPaymentBo refundPayment = refundPayService.queryResult(result);
        assertNotNull(refundPayment);
    }

    @Test
    public void getValidateOrderDetails_shouldReturnValidatedResponse() throws Exception {
        // 准备测试数据
        RefundOrderDetailReq request = new RefundOrderDetailReq();
        request.setOrderNos(Lists.newArrayList("TEST_ORDER_002"));

        RefundOrderDetailResp expectedResp = new RefundOrderDetailResp();
        // 这里根据实际情况设置响应内容
        expectedResp.setRefundOrderDetails(null);

        // 模拟依赖方法调用
        when(refundService.getOrderDetails(any(RefundOrderDetailReq.class)))
                .thenReturn(expectedResp);

        // 执行测试方法
        RefundOrderDetailResp result = refundService.getValidateOrderDetails(request);

        // 验证结果
        assertNotNull(result);
        assertEquals(expectedResp.getRefundOrderDetails(), result.getRefundOrderDetails());

    }

    @Test
    public void getValidateOrderDetails_whenValidationFails_shouldThrowException() throws Exception {
        // 准备测试数据
        RefundOrderDetailReq request = new RefundOrderDetailReq();
        request.setOrderNos(Lists.newArrayList("TEST_ORDER_002"));

        RefundOrderDetailResp resp = new RefundOrderDetailResp();
        resp.setRefundOrderDetails(null);

        // 模拟依赖方法调用
        when(refundService.getOrderDetails(any(RefundOrderDetailReq.class)))
                .thenReturn(resp);

        // 验证是否抛出异常
        RuntimeException thrown = org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> {
            refundService.getValidateOrderDetails(request);
        });

        // 验证异常信息
        assertEquals("Validation failed", thrown.getMessage());

    }

}
