package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 查询资方订单信息，组装分期订单的资方信息
 *
 * @author baizhaojun
 */
@Slf4j
@Component
public class AssembleByFundConfigPredicate implements Predicate<RepayOrderBo> {

    @Autowired
    private RepayCommonService repayCommonService;

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {
        if (repayCommonService.checkRepayRuleByFund(repayOrderBo)) {
            repayCommonService.refreshByFundStageOrder(repayOrderBo);
        }
        return true;
    }


}
