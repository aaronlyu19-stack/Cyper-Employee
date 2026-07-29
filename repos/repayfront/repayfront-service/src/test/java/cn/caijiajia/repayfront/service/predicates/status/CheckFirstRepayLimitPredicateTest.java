package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/08/30 18:14
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CheckFirstRepayLimitPredicateTest {

    @InjectMocks
    private CheckFirstRepayLimitPredicate checkFirstRepayLimitPredicate;


    @Test
    public void jTest(){
        //灰度内场景
        checkFirstRepayLimitPredicate.apply(RepayOrderBo.builder()
                .repayRule(RepayRuleBo.builder()
                        .changeNewRuleGrayFlag(true)
                        .build())
                .earlyClearRepay(false)
                .build());

        //灰度外场景
        checkFirstRepayLimitPredicate.apply(RepayOrderBo.builder()
                .repayRule(RepayRuleBo.builder()
                        .changeNewRuleGrayFlag(false)
                        .build())
                .earlyClearRepay(false)
                .build());

    }
}
