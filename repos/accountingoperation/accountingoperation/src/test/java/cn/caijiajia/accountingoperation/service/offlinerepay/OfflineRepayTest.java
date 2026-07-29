package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.BaseTest;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.common.bo.OfflineRepayTrialBo;
import cn.caijiajia.accountingoperation.common.dto.RecoveryLimitSwitchDto;
import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.GetPlanIncomeInfoReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.OfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.ReceiptHandleReq;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.GetPlanIncomeInfoResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineRepayTrialResp;
import cn.caijiajia.accountingoperation.controller.OfflineRepayInvokerController;
import cn.caijiajia.accountingoperation.domain.OfflineRepayWorkOrder;
import cn.caijiajia.accountingoperation.service.pipeline.offlinerepay.DefaultOfflineIncomeProcess;
import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.pipeline.PipelineTask;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.QueryDeductBillResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.vo.DeductBillVo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;

/**
 * @author yuyizhao
 */
@Ignore
public class OfflineRepayTest extends BaseTest {
    @Autowired
    private OfflineRepayService offlineRepayService;
    @Autowired
    private LoanRpcService loanRpcService;
    @Autowired
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Autowired
    private DefaultOfflineIncomeProcess incomeProcess;
    @Autowired
    private OfflineRepayInvokerController offlineRepayInvokerController;
    @Autowired
    private OfflineRepayOrderInfoService infoService;
    @Autowired
    private TransferService transferService;
    @Mock
    private RepayFeignClient repayFeignClient;

    private OfflineRepayOrderInfoBo create(String uid){
        OfflineRepayOrderInfoBo bo = new OfflineRepayOrderInfoBo();
        bo.setWorkOrderNo(UUID.randomUUID().toString());
        bo.setStagePlanNo("ab");
        bo.setAmount(1);
        bo.setBank("babk");
        bo.setEarlySettleDamages(2);
        bo.setEarlySettleFlag(true);
        bo.setFee(3);
        bo.setInterest(4);
        bo.setOrderNo("order");
        bo.setPrincipal(5);
        bo.setWarrantyFee(6);
        return bo;
    }

    @Test
    @Ignore
    public void test2(){
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = Lists.newArrayList(create(UUID.randomUUID().toString()),
                create(UUID.randomUUID().toString()));
        infoService.insertBatch(offlineRepayOrderInfoBos);
    }

    @Test
    @Ignore
    public void test(){
        ReceiptHandleReq handleReq = new ReceiptHandleReq();
        handleReq.setTargetPlanBo(targetPlanBo());
        handleReq.setPartialRepay(false);
        handleReq.setRepayPlanAmount(handleReq.getTargetPlanBo().stream().map(it->it.getLeftAmount()).reduce((l,r)->l+r).get());
        offlineRepayService.routeStartWorkOrderChoice(handleReq);
        System.out.println("***");
    }

    @Test
    @Ignore
    public void getOfflineRepayTrial(){
        OfflineRepayTrialReq handleReq = new OfflineRepayTrialReq();
        handleReq.setOfflineRepayTrialBos(Lists.newArrayList(trialBo()));
        OfflineRepayTrialResp offlineRepayTrial = offlineRepayService.getOfflineRepayTrial(handleReq);
        System.out.println("*****");
    }

    private OfflineRepayTrialBo trialBo(){
        OfflineRepayTrialBo trialBo = new OfflineRepayTrialBo();
        trialBo.setUid("b31ccb5c-59fb-4a2f-9ab3-bfc805852d50");
        trialBo.setStageNo(1);
        trialBo.setStagePlanNo("CH201912190000040300");
        trialBo.setOrderNo("CH20191219000004");
        trialBo.setBankName("TEST");
        return trialBo;
    }

    @Test
    @Ignore
    public void testUpdate(){
        RepayReq repayReq = new RepayReq();
        repayReq.setBizSerial("OFFLINE_REPAY_20190801_0002");
        repayReq.setTransSerial("ts"+System.currentTimeMillis());
        OfflineRepayWorkOrder order = offlineRepayWorkOrderService.selectByWorkOrderNo(repayReq.getBizSerial());

    }

    @Test
    @Ignore
    public void incomeProcess(){
        PipelineTask task = PipelineTask.builder().serial("OFFLINE_REPAY_20200116_0001").build();
        ProcessParameter parameter = ProcessParameter.builder().pipelineTask(task).build();

        DeductBillVo billVo = new DeductBillVo();
        billVo.setDeductStatus(DeductStatus.RECORD_SUCCESS);
        RepayDetailBo.RepayDetailPlan plan = new RepayDetailBo.RepayDetailPlan();
        plan.setStagePlanNo("CH201912240000040300");
        plan.setRealRepayAmount(1);
        billVo.setRepayDetailList(Lists.newArrayList(plan));
        QueryDeductBillResp billResp = new QueryDeductBillResp();
        billResp.setDeductBillVoList(Lists.newArrayList(billVo));
        when(repayFeignClient.queryDeductBillForDataManage(any()))
                .thenReturn(billResp);
//        offlineRepayService.setRepayFeignClient(repayFeignClient);
        incomeProcess.process(parameter);
}

    @Test
    @Ignore
    public void isDoneByDocking(){
        Boolean offline_repay_20190730_0011 = offlineRepayInvokerController.isDoneByDocking("OFFLINE_REPAY_20200117_0001");
        System.out.println("");
    }

    private List<StagePlanDto> targetPlanBo(){

        StageOrdersReq ordersReq = new StageOrdersReq();
        ordersReq.setIncludePlan(true);
        ordersReq.setOrderNo(Lists.newArrayList("BT20190425000016"));
        StageOrdersResp ordersInfo = loanRpcService.getOrdersInfo(ordersReq);
        OrdersInfo info = ordersInfo.getOrdersInfoList().get(0);
        return info.getPlanInfoList().stream().map(it->
            buildStagePlanDto(info,it)
        ).collect(Collectors.toList());
    }

    private StagePlanDto buildStagePlanDto(OrdersInfo ordersInfo,OrdersInfo.PlanInfo planInfo){
        StagePlanDto dto = new StagePlanDto();
        dto.setStagePlanNo(planInfo.getStagePlanNo());
        dto.setOrderNo(ordersInfo.getOrderNo());
        dto.setStageNo(planInfo.getStageNo());
        dto.setUid(ordersInfo.getUid());
        dto.setLeftAmount(planInfo.getLeftAmount());
        return dto;
    }

    @Test
    public void Test1() {
        String str = "{\n" +
                "\t\"confirmRepayPlanResp\": {\n" +
                "\t\t\"actualAmount\": 34732,\n" +
                "\t\t\"repayDetailBo\": {\n" +
                "\t\t\t\"incomeDetail\": \"OFFLINE_REPAY_20200604_0003\",\n" +
                "\t\t\t\"realTotalRepayAmount\": 34732,\n" +
                "\t\t\t\"repayDetailPlanList\": [{\n" +
                "\t\t\t\t\"fee\": 224,\n" +
                "\t\t\t\t\"leftAmount\": 34732,\n" +
                "\t\t\t\t\"orderNo\": \"BT20200603000001\",\n" +
                "\t\t\t\t\"principle\": 33555,\n" +
                "\t\t\t\t\"realRepayAmount\": 34732,\n" +
                "\t\t\t\t\"repayAmount\": 34732,\n" +
                "\t\t\t\t\"stagePlanNo\": \"BT202006030000010302\",\n" +
                "\t\t\t\t\"uid\": \"76162f9c-6e0a-4f1c-84d4-7c0d69d2f448\",\n" +
                "\t\t\t\t\"warrantyFee\": 953\n" +
                "\t\t\t}],\n" +
                "\t\t\t\"uid\": \"76162f9c-6e0a-4f1c-84d4-7c0d69d2f448\"\n" +
                "\t\t},\n" +
                "\t\t\"repayStatus\": \"REPAID\",\n" +
                "\t\t\"totalAmount\": 34732\n" +
                "\t},\n" +
                "\t\"ignoreLimit\": true\n" +
                "}";
        RecoveryLimitSwitchDto recoveryLimitSwitchDto = JSONObject.parseObject(str, RecoveryLimitSwitchDto.class);
        //offlineIncomeRecoveryLimitProcess.ps(recoveryLimitSwitchDto);
        System.out.println();

    }

    @Test
    public void test1() {
        GetPlanIncomeInfoReq getPlanIncomeInfoReq = GetPlanIncomeInfoReq.builder().orderNo("").workOrderNo("OFFLINE_REPAY_20200717_0001").build();
        GetPlanIncomeInfoResp planIncomeInfo = offlineRepayService.getPlanIncomeInfo(getPlanIncomeInfoReq);
        RepayTrialReq repayTrialReq = new RepayTrialReq();
        repayTrialReq.setUid("b33373ec-4538-4af5-8911-5dfe21d87d50");
        repayTrialReq.setRepayCategory(RepayCategory.STAGE);
        repayTrialReq.setBizSerial(UUID.randomUUID().toString());
        List<RepayTrialReq.StageRepayTrial> stageRepayTrials = Lists.newArrayList();
        RepayTrialReq.StageRepayTrial stageRepayTrial = new RepayTrialReq.StageRepayTrial();
        stageRepayTrial.setStageOrderNo("BT202008281000003");
        stageRepayTrial.setStageNo(1);
        stageRepayTrial.setStagePlanNo("BT2020082810000030600");

        RepayTrialReq.StageRepayTrial stageRepayTrial2 = new RepayTrialReq.StageRepayTrial();
        stageRepayTrial2.setStageOrderNo("BT202008281000003");
        stageRepayTrial2.setStageNo(2);
        stageRepayTrial2.setStagePlanNo("BT2020082810000030601");
        stageRepayTrials.add(stageRepayTrial2);
        stageRepayTrials.add(stageRepayTrial);
        repayTrialReq.setRepayAmount(18000);
        repayTrialReq.setStageRepayTrialList(stageRepayTrials);
        repayTrialReq.setBillRepayTrialList(null);
        RepayTrialResp repayTrialResp = repayFeignClient.repayTrial(repayTrialReq);
        System.out.println();
    }
}
