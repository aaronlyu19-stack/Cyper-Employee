package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.predicates.check.AssembleByFundConfigsPredicate;
import cn.caijiajia.repayfront.service.predicates.check.CheckStageOrderIncomePredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款置灰的订单维度的检查
 */
@Component
public class RepayGrayValidate implements InitializingBean {

    @Autowired
    private AssembleByFundConfigsPredicate assembleByFundConfigsPredicate;
    @Autowired
    private CheckStageOrderIncomePredicate checkStageOrderIncomePredicate;

    private Predicate<List<RepayOrderBo>> repayOrdersPredicates;

    @Override
    public void afterPropertiesSet() throws Exception {
        repayOrdersPredicates = Predicates.and(assembleByFundConfigsPredicate, checkStageOrderIncomePredicate);
    }

    public void validate(List<RepayOrderBo> repayOrderBos) {
        repayOrdersPredicates.apply(repayOrderBos);
    }
}
