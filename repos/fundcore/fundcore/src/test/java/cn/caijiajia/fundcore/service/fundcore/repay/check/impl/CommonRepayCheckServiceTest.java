package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import com.google.common.collect.Lists;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

public class CommonRepayCheckServiceTest extends BaseMockTest {

    @InjectMocks
    private CommonRepayCheckService service;
    @Mock
    private StageService stageService;

    @Test
    public void testCheck() {
        String bank = "bank";
        List<RepayReq.StagePlanBo> plans = Lists.newArrayList();

        try {
            service.check(bank,plans);
        }catch (Exception e){
            Assert.assertEquals("请求参数错误",e.getMessage());
        }

        plans.add(RepayReq.StagePlanBo.builder().stageOrderNo("orderNo").build());
        when(stageService.queryStageOrderByStageOrderNo(anyString())).thenReturn(null);
        try {
            service.check(bank,plans);
        }catch (Exception e){
            Assert.assertEquals("找不到订单",e.getMessage());
        }

        StageOrder stageOrder = new StageOrder();
        stageOrder.setBizDate(new Date());
        when(stageService.queryStageOrderByStageOrderNo(anyString())).thenReturn(stageOrder);
//        when(LocalDateUtils.dateToLocalDate(stageOrder.getBizDate())).thenReturn(LocalDate.now());
        try {
            service.check(bank,plans);
        }catch (Exception e){
            Assert.assertEquals("放款当天不支持还款",e.getMessage());
        }

        StageOrder stageOrder1 = new StageOrder();
        stageOrder.setBizDate(new Date());
    }
}