package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingFileComponentChangeBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer.ClearingFxFileAnalyzer;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingPlanSyncHandlerTest extends BaseMockTest {

    @InjectMocks
    ClearingPlanSyncHandler service;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    private ClearingFxFileAnalyzer clearingFxFileAnalyzer;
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
    private ClearingRepayRepository clearingRepayRepository;
    @Mock
    protected ClearingConfigs clearingConfigs;

    @Test
    public void handle() {
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund("SRCBANK");
        stageOrder.setAssetId("SRCBNAK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        when(fundConfigService.getProjectEndTime(anyString(), anyString())).thenReturn(DateUtils.addDay(new Date(), 1));

        RepayPlanItemBo origRepayPlan = new RepayPlanItemBo();
        origRepayPlan.setVersion(1);
        origRepayPlan.setStageNo(1);
        origRepayPlan.setDuePrincipal(1000);
        origRepayPlan.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        origRepayPlan.setLastActualRepaidDate(LocalDateUtils.localDate2String(LocalDate.now().minusDays(1), DateStyle.YYYY_MM_DD));
        when(repayPlanService.getRepayPlan(anyLong(),anyInt())).thenReturn(null).thenReturn(origRepayPlan);

        doNothing().when(clearingSyncPlanService).syncPlan(any());

        doNothing().when(clearingSyncPlanService).syncPlan(any());
        doNothing().when(repayPlanSnapshotService).recordSnapshot(anyList(), anyMap(), any());

        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBos = new ArrayList<>();
        ClearingFileComponentChangeBo clearingFileComponentChangeBo = new ClearingFileComponentChangeBo();
        clearingFileComponentChangeBo.setStageOrderNo("Ch111");
        clearingFileComponentChangeBo.setStageNo("1");
        RepayPlanAmountItemBo amountItemBo = new RepayPlanAmountItemBo();
        amountItemBo.setPrincipal(100);
        clearingFileComponentChangeBo.setDueAmountItem(amountItemBo);
        clearingFileComponentChangeBos.add(clearingFileComponentChangeBo);
        when(clearingFxFileAnalyzer.readFileAndAnalyze(any())).thenReturn(clearingFileComponentChangeBos);

        ClearingSyncComponentBo clearingSyncComponentBo = new ClearingSyncComponentBo();
        clearingSyncComponentBo.setBank("SRCBNAK");
        clearingSyncComponentBo.setFileType(SyncFileComponentType.COMMON);
        when(clearingCheckHelper.supportBank(any())).thenReturn(true);
        doNothing().when(clearingRepayRepository).updateRepayPlanByDueAdjust(anyList(), anyMap());

        service.handle(clearingSyncComponentBo);
    }

    @Test
    public void getComponentType() {
    }
}