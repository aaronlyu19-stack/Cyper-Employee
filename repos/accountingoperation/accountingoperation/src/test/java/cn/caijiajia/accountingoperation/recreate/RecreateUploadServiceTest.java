package cn.caijiajia.accountingoperation.recreate;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.WorkOrderTypeEnum;
import cn.caijiajia.accountingoperation.common.msg.FlowplusWorkOrderMsg;
import cn.caijiajia.accountingoperation.common.req.recreate.RecreateSubmitReq;
import cn.caijiajia.accountingoperation.common.resp.recreate.RecreateUploadAndSaveFileResp;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.accountingoperation.consumer.AccountingoperationConsumer;
import cn.caijiajia.accountingoperation.domain.RecreateOrder;
import cn.caijiajia.accountingoperation.domain.RecreateOrderSnapshot;
import cn.caijiajia.accountingoperation.domain.RecreateTicket;
import cn.caijiajia.accountingoperation.mapper.RecreateOrderMapper;
import cn.caijiajia.accountingoperation.service.FlowplusRpcService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateIntegrationService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateMapperProxy;
import cn.caijiajia.accountingoperation.service.recreate.RecreateService;
import cn.caijiajia.accountingoperation.service.recreate.RecreateUploadService;
import cn.caijiajia.accountsettlement.common.response.ResponseMessage;
import cn.caijiajia.accountsettlement.feignclient.AccountSettlementFeignClient;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.resp.UltraOrderRebuildResp;
import cn.caijiajia.bankgateway.common.resp.UltraOrderResetStatusResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.flowplus.common.resp.ProcessInstanceResp;
import cn.caijiajia.flowplus.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.hbloandeal.common.bo.RebuildLendRecordResponse;
import cn.caijiajia.hbloandeal.feignclient.TransLogFeignClient;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.feignclient.LendEngineFunctionFeignClient;
import cn.caijiajia.loan.common.resp.order.CreateOrderResp;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.loanutil.pipeline.PipelineTaskFactory;
import cn.caijiajia.realrisk.feignclient.LimitAdjustFeignClient;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

/**
 * @author yuyizhao
 */
@Ignore
public class RecreateUploadServiceTest extends BaseTest {
    @Autowired
    private RecreateUploadService uploadService;
    @Autowired
    private RecreateService recreateService;
    @Autowired
    private RecreateIntegrationService integrationService;
    @Mock
    private BankGatewayProxyService bankGatewayProxyService;
    @Mock
    private FlowplusFeignDelegator flowplusFeignDelegator;
    @Autowired
    private FlowplusRpcService flowplusRpcService;
    @Autowired
    private RecreateMapperProxy mapperProxy;
    @Autowired
    private RecreateOrderMapper orderMapper;
    @Autowired
    private AccountingoperationConsumer accountingoperationConsumer;
    @Autowired
    private PipelineTaskFactory pipelineTaskFactory;
    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;
    @Mock
    private AccountSettlementFeignClient settlementFeignClient;
    @Mock
    private LendEngineFunctionFeignClient functionFeignClient;
    @Mock
    private TransLogFeignClient transLogFeignClient;
    @Mock
    private LoanFeignClient loanFeignClient;
    @Mock
    private LimitAdjustFeignClient limitAdjustFeignClient;

    private void mockDocking(StageOrderStatus status,
                             String resetStatus,
                             String updateStatus) {
        BankStageOrderBo resp = new BankStageOrderBo();
        resp.setHbStatus(status.name());
        resp.setPrincipal(10000);
        resp.setTotalStage(3);
        resp.setOrderNo(UUID.randomUUID().toString());
        resp.setStagePlans(Lists.newArrayList());

        resp.getStagePlans().add(buildPlan(resp.getOrderNo(), 1));
        resp.getStagePlans().add(buildPlan(resp.getOrderNo(), 2));
        resp.getStagePlans().add(buildPlan(resp.getOrderNo(), 3));

        when(bankGatewayProxyService.getStageOrder(any()))
                .thenReturn(resp);

        UltraOrderResetStatusResp message = new UltraOrderResetStatusResp();
        message.setStatus(resetStatus);
        when(bankGatewayProxyService.ultraOrderResetStatus(any()))
                .thenReturn(message);

        UltraOrderRebuildResp rebuildResp = new UltraOrderRebuildResp();
        rebuildResp.setStatus(updateStatus);
        rebuildResp.setRetCode("code");
        rebuildResp.setRetMsg("msg");
        when(bankGatewayProxyService.ultraOrderRebuild(any()))
                .thenReturn(rebuildResp);

        integrationService.setBankGatewayProxyService(bankGatewayProxyService);
    }

    private void mockLimit() {
        GetLimitResp limitResp = new GetLimitResp();
        limitResp.setAvailableLimit(0);
        limitResp.setLimit(1000000);
        List<GetLimitResp> resps = Lists.newArrayList();
        resps.add(limitResp);
        when(creditAccountFeignClient.listLimits(any(), any(), any()))
                .thenReturn(resps);
        doNothing().when(limitAdjustFeignClient).singleLimitAdjust(any());


        integrationService.setLimitAdjustFeignClient(limitAdjustFeignClient);
        integrationService.setCreditAccountFeignClient(creditAccountFeignClient);
    }

    private void mockLeRebuild() {
        LendengineBaseResp limitResp = new LendengineBaseResp();
        limitResp.setRespCode(200);
        when(functionFeignClient.rebuildOrder(any()))
                .thenReturn(limitResp);
        integrationService.setFunctionFeignClient(functionFeignClient);
    }

    private void mockLoanDealRebuild(){
        RebuildLendRecordResponse limitResp = new RebuildLendRecordResponse();
        limitResp.setStatus("SUCCESS");
        when(transLogFeignClient.transLogList(any(),any()))
                .thenReturn(limitResp);
        integrationService.setTransLogFeignClient(transLogFeignClient);
    }

    private void mockLoan(String order,TransResultStatus confirmStatus,TransResultStatus cancelStatus){
        CreateOrderResp resp = new CreateOrderResp();
        resp.setOrderNo(order);
        when(loanFeignClient.tryCreateOrder(any()))
                .thenReturn(resp);

        TransResultStatus status = TransResultStatus.SUCCESS;
        when(loanFeignClient.confirmCreateOrder(any(),any()))
                .thenReturn(confirmStatus);

        TransResultStatus cancel = TransResultStatus.SUCCESS;
        when(loanFeignClient.confirmCreateOrder(any(),any()))
                .thenReturn(cancelStatus);

        //integrationService.setLoanFeignClient(loanFeignClient);
    }

    private static final String DOCKING_STATUS = "SUCCESS";


    private void mockSettlement() {
        ResponseMessage message = new ResponseMessage();
        message.setMessage("");
        message.setSuccess(true);
        when(settlementFeignClient.repairOrderNo(any()))
                .thenReturn(message);
        integrationService.setSettlementFeignClient(settlementFeignClient);
    }

    private BankStagePlanBo buildPlan(String orderNo, Integer stage) {
        BankStagePlanBo planBo = new BankStagePlanBo();
        planBo.setInterest(1);
        planBo.setPrincipal(100);
        planBo.setTotalAmount(101);
        planBo.setRepayDate(new Date());
        planBo.setStageNo(stage);
        planBo.setStageOrderNo(orderNo);
        return planBo;
    }

    private void mockFlow(String auditNo) {
        ProcessInstanceResp instanceResp = new ProcessInstanceResp();
        instanceResp.setOrderNo(auditNo);
        when(flowplusFeignDelegator.startProcess(any()))
                .thenReturn(instanceResp);
        flowplusRpcService.setFlowplusFeignDelegator(flowplusFeignDelegator);
    }

    @Test
    @Ignore
    public void normalTest() {
        prepare();
        mockDocking(StageOrderStatus.FAILED, DOCKING_STATUS, DOCKING_STATUS);
        mockFlow(UUID.randomUUID().toString());
        RecreateTicket ticket = submit();
        Assert.assertNotNull(ticket);
        ticket = mapperProxy.findByRecreateNo(ticket.getRecreateNo());
        Assert.assertNotNull(ticket != null && ticket.getStatus().equals(WorkOrderStatusEnum.PENDING.name()));
    }

    @Test
    @Ignore
    public void normalFlowException() {
        prepare();
        mockDocking(StageOrderStatus.FAILED, DOCKING_STATUS, DOCKING_STATUS);
        mockFlow("");
        RecreateTicket ticket = submit();
        Assert.assertNotNull(ticket);
        ticket = mapperProxy.findByRecreateNo(ticket.getRecreateNo());
        Assert.assertNotNull(ticket != null && ticket.getStatus().equals(WorkOrderStatusEnum.EXCEPTION.name()));
    }

    @Test
    @Ignore
    public void normalTestAndReject() {
        prepare();
        mockDocking(StageOrderStatus.FAILED, DOCKING_STATUS, DOCKING_STATUS);
        mockFlow(UUID.randomUUID().toString());
        RecreateTicket ticket = submit();
        Assert.assertNotNull(ticket);
        ticket = mapperProxy.findByRecreateNo(ticket.getRecreateNo());
        Assert.assertNotNull(ticket != null && ticket.getStatus().equals(WorkOrderStatusEnum.EXCEPTION.name()));
        accountingoperationConsumer.receiveFlowplusMessage(buildMsg(ticket.getAuditNo(), Constants.STATUS_REJECTED).toString());
        ticket = mapperProxy.findByRecreateNo(ticket.getRecreateNo());
        Assert.assertNotNull(ticket != null && ticket.getStatus().equals(WorkOrderStatusEnum.REJECTED.name()));
    }

    @Test
    @Ignore
    public void normalTestAndApprove() {
        prepare();
        mockDocking(StageOrderStatus.FAILED, DOCKING_STATUS, DOCKING_STATUS);
        mockFlow(UUID.randomUUID().toString());
        RecreateTicket ticket = submit();
        Assert.assertNotNull(ticket);
        ticket = mapperProxy.findByRecreateNo(ticket.getRecreateNo());
        Assert.assertNotNull(ticket != null && ticket.getStatus().equals(WorkOrderStatusEnum.EXCEPTION.name()));
        accountingoperationConsumer.receiveFlowplusMessage(buildMsg(ticket.getAuditNo(), Constants.STATUS_APPROVED).toString());


        mockDocking(StageOrderStatus.LENDING, DOCKING_STATUS, DOCKING_STATUS);
        mockLimit();
        mockSettlement();
        mockLeRebuild();
        mockLoanDealRebuild();
        mockLoan("BT20190426000028_new",TransResultStatus.SUCCESS,TransResultStatus.SUCCESS);
        RecreateOrderSnapshot snapshot = mapperProxy.getRecreateOrderSnapshot(ticket.getRecreateNo()).get(0);
        pipelineTaskFactory.restoreTaskFromDatabase(snapshot.getOrderSnapshotNo()).run();

        ticket = mapperProxy.findByRecreateNo(ticket.getRecreateNo());
        Assert.assertNotNull(ticket != null && ticket.getStatus().equals(WorkOrderStatusEnum.FINISHED.name()));
    }


    private FlowplusWorkOrderMsg buildMsg(String orderNo, String status) {
        FlowplusWorkOrderMsg orderMsg = new FlowplusWorkOrderMsg();
        orderMsg.setOrderType(WorkOrderTypeEnum.RECREATE_ORDER.name());
        orderMsg.setStatus(status);
        orderMsg.setOrderNo(orderNo);
        return orderMsg;
    }


    private RecreateTicket submit() {
        String batchNo = UUID.randomUUID().toString();
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("recreate.xlsx");
        RecreateUploadAndSaveFileResp upload = uploadService.upload(batchNo, in, "test");
        Assert.assertNotNull(upload);

        RecreateSubmitReq submitReq = new RecreateSubmitReq();
        submitReq.setBatchNo(batchNo);
        submitReq.setAssetId(upload.getSuccessItems().get(0).getDockingAssetId());
        submitReq.setSubmitComment("test comment");
        submitReq.setSubmitBy("yyz");
        Set<String> orders = upload.getSuccessItems().stream().map(it -> it.getDockingOrderNo()).collect(Collectors.toSet());
        submitReq.setOrderNos(orders);

        RecreateTicket submit = recreateService.submit(submitReq);

        return mapperProxy.findByRecreateNo(submit.getRecreateNo());
    }

    private void prepare() {
        RecreateOrder recreateOrder = mapperProxy.findRecreateOrder("BT20190426000028", "BOSC_V2", "BOSC_V2");
        if (recreateOrder != null) {
            orderMapper.deleteByPrimaryKey(recreateOrder.getId());
        }
    }
}
