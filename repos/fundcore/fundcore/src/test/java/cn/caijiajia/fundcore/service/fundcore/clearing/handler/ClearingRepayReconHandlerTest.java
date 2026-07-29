package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.queryplan.ClearingFetchRepayPlanFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.AbstractRepayReconBuilder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder.ClearingRepayReconBuilderFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingRepayReconHandlerTest extends BaseMockTest {

    @InjectMocks
    private ClearingRepayReconHandler repayReconHandler;
    @Mock
    protected RepayPlanService repayPlanService;
    @Mock
    protected ClearingRepayRepository clearingRepayRepository;
    @Mock
    protected Configs configs;
    @Mock
    private ClearingSyncPlanService syncPlanService;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    private ClearingConfigs clearingConfigs;
    @Mock
    private ClearingRepayReconBuilderFactory clearingRepayReconBuilderFactory;


    @Before
    public void init() {
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);
        when(clearingConfigs.getReconNotFillDueBanks()).thenReturn(Arrays.asList(BankEnum.FENQILEFUND.name()));
    }


    @Test
    public void testCommonHandle() {
        ClearingRepayReconContext clearingRepayReconContext = new ClearingRepayReconContext();
        ClearingRepayReconBo repayReconBo = new ClearingRepayReconBo();
        repayReconBo.setTransId("2020111111");
        repayReconBo.setStage("1");
        repayReconBo.setStageOrder("CH111111");
        RepayPlanAmountItemBo actualRepaidAmountItem = new RepayPlanAmountItemBo();
        actualRepaidAmountItem.setPrincipal(1000);
        repayReconBo.setRepayPlanAmountItem(actualRepaidAmountItem);
        clearingRepayReconContext.setClearingRepayReconBo(repayReconBo);
        clearingRepayReconContext.setIfAccum(true);
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.FENQILEFUND.name());

        doNothing().when(syncPlanService).syncPlan(any());

        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setStageOrderNo("CH111111");
        stageOrder.setFund(BankEnum.FENQILEFUND.name());
        when(stageOrderService.getStageOrderLoanReceiptNo(eq(repayReconBo.getTransId()))).thenReturn(null);
        when(stageOrderService.getStageOrderByStageOrderNo(eq(repayReconBo.getStageOrder()))).thenReturn(stageOrder);

        List<StagePlan> stagePlanList = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageNo(1);
        stagePlanList.add(stagePlan);
        when(stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo())).thenReturn(stagePlanList);

        RepayPlanItemBo origRepayPlan = new RepayPlanItemBo();
        origRepayPlan.setVersion(1);
        origRepayPlan.setStageNo(1);
        origRepayPlan.setDuePrincipal(1000);
        origRepayPlan.setLastActualRepaidDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYY_MM_DD));
        when(repayPlanService.getRepayPlan(eq(stageOrder.getId().longValue()), eq(Integer.parseInt(repayReconBo.getStage()))))
                .thenReturn(null).thenReturn(origRepayPlan);

        doNothing().when(clearingRepayRepository).updateRepayPlanByRecon(any(RepayPlanItemBo.class),any(RepayPlanItemBo.class));

        when(transLogService.listTransLogByStageRange(anyString(), anyString(), any())).thenReturn(null);

        when(clearingRepayReconBuilderFactory.getBuilder(any())).thenReturn(new AbstractRepayReconBuilder() {
            @Override
            public RepayPlanItemBo buildPlan(ClearingRepayReconBo clearingRepayReconBo, BuildItemBo buildItemBo) {
                return new RepayPlanItemBo();
            }

            @Override
            public boolean supportBuild(BuildItemBo buildItemBo) {
                return false;
            }
        });
        repayReconHandler.handle(clearingRepayReconContext);
    }
}