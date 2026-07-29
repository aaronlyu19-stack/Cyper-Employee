package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.lendengine.base.BaseMockSupport;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;

import java.util.List;

public class PreLoanRouteSchemeProcessServiceTest extends BaseMockSupport {

    @InjectMocks
    private PreLoanRouteSchemeProcessService preLoanRouteSchemeProcessServiceUnderTest;


    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testDoProcessAction() {
        CustomerStrategyBoV3 customerStrategyBoV3 = toObject("mockData/CustomerLendPlanResp.json", CustomerStrategyBoV3.class);
        List<RepayTypeBoV3> processRepayTypes = customerStrategyBoV3.getProcessRepayTypes();
        LendRouteContextV3 context = new LendRouteContextV3();
        context.setLendRouteBoV3(LendRouteV3Bo.builder()
                .bizType("CASH")
                .lendSource("HB")
                .build());

        // 案例一：
        preLoanRouteSchemeProcessServiceUnderTest.dealLendMatchRepayTypeList(processRepayTypes, context);
        StageBoV3 stageBoV3 = processRepayTypes.get(0).getStageBoV3List().stream().filter(StageBoV3::isDefaultStage).findFirst().orElse(null);
        Assert.assertNotNull(stageBoV3);

        LendRouteV3Bo lendRouteV3Bo = LendRouteV3Bo.builder()
                .lendAmount(70000)
                .stage(12)
                .repayType("PLAN_REPAY")
                .build();
        // 案例二：
        preLoanRouteSchemeProcessServiceUnderTest.dealStageDowngrade(processRepayTypes, lendRouteV3Bo, context);

        LendRouteV3Bo lendRouteV3Bo1 = LendRouteV3Bo.builder()
                .lendAmount(912791)
                .stage(12)
                .repayType("PLAN_REPAY")
                .build();
        preLoanRouteSchemeProcessServiceUnderTest.dealStageDowngrade(processRepayTypes, lendRouteV3Bo1, context);
        // 案例四
        CustomerStrategyBoV3 customerStrategyBoV31 = toObject("mockData/CustomerLendPlanV2Resp.json", CustomerStrategyBoV3.class);
        LendRouteV3Bo lendRouteBoV3 = new LendRouteV3Bo();
        lendRouteBoV3.setLendAmount(500000);
        lendRouteBoV3.setRepayType("PLAN_REPAY");
        lendRouteBoV3.setStage(6);
        lendRouteBoV3.setBizType("CASH");
        LendRouteContextV3 contextV3 = LendRouteContextV3.builder().lendRouteBoV3(lendRouteBoV3).build();
        // 加工还款方式列表
        preLoanRouteSchemeProcessServiceUnderTest.dealLendMatchRepayTypeList(customerStrategyBoV31.getProcessRepayTypes(), contextV3);

        // 处理分期降级逻辑
        preLoanRouteSchemeProcessServiceUnderTest.dealStageDowngrade(customerStrategyBoV31.getProcessRepayTypes(), contextV3.getLendRouteBoV3(), contextV3);

        // 构建返回
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        lendRouteV3Resp.setMinLend(customerStrategyBoV31.getMinLendAmount());
        lendRouteV3Resp.setMaxLend(customerStrategyBoV31.getMaxLendAmount());
        lendRouteV3Resp.setRepayTypList(customerStrategyBoV31.getProcessRepayTypes());
        Assert.assertNotNull(lendRouteV3Resp);

    }
}
