package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.predicates.check.*;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/07/07.
 */
@Component
public class RepayCheckValidate implements InitializingBean {

    @Autowired
    private CheckDownGradingPredicate checkDownGradingPredicate;

    @Autowired
    private CheckAvailableRepaymentPredicate checkAvailableRepaymentPredicate;

    @Autowired
    private CheckSameFundPartyPredicate checkSameFundPartyPredicate;

    @Autowired
    private CheckCanPackRepayPredicate checkCanPackRepayPredicate;

    @Autowired
    private CheckStagePlanNoPredicate checkStagePlanNoPredicate;

    @Autowired
    private AssembleByFundConfigsPredicate assembleByFundConfigsPredicate;

    @Autowired
    private CheckStageOrderIncomePredicate checkStageOrderIncomePredicate;

    @Autowired
    private CheckPartRepayPredicate checkPartRepayPredicate;

    private Predicate<List<RepayOrderBo>> repayOrdersPredicates;

    @Override
    public void afterPropertiesSet() throws Exception {
        //还款提交需要校验的规则
        repayOrdersPredicates = Predicates.and(
                checkDownGradingPredicate,
                checkAvailableRepaymentPredicate,
                checkStagePlanNoPredicate,
                checkSameFundPartyPredicate,
                checkCanPackRepayPredicate,
                assembleByFundConfigsPredicate,
                checkStageOrderIncomePredicate,
                checkPartRepayPredicate
        );
    }

    public void validate(List<RepayOrderBo> repayOrderBos) {
        repayOrdersPredicates.apply(repayOrderBos);
    }
}
