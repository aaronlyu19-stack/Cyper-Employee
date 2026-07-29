package cn.caijiajia.channelcoreapi.service.repay.predicates;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.service.repay.predicates.single.*;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 单期还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 15:34
 */
@Component
public class SingleRepayValidate extends BaseRepayValidate {

    private Predicate<RepayCheckPlanBO> singleRepayPredicates;

    @Autowired
    private SingleOverduePartRepayPredicate singleOverduePartRepayPredicate;
    @Autowired
    private SingleOverdueRepayPredicate singleOverdueRepayPredicate;
    @Autowired
    private SinglePartRepayAdvancePredicate singlePartRepayAdvancePredicate;
    @Autowired
    private SingleRepayAdvancePredicate singleRepayAdvancePredicate;
    @Autowired
    private SingleRepayDatePartRepayPredicate singleRepayDatePartRepayPredicate;
    @Autowired
    private SingleRepayDateRepayPredicate singleRepayDateRepayPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        singleRepayPredicates = Predicates.and(
                singleOverduePartRepayPredicate,
                singleOverdueRepayPredicate,
                singlePartRepayAdvancePredicate,
                singleRepayAdvancePredicate,
                singleRepayDatePartRepayPredicate,
                singleRepayDateRepayPredicate
        );
    }

    public void validate(RepayCheckPlanBO repayPlanBO) {
        singleRepayPredicates.apply(repayPlanBO);
    }
}
