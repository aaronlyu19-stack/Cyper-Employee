package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.ClearingRepaySuccessBuilder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.ClearingRepaySuccessBuilderFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRepaySuccessHandlerTest extends BaseMockTest {

    @InjectMocks
    private ClearingRepaySuccessHandler repaySuccessHandler;
    @Mock
    protected RepayPlanService repayPlanService;
    @Mock
    protected RepayPlanSnapshotService repayPlanSnapshotService;
    @Mock
    protected ClearingFetchRepayPlanFactory fetchRepayPlanFactory;
    @Mock
    protected Configs configs;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    private ClearingSyncPlanService syncPlanService;
    @Mock
    private ClearingCommonService clearingCommonService;
    @Mock
    private ClearingRepayRepository clearingRepayRepository;
    @Mock
    private ClearingRepaySuccessBuilderFactory clearingRepaySuccessBuilderFactory;


    @Before
    public void setUp()  {
    }

    @Test
    public void testUnSupportBank() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(false);
        ClearingRepaySuccessContext repaySuccessContext = new ClearingRepaySuccessContext();
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBank(BankEnum.AIBANK.name());
        repaySuccessContext.setRepayTransBo(repayTransBo);
        repaySuccessHandler.handle(repaySuccessContext);
    }

    @Test
    public void testSuccessHandle() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);
        TransLog transLog = new TransLog();
//        when(transLogService.getTransLogNoBlobByBizSerial(anyString())).thenReturn(null);
        when(transLogService.getTransLogNoBlobByCondition(any())).thenReturn(transLog);
        ClearingRepaySuccessContext repaySuccessContext = new ClearingRepaySuccessContext();
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBank(BankEnum.FENQILEFUND.name());
        repayTransBo.setLoanNo("L2020000001");
        repayTransBo.setOrderNo("20200000002");
        repayTransBo.setStageNoList(Arrays.asList(1));
        repaySuccessContext.setRepayTransBo(repayTransBo);

        String lockKey = String.format("CLEARING_REPAY_SUCCESS:%s:%s", repayTransBo.getBank(), repayTransBo.getLoanNo());
        when(distributedLock.lock(any())).thenReturn(null);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        when(stageOrderService.getStageOrderByStageOrderNo(eq(repayTransBo.getOrderNo()))).thenReturn(stageOrder);

//        doNothing().when(syncPlanService).syncPlan(any());

//        when(fetchRepayPlanFactory.getHandler(eq(repayTransBo.getBank()),anyString())).thenReturn(new ClearingFetchRepayPlanService() {
//
//            @Override
//            public RepayPlanStoreResult queryAssetRepayPlan(ClearingQueryAssetPlanContext context) {
//                RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
//                List<RepayPlanStoreResult.RepayPlan> assetPlans = new ArrayList<>();
//                RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
//                repayPlan.setStageNo(1);
//                repayPlan.setCurrentStatus(BankPlanStatusEnum.LENDING);
//                assetPlans.add(repayPlan);
//                repayPlanStoreResult.setPlans(assetPlans);
//                return repayPlanStoreResult;
//            }
//
//            @Override
//            public List<String> supportBanks() {
//                return Arrays.asList(BankEnum.FENQILEFUND.name());
//            }
//        });

        List<StagePlan> stagePlanList = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlanList.add(stagePlan);
        when(stagePlanService.getStagePlanByStageOrderNo(eq(repayTransBo.getOrderNo()))).thenReturn(stagePlanList);

        List<RepayPlanItemBo> currRepayPlanList = new ArrayList<>();
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayPlanItemBo.setStageNo(1);
        repayPlanItemBo.setVersion(1);
        repayPlanItemBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        repayPlanItemBo.setUnpaidTotalAmount(0);
        currRepayPlanList.add(repayPlanItemBo);
        when(repayPlanService.listRepayPlan(any())).thenReturn(currRepayPlanList);

        String assPlanJson = "[{\"breachEarlySettle\":0,\"components\":[{\"amount\":33333,\"type\":\"PRINCIPAL\"},{\"amount\":1058,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":34391,\"type\":\"AMOUNT\"}],\"currentStatus\":\"PAY_OFF\",\"damageFee\":0,\"interest\":1058,\"paidAmount\":6666,\"principal\":33333,\"realComponents\":[{\"amount\":8888,\"type\":\"PRINCIPAL\"},{\"amount\":58,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":6666,\"type\":\"AMOUNT\"}],\"repayDate\":1584633600000,\"stageNo\":1,\"totalAmount\":34391},{\"breachEarlySettle\":0,\"components\":[{\"amount\":33333,\"type\":\"PRINCIPAL\"},{\"amount\":1058,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":34391,\"type\":\"AMOUNT\"}],\"currentStatus\":\"LENDING\",\"damageFee\":0,\"interest\":1058,\"principal\":33333,\"realComponents\":[{\"amount\":0,\"type\":\"PRINCIPAL\"},{\"amount\":0,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"AMOUNT\"}],\"remainAmount\":34391,\"repayDate\":1587312000000,\"stageNo\":2,\"totalAmount\":34391},{\"breachEarlySettle\":0,\"components\":[{\"amount\":33334,\"type\":\"PRINCIPAL\"},{\"amount\":1058,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":34392,\"type\":\"AMOUNT\"}],\"currentStatus\":\"LENDING\",\"damageFee\":0,\"interest\":1058,\"principal\":33334,\"realComponents\":[{\"amount\":0,\"type\":\"PRINCIPAL\"},{\"amount\":0,\"type\":\"FEE\"},{\"amount\":0,\"type\":\"WARRANTY_FEE\"},{\"amount\":0,\"type\":\"INTEREST\"},{\"amount\":0,\"type\":\"COMPOUND_INTEREST\"},{\"amount\":0,\"type\":\"AMOUNT\"}],\"remainAmount\":34392,\"repayDate\":1589904000000,\"stageNo\":3,\"totalAmount\":34392}]";
        List<RepayPlanStoreResult.RepayPlan> jsonArray = JSONArray.parseArray(assPlanJson,RepayPlanStoreResult.RepayPlan.class);

        when(clearingRepaySuccessBuilderFactory.getBuilder(any())).thenReturn(new ClearingRepaySuccessBuilder() {
            @Override
            public List<RepayPlanItemBo> buildPlan(BuildItemBo buildItemBo) {
                RepayPlanItemBo bo = new RepayPlanItemBo();
                bo.setStageNo(1);
                bo.setVersion(1);
                bo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
                bo.setUnpaidTotalAmount(1);
                bo.setUnpaidPrincipal(1);
                bo.setDuePrincipal(1);
                return Arrays.asList(bo);
            }

            @Override
            public boolean supportBuild(StageOrder stageOrder) {
                return false;
            }

            @Override
            public boolean supportInterfaceSettlement(StageOrder stageOrder) {
                return false;
            }
        });
        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(), anyMap());
//        when(clearingCommonService.listAssetPlan(any())).thenReturn(jsonArray);
//        doNothing().when(repayPlanService).updateRepayPlan(anyList());

        doNothing().when(distributedLock).unlock(any());
        repaySuccessHandler.handle(repaySuccessContext);

    }
}