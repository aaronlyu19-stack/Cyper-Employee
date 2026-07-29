package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import org.assertj.core.util.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/08/30 18:04
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CheckPartRepayPredicateTest {

    @InjectMocks
    private CheckPartRepayPredicate checkPartRepayPredicate;

    @Mock
    private RepayCommonService repayCommonService;

    @Test
    public void jTest(){

        List<RepayOrderBo> orderBoList = Lists.newArrayList();
        checkPartRepayPredicate.apply(orderBoList);

        RepayOrderBo repayOrderBo = RepayOrderBo.builder().repayRule(RepayRuleBo.builder().build())
                .repayPlanBoList(Lists.newArrayList())
                .uid("11111111")
                .build();
        orderBoList.add(repayOrderBo);

        Mockito.when(repayCommonService.isPartRepayByAmt4StagePlan(Mockito.any())).thenReturn(false);
        checkPartRepayPredicate.apply(orderBoList);


    }
}

