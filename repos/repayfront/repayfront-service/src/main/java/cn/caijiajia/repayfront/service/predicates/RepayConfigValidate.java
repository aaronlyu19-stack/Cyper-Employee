package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.predicates.status.ShowPartRepayTag4BillPredicate;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/21 11:00
 **/
@Slf4j
@Component
public class RepayConfigValidate implements InitializingBean {

    @Autowired
    private ShowPartRepayTag4BillPredicate showPartRepayTag4BillPredicate;

    private Predicate<List<RepayOrderBo>> repayOrdersPredicates;

    @Override
    public void afterPropertiesSet() throws Exception {
        repayOrdersPredicates = Predicates.and(showPartRepayTag4BillPredicate);
    }

    public void validate(List<RepayOrderBo> repayOrderBoList) {

        repayOrdersPredicates.apply(repayOrderBoList);
    }

}
