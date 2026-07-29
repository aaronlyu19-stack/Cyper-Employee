package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingSparklingRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingCommonService;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.redis.client.DistributedLock;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ClearingSparklingRepayPlanHandlerTest extends BaseMockTest {

    @InjectMocks
    ClearingSparklingRepayPlanHandler service;
    @Mock
    private RepayPlanService repayPlanService;
    @Mock
    private ClearingCheckHelper clearingCheckHelper;
    @Mock
    protected DistributedLock distributedLock;
    @Mock
    protected ClearingCommonService clearingCommonService;
    @Mock
    protected ClearingSyncPlanService clearingSyncPlanService;
    @Mock
    protected ClearingRepayRepository clearingRepayRepository;
    @Mock
    protected ClearingConfigs clearingConfigs;

    @Test
    public void handle() {

        when(distributedLock.lock(any())).thenReturn(null);
        doNothing().when(distributedLock).unlock(any());

        when(clearingCheckHelper.supportBank(any())).thenReturn(true);
        StageOrder stageOrder = new StageOrder();
        stageOrder.setId(1);
        stageOrder.setFund("SRCBANK");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayPlanItemBo.setVersion(1);
        repayPlanItemBo.setDuePrincipal(1);
        repayPlanItemBo.setDueInterest(1);
        repayPlanItemBo.setDueFee(1);
        repayPlanItemBo.setOrigDuePrincipal(1);
        repayPlanItemBo.setStageNo(1);
        repayPlanItemBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        RepayPlanItemBo repayPlanItemBo1 = new RepayPlanItemBo();
        repayPlanItemBo1.setVersion(1);
        repayPlanItemBo1.setDuePrincipal(1);
        repayPlanItemBo1.setDueInterest(1);
        repayPlanItemBo1.setDueFee(1);
        repayPlanItemBo1.setOrigDuePrincipal(1);
        repayPlanItemBo1.setStageNo(2);
        repayPlanItemBo1.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        when(repayPlanService.listRepayPlan(anyLong())).thenReturn(null).thenReturn(Arrays.asList(repayPlanItemBo, repayPlanItemBo1));

        doNothing().when(clearingSyncPlanService).syncPlan(any());

        doNothing().when(clearingRepayRepository).updateRepayPlanBySparklingRepay(anyList(),anyMap());

        ClearingSparklingRepayPlanContext context = new ClearingSparklingRepayPlanContext();
        SparklingRepayPlanDto repayPlanDto = new SparklingRepayPlanDto();
        repayPlanDto.setBank("SRCBANK");
        repayPlanDto.setStageOrderNo("Ch111");
        SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo itemBo = new SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo();
        itemBo.setStageNo(1);
        repayPlanDto.setAmountItemBos(Arrays.asList(itemBo));
        context.setRepayPlanDto(repayPlanDto);
        service.handle(context);
    }
}