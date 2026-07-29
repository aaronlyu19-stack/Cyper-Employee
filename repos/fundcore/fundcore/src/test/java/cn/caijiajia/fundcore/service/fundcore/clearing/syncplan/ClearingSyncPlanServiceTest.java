package cn.caijiajia.fundcore.service.fundcore.clearing.syncplan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingConfigHelper;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingSyncPlanServiceTest extends BaseMockTest {

    @InjectMocks
    private ClearingSyncPlanService syncPlanService;
    @Mock
    protected RepayPlanService repayPlanService;
    @Mock
    protected ClearingConfigHelper clearingConfigHelper;
    @Mock
    private ClearingRepayRepository clearingRepayRepository;
    @Mock
    private LoanClient loanClient;
    @Mock
    private ClearingConfigs clearingConfigs;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    ClearingCommonService clearingCommonService;


    @Before
    public void init() {
        when(clearingConfigs.getClearingBank()).thenReturn(Arrays.asList(BankEnum.FENQILEFUND.name()));
        Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();
        fundcoreRepayGracePeriod.put(BankEnum.FENQILEFUND.name(), 10);
        when(configs.getFundcoreRepayGracePeriod()).thenReturn(fundcoreRepayGracePeriod);
    }


    @Test
    public void testSuccessHandle() {
        ClearingSyncPlanContext context = new ClearingSyncPlanContext();
        List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan.setActualAmount(200);
        stagePlan.setPrincipal(100);
        stagePlan.setFundRepaidTime(new Date());
        stagePlan.setIsMargin(true);
        stagePlan.setFundPreStatus("BUYBACK");
        StagePlan stagePlan1 = new StagePlan();
        stagePlan1.setStageNo(2);
        stagePlan1.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        stagePlan1.setActualAmount(200);
        stagePlan1.setPrincipal(100);
        stagePlan1.setFundRepaidTime(new Date());
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("bankAmount", "100");
        stagePlan1.setExtraParam(jsonObject.toJSONString());

        stagePlans.add(stagePlan);
        stagePlans.add(stagePlan1);

        LendForm lendForm = new LendForm();
        lendForm.setBank(BankEnum.FENQILEFUND.name());
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setStageOrderNo("CH111");
        context.setStageOrder(stageOrder);

        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        when(stagePlanService.queryStagePlanByOrderWithBLOBs(anyString())).thenReturn(stagePlans);

        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(1);
        BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
        balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem.setAmount(100);
        repayPlan.setRealComponents(Arrays.asList(balanceItem));
        RepayPlanStoreResult.RepayPlan repayPlan1 = new RepayPlanStoreResult.RepayPlan();
        repayPlan1.setStageNo(2);
        BankStagePlanBo.BalanceItem balanceItem1 = new BankStagePlanBo.BalanceItem();
        balanceItem1.setType(ComponentsEnum.PRINCIPAL.name());
        balanceItem1.setAmount(100);
        repayPlan1.setRealComponents(Arrays.asList(balanceItem1));
        when(clearingCommonService.listAssetPlan(any())).thenReturn(Arrays.asList(repayPlan,repayPlan1));

        when(repayPlanService.listRepayPlan(any())).thenReturn(null);

        when(clearingConfigHelper.getRepayGracePeriod(any(), anyString())).thenReturn(1);

        StageOrdersResp loanOrdersInfo = new StageOrdersResp();
        List<OrdersInfo> ordersInfoList = new ArrayList<>();
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setLendStatus(StagePlanStatusEnum.LENDING.name());
        List<OrdersInfo.PlanInfo> planInfoList = new ArrayList<>();
        OrdersInfo.PlanInfo planInfo = new OrdersInfo.PlanInfo();
        planInfo.setStageNo(1);
        planInfo.setWarrantyFee(100);
        planInfoList.add(planInfo);
        ordersInfo.setPlanInfoList(planInfoList);
        ordersInfoList.add(ordersInfo);
        loanOrdersInfo.setOrdersInfoList(ordersInfoList);
        when(loanClient.getLoanOrdersInfo(any())).thenReturn(loanOrdersInfo);
        doNothing().when(repayPlanService).initRepayPlan(argThat(argument -> {
            for (RepayPlanItemBo repayPlanItemBo : argument) {
                return repayPlanItemBo.getOrderId().equals(stagePlan.getOrderId());
            }
            return false;
        }));

        doNothing().when(clearingRepayRepository).saveRepayPlanBySyncPlan(any(), any());

        syncPlanService.syncPlan(context);
    }
}