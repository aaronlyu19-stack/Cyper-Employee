package cn.caijiajia.channelcoreapi.service.repay.predicates;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.service.repay.predicates.clear.SingleEarlyClearPredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 单期结清校验
 *
 * @author: wuqingwu
 * @create: 2025/02/11 15:34
 */
@Component
public class SingleClearRepayValidate extends BaseRepayValidate {

    private Predicate<RepayCheckPlanBO> singleClearRepayPredicates;

    @Autowired
    private SingleEarlyClearPredicate singleEarlyClearPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        singleClearRepayPredicates = Predicates.and(singleEarlyClearPredicate);
    }

    public void validate(RepayCheckPlanBO repayPlanBO) {
        singleClearRepayPredicates.apply(repayPlanBO);
    }
}
