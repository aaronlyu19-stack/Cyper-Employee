package cn.caijiajia.repayengine.service.route.decisionroute;

import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.util.BizCodeGather;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/12 16:52
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class DecisionRouteFactCreatorTest {

    @InjectMocks
    private DecisionRouteFactCreator decisionRouteFactCreator;

    @Test
    public void jTest() {
        decisionRouteFactCreator.calcPartRepayByPlanAmount(Lists.newArrayList(),false,10);
        decisionRouteFactCreator.calcPartRepayByPlanAmount(Lists.newArrayList(),true,10);


        decisionRouteFactCreator.calcDownAllAmount(StageOrderWrapper.StagePlan.builder().build());
        decisionRouteFactCreator.calcDownAmountForStagePlan(StageOrderWrapper.StagePlan.builder().build());

        decisionRouteFactCreator.calcDownAmountForStagePlan(StagePlanItem.builder().build());
        decisionRouteFactCreator.calcDownAllAmount(StagePlanItem.builder().build());
        decisionRouteFactCreator.intValue(1);
//        decisionRouteFactCreator.notZero(1);
    }
}
