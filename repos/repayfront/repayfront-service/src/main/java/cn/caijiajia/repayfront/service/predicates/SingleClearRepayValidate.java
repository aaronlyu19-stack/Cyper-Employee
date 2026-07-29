package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.service.predicates.clear.SingleEarlyClearPredicate;
import cn.caijiajia.repayfront.service.predicates.clear.SingleExceedBDTClearPredicate;
import cn.caijiajia.repayfront.service.predicates.clear.SingleExceedClearPredicate;
import cn.caijiajia.repayfront.service.predicates.clear.SingleExpireClearPredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/07/06.
 */
@Component
public class SingleClearRepayValidate implements InitializingBean {

    private Predicate<StagePlanBo> singleClearRepayPredicates;

    @Autowired
    private SingleEarlyClearPredicate singleEarlyClearPredicate;

    @Autowired
    private SingleExceedClearPredicate singleExceedClearPredicate;

    @Autowired
    private SingleExceedBDTClearPredicate singleExceedBDTClearPredicate;

    @Autowired
    private SingleExpireClearPredicate singleExpireClearPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        singleClearRepayPredicates = Predicates.and(singleEarlyClearPredicate, singleExceedClearPredicate, singleExpireClearPredicate, singleExceedBDTClearPredicate);
    }

    public void validate(StagePlanBo stagePlanBo) {
        singleClearRepayPredicates.apply(stagePlanBo);
    }

}
