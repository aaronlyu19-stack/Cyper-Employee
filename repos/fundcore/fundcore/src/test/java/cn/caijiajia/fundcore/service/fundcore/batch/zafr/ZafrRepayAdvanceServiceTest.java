package cn.caijiajia.fundcore.service.fundcore.batch.zafr;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.repay.income.zafr.ZafrIncomeNotifyService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

public class ZafrRepayAdvanceServiceTest extends BaseMockTest {

    @InjectMocks
    ZafrRepayAdvanceService service;
    @Mock
    private ZafrIncomeNotifyService zafrIncomeNotifyService;

    @Test
    public void execute() {
        when(stagePlanMapper.countByExample(any())).thenReturn(1);
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("CH1111");
        stagePlan.setStageNo(1);
        when(stagePlanMapper.selectByExample(any())).thenReturn(Arrays.asList(stagePlan));

        IncomeNotify incomeNotify = new IncomeNotify();
        IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
        notifyPlan.setRealRepayAmount(10);
        notifyPlan.setStageNo(1);
        incomeNotify.setNotifyPlans(Arrays.asList(notifyPlan));
        TransLog transLog = new TransLog();
        transLog.setRespInfo(JSONObject.toJSONString(incomeNotify));
        when(transLogService.selectTransLogs(any())).thenReturn(Arrays.asList(transLog));

        doNothing().when(zafrIncomeNotifyService).incomeNotify(any());

        service.execute(new Date());

    }
}