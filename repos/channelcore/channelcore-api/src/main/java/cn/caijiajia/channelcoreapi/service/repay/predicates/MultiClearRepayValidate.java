package cn.caijiajia.channelcoreapi.service.repay.predicates;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.service.repay.predicates.clear.MultiAllOverdueClearPredicate;
import cn.caijiajia.channelcoreapi.service.repay.predicates.clear.MultiIncludeOverdueClearPredicate;
import cn.caijiajia.channelcoreapi.service.repay.predicates.clear.MultiNoOverdueClearPredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 多期结清还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 15:34
 */
@Component
public class MultiClearRepayValidate extends BaseRepayValidate {

    private Predicate<RepayCheckPlanBO> multiClearRepayPredicates;
    @Autowired
    private MultiAllOverdueClearPredicate multiAllOverdueClearPredicate;
    @Autowired
    private MultiIncludeOverdueClearPredicate multiIncludeOverdueClearPredicate;
    @Autowired
    private MultiNoOverdueClearPredicate multiNoOverdueClearPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        multiClearRepayPredicates = Predicates.and(
                multiAllOverdueClearPredicate,
                multiIncludeOverdueClearPredicate,
                multiNoOverdueClearPredicate
        );
    }

    public void validate(RepayCheckPlanBO repayPlanBO) {
        multiClearRepayPredicates.apply(repayPlanBO);
    }
}
