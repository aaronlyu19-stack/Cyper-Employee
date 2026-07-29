package cn.caijiajia.fundcore.service.fundcore.repay.income.aibankdcp;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.IncomeNotifyResp;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.income.PreCheckIncomeNotifyService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class AiBankDcpIncomeNotifyServiceTest extends BaseMockTest {

    @InjectMocks
    AiBankDcpIncomeNotifyService service;
    @Mock
    private PreCheckIncomeNotifyService preCheckIncomeNotifyService;
    @Mock
    private RepayConfigs repayConfigs;
    @Mock
    private LoanIncomeInfoService loanIncomeInfoService;
    @Mock
    private RepayDetailLogService repayDetailLogService;
    @Mock
    private DistributedLock distributedLock;
    @Mock
    private BankBizDecisionService bankBizDecisionService;
    @Mock
    protected BizFlowFactory bizFlowFactory;

    @Test
    public void incomeNotify() {
        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());
        when(preCheckIncomeNotifyService.preCheck(anyList())).thenReturn(new IncomeNotifyResp("1","11"));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        doNothing().when(bizFlowFactory).runBizFlow(anyString(), anyString(),anyString(),anyMap(),any());

        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setTotalAmount(100);
        notifyPlan.setStageNo(3);
        notifyPlan.setStatus(StagePlanStatus.LENDING.name());
        notifyPlan.setStageNo(1);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("expectHoldTime", "2022-02-01");
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .ext(jsonObject.toJSONString())
                .notifyPlans(Arrays.asList(notifyPlan))
                .stageOrderNo("CH111")
                .type(TransType.REFUND.name())
                .bizSerial("11111-11")
                .build();
        service.incomeNotify(incomeNotify);

    }


    @Test
    public void incomeNotify2() {
        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());
        when(preCheckIncomeNotifyService.preCheck(anyList())).thenReturn(new IncomeNotifyResp("1","11"));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        when(stagePlanService.getStagePlans(anyString(),anyList())).thenReturn(Arrays.asList(stagePlan));

        Map<String, String> map = new HashMap<>();
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), "bs_key");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setTotalAmount(100);
        notifyPlan.setStageNo(3);
        notifyPlan.setStatus(StagePlanStatus.LENDING.name());
        notifyPlan.setStageNo(1);


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("expectHoldTime", "2022-02-01");
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .ext(jsonObject.toJSONString())
                .notifyPlans(Arrays.asList(notifyPlan))
                .stageOrderNo("CH111")
                .bizSerial("11111-11")
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .build();
        service.incomeNotify(incomeNotify);
    }

    @Test
    public void incomeNotify3() {
        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());
        when(preCheckIncomeNotifyService.preCheck(anyList())).thenReturn(new IncomeNotifyResp("1","11"));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        stageOrder.setTotalStage(3);
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setTotalStage(1);
        stagePlan.setTotalAmount(100);
        stagePlan.setPrincipal(100);
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.name());
        stagePlan.setStageNo(3);
        stagePlan.setStageOrderNo("CH1111");
        when(stagePlanService.getStagePlanByStageOrderNo(anyString())).thenReturn(Arrays.asList(stagePlan));

        when(stagePlanService.getStagePlans(anyString(),anyList())).thenReturn(Arrays.asList(stagePlan));

        Map<String, String> map = new HashMap<>();
        map.put(DbKeyThreadlocalStore.getBankThreadLocal(), "bs_key");
        when(repayConfigs.getRepayBizkey()).thenReturn(map);

        when(bankBizDecisionService.getBankBizDecision(anyString())).thenReturn(new HashMap<>());

        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setTotalAmount(100);
        notifyPlan.setStageNo(3);
        notifyPlan.setStatus(StagePlanStatus.LENDING.name());
        notifyPlan.setStageNo(1);


        JSONObject jsonObject = new JSONObject();
        jsonObject.put("expectHoldTime", "2022-02-01");
        jsonObject.put("orderStatus", "PAY_OFF");
        IncomeNotify incomeNotify = IncomeNotify.builder()
                .ext(jsonObject.toJSONString())
                .notifyPlans(Arrays.asList(notifyPlan))
                .stageOrderNo("CH111")
                .bizSerial("11111-11")
                .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                .build();
        service.incomeNotify(incomeNotify);
    }

    @Test
    public void recordIncomeNotify() {
    }

    @Test
    public void buildRepayDetailLog() {
    }
}