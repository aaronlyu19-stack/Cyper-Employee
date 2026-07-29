package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.predicates.status.*;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/07/04.
 */
@Component
public class OrderStatusValidate implements InitializingBean {

    private Predicate<RepayOrderBo> orderStatusPredicates;

    @Autowired
    private CheckFundDarkPeriodPredicate checkFundDarkPeriodPredicate;

    @Autowired
    private CheckFundDownGradingPredicate checkFundDownGradingPredicate;

    @Autowired
    private CheckFirstRepayLimitPredicate checkFirstRepayLimitPredicate;

    @Autowired
    private CheckPlanWithholdPredicate checkPlanWithholdPredicate;

    @Autowired
    private CheckOrderWriteOffPredicate checkOrderWriteOffPredicate;

    @Autowired
    private CheckRepayDegradationPredicate checkRepayDegradationPredicate;

    /**
     * 灵活还款业务相关校验规则
     */
    @Autowired
    private CheckFreeRepayConfigPredicate checkFreeRepayConfigPredicate;

    /**
     * 订单提前还款后订单结清
     */
    @Autowired
    private CheckOnlineEarlySettleAfterEarlyRepayPredicate checkOnlineEarlySettleAfterEarlyRepayPredicate;
    /**
     * 订单提前还款后订单结清
     */
    @Autowired
    private CheckRepayDateEarlyClearRepayPredicate checkRepayDateEarlyClearRepayPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        orderStatusPredicates = Predicates.and(
                checkRepayDegradationPredicate,
                checkFundDownGradingPredicate,
                checkOrderWriteOffPredicate,
                checkFundDarkPeriodPredicate,
                checkFirstRepayLimitPredicate,
                checkPlanWithholdPredicate,
                checkFreeRepayConfigPredicate,
                checkOnlineEarlySettleAfterEarlyRepayPredicate,
                checkRepayDateEarlyClearRepayPredicate);
    }

    public void validate(RepayOrderBo repayOrderBo) {
        orderStatusPredicates.apply(repayOrderBo);
    }

}
