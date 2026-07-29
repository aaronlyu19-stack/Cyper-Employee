package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.BaseMockTest;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

public class CheckOverduePartRepayServiceTest extends BaseMockTest {

    @InjectMocks
    private CheckOverduePartRepayService service;

    @Test
    public void testCheckRepay(){
        //准备测试数据
        String bank = "bank";
        List<String> checkItems = null;

        List<StagePlan> stagePlans = new ArrayList<>();
        StagePlan stagePlan = new StagePlan();
        stagePlan.setStageOrderNo("orderNo");
        stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.toString());
        stagePlans.add(stagePlan);

        List<RepayReq.StagePlanBo> plans = new ArrayList<>();

        Map<String, Integer> resultMap = new HashMap<>();
        resultMap.put(RepayCheckEnum.IS_MARGINED.toString(),-1);

        when(stagePlanService.getStagePlanByStageOrderNo(stagePlan.getStageOrderNo())).thenReturn(stagePlans);
        when(stagePlanService.isOverdue(stagePlan)).thenReturn(true);

        try {
            service.checkRepay(bank,checkItems,stagePlans,plans,resultMap,new RepayReq());
        }catch (Exception e){
            Assert.assertEquals("不支持逾期多期时单期还款",e.getMessage());
        }
    }

}