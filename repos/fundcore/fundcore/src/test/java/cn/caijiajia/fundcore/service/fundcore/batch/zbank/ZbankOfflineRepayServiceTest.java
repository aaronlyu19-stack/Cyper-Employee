package cn.caijiajia.fundcore.service.fundcore.batch.zbank;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.repay.message.zbank.ZbankRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZbankOfflineRepayServiceTest extends BaseMockTest {

    @InjectMocks
    ZbankOfflineRepayService service;
    @Mock
    private ZbankRepaySuccessService zbankRepaySuccessService;


    @Test
    public void execute() {

        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH111");
        stagePlan.setStageNo(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        StageOrder stageOrder = new StageOrder();
        stageOrder.setFund(BankEnum.SRCBANK.name());
        stageOrder.setAssetId("SRCBANK_ZHX");
        when(stageOrderService.getStageOrderByStageOrderNo(any())).thenReturn(stageOrder);

        doNothing().when(zbankRepaySuccessService).doAfterStagePlanPayOff(any());
        service.execute(new Date());
    }
}