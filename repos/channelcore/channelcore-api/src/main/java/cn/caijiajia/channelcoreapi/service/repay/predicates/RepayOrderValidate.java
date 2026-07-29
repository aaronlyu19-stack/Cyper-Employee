package cn.caijiajia.channelcoreapi.service.repay.predicates;

import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.service.repay.predicates.order.CheckEarlySettleAfterRepayAdvancePredicate;
import cn.caijiajia.channelcoreapi.service.repay.predicates.order.CheckEarlySettleOnLendingDatePredicate;
import cn.caijiajia.channelcoreapi.service.repay.predicates.order.CheckEarlySettleOnRepayDatePredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 订单维度校验
 *
 * @author: wuqingwu
 * @create: 2025/02/11 14:40
 */
@Component
public class RepayOrderValidate implements InitializingBean {

    private Predicate<RepayCheckOrderBO> repayOrderPredicates;

    @Autowired
    private CheckEarlySettleOnLendingDatePredicate checkEarlySettleOnLendingDatePredicate;

    @Autowired
    private CheckEarlySettleOnRepayDatePredicate checkEarlySettleOnRepayDatePredicate;

    @Autowired
    private CheckEarlySettleAfterRepayAdvancePredicate checkEarlySettleAfterRepayAdvancePredicate;


    @Override
    public void afterPropertiesSet() throws Exception {
        repayOrderPredicates = Predicates.and(
                checkEarlySettleOnLendingDatePredicate,
                checkEarlySettleOnRepayDatePredicate,
                checkEarlySettleAfterRepayAdvancePredicate);
    }


    public void validate(RepayCheckOrderBO repayOrderBo) {
        repayOrderPredicates.apply(repayOrderBo);
    }


}
