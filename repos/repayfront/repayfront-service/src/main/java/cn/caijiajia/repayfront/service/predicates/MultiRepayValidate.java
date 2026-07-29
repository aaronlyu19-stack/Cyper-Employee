package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.service.predicates.multi.MultiAllExceedPredicate;
import cn.caijiajia.repayfront.service.predicates.multi.MultiIncludeExceedPredicate;
import cn.caijiajia.repayfront.service.predicates.multi.MultiNoExceedPredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/07/06.
 */
@Component
public class MultiRepayValidate implements InitializingBean {

    private Predicate<StagePlanBo> multiRepayPredicates;

    @Autowired
    private MultiAllExceedPredicate multiAllExceedPredicate;

    @Autowired
    private MultiIncludeExceedPredicate multiIncludeExceedPredicate;

    @Autowired
    private MultiNoExceedPredicate multiNoExceedPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        multiRepayPredicates = Predicates.and(multiAllExceedPredicate, multiIncludeExceedPredicate, multiNoExceedPredicate);
    }

    public void validate(StagePlanBo stagePlanBo) {
        multiRepayPredicates.apply(stagePlanBo);
    }
}
