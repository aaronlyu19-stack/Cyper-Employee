package cn.caijiajia.fundcore.service.fundcore.batch.qinno;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class QinnoBankPushCompServiceTest extends BaseMockTest {

    @InjectMocks
    QinnoBankPushCompService service;
    @Mock
    private BizFlowFactory bizFlowFactory;

    @Test
    public void getCount() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        service.getCount(new Date());
    }

    @Test
    public void execute() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);

        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setStageNo(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));
        when(transLogMapper.selectByExample(any())).thenReturn(null);
        Map<String, Map<String, Object>> bankProperties = new HashMap<>();
        Map<String, Object> map = new HashMap<>();
        map.put("marginHour", 24);
        map.put("marginMinute", 0);
        bankProperties.put(BankEnum.QINNOBANK.toString(), map);
        when(configs.getBankProperties()).thenReturn(bankProperties);

        StageOrder stageOrder = new StageOrder();
        when(stageOrderService.getStageOrderByStageOrderNo((anyString()))).thenReturn(stageOrder);
        doNothing().when(bizFlowFactory).createBizFlow(anyString(), anyString(), anyMap(), any());
        service.execute(new Date());
    }

    @Test
    public void handle() {
    }

    @Test
    public void limit() {
    }
}