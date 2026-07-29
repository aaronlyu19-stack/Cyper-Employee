package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.service.predicates.single.CheckSingleAfterEarlyRepayPredicate;
import cn.caijiajia.repayfront.service.predicates.single.SingleEarlyPredicate;
import cn.caijiajia.repayfront.service.predicates.single.SingleExceedPredicate;
import cn.caijiajia.repayfront.service.predicates.single.SingleExpirePredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/07/04.
 */
@Component
public class SingleRepayValidate implements InitializingBean {

    private Predicate<StagePlanBo> singleRepayPredicates;

    @Autowired
    private SingleEarlyPredicate singleEarlyPredicate;

    @Autowired
    private SingleExceedPredicate singleExceedPredicate;

    @Autowired
    private SingleExpirePredicate singleExpirePredicate;

    @Autowired
    private CheckSingleAfterEarlyRepayPredicate checkSingleAfterEarlyRepayPredicate;


    @Override
    public void afterPropertiesSet() throws Exception {
        singleRepayPredicates = Predicates.and(singleEarlyPredicate, singleExceedPredicate, singleExpirePredicate,checkSingleAfterEarlyRepayPredicate);
    }

    public void validate(StagePlanBo stagePlanBo) {
        singleRepayPredicates.apply(stagePlanBo);
    }

}
