package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.service.predicates.clear.MultiAllExceedClearPredicate;
import cn.caijiajia.repayfront.service.predicates.clear.MultiExceedBDTClearPredicate;
import cn.caijiajia.repayfront.service.predicates.clear.MultiIncludeExceedClearPredicate;
import cn.caijiajia.repayfront.service.predicates.clear.MultiNoExceedClearPredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/07/06.
 */
@Component
public class MultiClearRepayValidate implements InitializingBean {

    private Predicate<StagePlanBo> multiClearRepayPredicates;

    @Autowired
    private MultiAllExceedClearPredicate multiAllExceedClearPredicate;

    @Autowired
    private MultiIncludeExceedClearPredicate multiIncludeExceedClearPredicate;

    @Autowired
    private MultiNoExceedClearPredicate multiNoExceedClearPredicate;

    @Autowired
    private MultiExceedBDTClearPredicate multiExceedBDTClearPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        multiClearRepayPredicates = Predicates.and(multiAllExceedClearPredicate, multiIncludeExceedClearPredicate, multiNoExceedClearPredicate, multiExceedBDTClearPredicate);
    }

    public void validate(StagePlanBo stagePlanBo) {
        multiClearRepayPredicates.apply(stagePlanBo);
    }

}
