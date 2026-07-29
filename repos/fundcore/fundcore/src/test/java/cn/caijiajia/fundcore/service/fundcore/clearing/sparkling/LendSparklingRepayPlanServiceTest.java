package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingLogDto;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingLogService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public class LendSparklingRepayPlanServiceTest extends BaseMockTest {

    @InjectMocks
    LendSparklingRepayPlanService service;
    @Mock
    protected ClearingLogService clearingLogService;
    @Mock
    private RepayPlanService repayPlanService;
    @Test
    public void saveRepayPlan() {
        SparklingRepayPlanDto dto = new SparklingRepayPlanDto();
        dto.setStageOrderNo("CH111");
        SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo itemBo = new SparklingRepayPlanDto.SparklingRepayPlanAmountItemBo();
        itemBo.setStageNo(1);
        dto.setAmountItemBos(Arrays.asList(itemBo));
        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("SRCBANK");
        stageOrder.setId(1);
        stageOrder.setStageOrderNo("CH111");
        when(stageOrderService.getStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);

        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayPlanItemBo.setStageNo(1);
        repayPlanItemBo.setVersion(1);
        repayPlanItemBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        repayPlanItemBo.setUnpaidTotalAmount(0);
        when(repayPlanService.listRepayPlan(any())).thenReturn(Arrays.asList(repayPlanItemBo));

        ClearingLogDto clearingLogDto = new ClearingLogDto();
        clearingLogDto.setStageOrderNo("CH111");
        clearingLogDto.setStageNo(1);
        clearingLogDto.setFund("SRCBANK");
        clearingLogDto.setId(1L);
        when(clearingLogService.listClearingLog(anyString())).thenReturn(Arrays.asList(clearingLogDto));
        when(clearingLogService.updateLog(any())).thenReturn(1);
        service.saveRepayPlan(dto);
    }

    @Test
    public void saveOrUpdateByRepayPlan() {

        when(clearingLogService.batchSaveLog(any())).thenReturn(1);

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund("SRCBANK");
        stageOrder.setId(1);
        stageOrder.setStageOrderNo("CH111");

        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        repayPlanItemBo.setStageNo(1);
        repayPlanItemBo.setVersion(1);
        repayPlanItemBo.setFundStatus(ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        repayPlanItemBo.setUnpaidTotalAmount(0);
        service.saveOrUpdateByRepayPlan(stageOrder, Arrays.asList(repayPlanItemBo));
    }
}