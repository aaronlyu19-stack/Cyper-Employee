package cn.caijiajia.fundcore.service.fundcore.clearing.sparkling;

import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.bo.clearing.ClearingContext;
import cn.caijiajia.fundcore.bo.clearing.SparklingRepayPlanDto;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.AbstractClearingRepayHandler;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class RepaySparklingRepayPlanServiceTest extends BaseMockTest {

    @InjectMocks
    RepaySparklingRepayPlanService service;
    @Mock
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Test
    public void saveRepayPlan() {
        when(clearingRepayHandlerFactory.findHandler(any())).thenReturn(new AbstractClearingRepayHandler() {
            @Override
            public void handle(ClearingContext clearingContext) {

            }

            @Override
            public String bizType() {
                return null;
            }
        });
        service.saveRepayPlan(new SparklingRepayPlanDto());

    }
}