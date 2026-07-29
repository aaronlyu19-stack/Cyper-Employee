package cn.caijiajia.channelcoreapi.service.repay.predicates;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.service.repay.predicates.multi.MultiAllOverduePredicate;
import cn.caijiajia.channelcoreapi.service.repay.predicates.multi.MultiIncludeOverduePredicate;
import cn.caijiajia.channelcoreapi.service.repay.predicates.multi.MultiNoOverduePredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 多期还款
 *
 * @author: wuqingwu
 * @create: 2025/02/11 15:35
 */
@Component
public class MultiRepayValidate extends BaseRepayValidate {

    private Predicate<RepayCheckPlanBO> multiRepayPredicates;

    @Autowired
    private MultiAllOverduePredicate multiAllOverduePredicate;
    @Autowired
    private MultiIncludeOverduePredicate multiIncludeOverduePredicate;
    @Autowired
    private MultiNoOverduePredicate multiNoOverduePredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        multiRepayPredicates = Predicates.and(
                multiAllOverduePredicate,
                multiIncludeOverduePredicate,
                multiNoOverduePredicate
        );
    }

    public void validate(RepayCheckPlanBO repayPlanBO) {
        multiRepayPredicates.apply(repayPlanBO);
    }
}
