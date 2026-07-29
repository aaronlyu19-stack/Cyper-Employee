package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer.ClearingBenefitFxFileAnalyzer;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingBenefitPlanSyncHandlerTest extends BaseMockTest {

    @InjectMocks
    ClearingBenefitPlanSyncHandler service;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    private ClearingBenefitFxFileAnalyzer clearingBenefitFxFileAnalyzer;
    @Mock
    protected RepayPlanService repayPlanService;
    @Mock
    protected RepayPlanSnapshotService repayPlanSnapshotService;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    protected ClearingSyncPlanService clearingSyncPlanService;
    @Mock
    private FundConfigService fundConfigService;
    @Mock
    protected ClearingConfigs clearingConfigs;
    @Mock
    private ClearingRepayRepository clearingRepayRepository;
    @Mock
    protected CjjRabbitTemplate rabbitTemplate;

    @Test
    public void handle() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund("SRCBANK");
        stageOrder.setAssetId("SRCBNAK");
        stageOrder.setStageOrderNo("CH11");
        when(stageOrderService.getStageOrderByLoanReceiptNo(anyString())).thenReturn(stageOrder);

        when(fundConfigService.getProjectEndTime(anyString(), anyString())).thenReturn(DateUtils.addDay(new Date(), 1));

        RepayPlanItemBo origRepayPlan = new RepayPlanItemBo();
        origRepayPlan.setVersion(1);
        origRepayPlan.setStageNo(1);
        origRepayPlan.setDuePrincipal(1000);
        origRepayPlan.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        origRepayPlan.setLastActualRepaidDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYY_MM_DD));
        when(repayPlanService.getRepayPlan(anyLong(), anyInt())).thenReturn(null).thenReturn(origRepayPlan);

        doNothing().when(clearingSyncPlanService).syncPlan(any());

        doNothing().when(clearingSyncPlanService).syncPlan(any());
        doNothing().when(repayPlanSnapshotService).recordSnapshot(anyList(), anyMap(), any());

        when(clearingConfigs.getFileSyncDueComponentBanks()).thenReturn(new ArrayList<>());
        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBos = new ArrayList<>();
        ClearingFileComponentChangeBo clearingFileComponentChangeBo = new ClearingFileComponentChangeBo();
        clearingFileComponentChangeBo.setStageOrderNo("Ch111");
        clearingFileComponentChangeBo.setStageNo("1");
        clearingFileComponentChangeBo.setLoanNo("CH111");
        RepayPlanAmountItemBo amountItemBo = new RepayPlanAmountItemBo();
        amountItemBo.setPrincipal(100);
        clearingFileComponentChangeBo.setDueAmountItem(amountItemBo);
        RepayPlanActualAmountItemBo repayPlanActualAmountItemBo = new RepayPlanActualAmountItemBo();
        repayPlanActualAmountItemBo.setActualRepaidPrincipal(100);
        clearingFileComponentChangeBo.setActualAmountItem(repayPlanActualAmountItemBo);
        clearingFileComponentChangeBo.setFundRepaidTime("2022-06-01");
        clearingFileComponentChangeBos.add(clearingFileComponentChangeBo);
        when(clearingBenefitFxFileAnalyzer.readFileAndAnalyze(any())).thenReturn(clearingFileComponentChangeBos);

        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(stagePlanService).updateByPrimaryKey(any());

        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("SRCBNAK");
        clearingSyncComponentBo.setFileType(SyncFileComponentType.COMMON);
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);

        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(), anyMap());
        when(clearingConfigs.getSupportSettlementMsgBanks()).thenReturn(Arrays.asList(stageOrder.getFund()));
        doNothing().when(rabbitTemplate).convertAndSend(anyString(),isNull(),any(FundCoreRepayPlanBo.class));
        service.handle(clearingSyncComponentBo);
    }

    @Test
    public void handle2() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund("SRCBANK");
        stageOrder.setAssetId("SRCBNAK");
        stageOrder.setStageOrderNo("CH11");
        when(stageOrderService.getStageOrderByLoanReceiptNo(anyString())).thenReturn(stageOrder);

        when(fundConfigService.getProjectEndTime(anyString(), anyString())).thenReturn(DateUtils.addDay(new Date(), 1));

        RepayPlanItemBo origRepayPlan = new RepayPlanItemBo();
        origRepayPlan.setVersion(1);
        origRepayPlan.setStageNo(1);
        origRepayPlan.setDuePrincipal(1000);
        origRepayPlan.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
        origRepayPlan.setLastActualRepaidDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYY_MM_DD));
        when(repayPlanService.getRepayPlan(anyLong(), anyInt())).thenReturn(null).thenReturn(origRepayPlan);

        doNothing().when(clearingSyncPlanService).syncPlan(any());

        doNothing().when(clearingSyncPlanService).syncPlan(any());
        doNothing().when(repayPlanSnapshotService).recordSnapshot(anyList(), anyMap(), any());

        when(clearingConfigs.getFileSyncDueComponentBanks()).thenReturn(new ArrayList<>());
        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBos = new ArrayList<>();
        ClearingFileComponentChangeBo clearingFileComponentChangeBo = new ClearingFileComponentChangeBo();
        clearingFileComponentChangeBo.setStageOrderNo("Ch111");
        clearingFileComponentChangeBo.setStageNo("1");
        clearingFileComponentChangeBo.setLoanNo("CH111");
        RepayPlanAmountItemBo amountItemBo = new RepayPlanAmountItemBo();
        amountItemBo.setPrincipal(100);
        clearingFileComponentChangeBo.setDueAmountItem(amountItemBo);
        RepayPlanActualAmountItemBo repayPlanActualAmountItemBo = new RepayPlanActualAmountItemBo();
        repayPlanActualAmountItemBo.setActualRepaidPrincipal(100);
        clearingFileComponentChangeBo.setActualAmountItem(repayPlanActualAmountItemBo);
        clearingFileComponentChangeBo.setFundRepaidTime("2022-06-01");
        clearingFileComponentChangeBos.add(clearingFileComponentChangeBo);
        when(clearingBenefitFxFileAnalyzer.readFileAndAnalyze(any())).thenReturn(clearingFileComponentChangeBos);

        StagePlan stagePlan = new StagePlan();
        when(stagePlanService.getStagePlan(anyString(), anyInt())).thenReturn(stagePlan);
        doNothing().when(stagePlanService).updateByPrimaryKey(any());

        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("SRCBNAK");
        clearingSyncComponentBo.setFileType(SyncFileComponentType.COMMON);
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);

        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(), anyMap());
        when(clearingConfigs.getSupportSettlementMsgBanks()).thenReturn(Arrays.asList(stageOrder.getFund()));
        doNothing().when(rabbitTemplate).convertAndSend(anyString(),isNull(),any(FundCoreRepayPlanBo.class));
        service.handle(clearingSyncComponentBo);
    }

    @Test
    public void getComponentType() {
    }
}