package cn.caijiajia.repayfront.service.predicates;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.service.predicates.status.*;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/1/26
 */
@Component
public class OrderStatusOfflineValidate implements InitializingBean {

    private Predicate<RepayOrderBo> orderStatusPredicates;

    /**
     * 传入分期的首期还款日限制检查
     */
    @Autowired
    private FirstRepayLimitOfflinePredicate firstRepayLimitPredicate;

    /**
     * 非最后一期的还款日结清
     */
    @Autowired
    private CheckNotLastClearRepayPredicate checkNotLastClearRepayPredicate;

    /**
     * 查询资方订单信息，组装分期订单的资方信息
     */
    @Autowired
    private AssembleByFundConfigPredicate assembleFromBgStageOrderPredicate;

    /**
     * 当前借款订单有分期仍在还款中，资方未入账成功，再次提交还款
     */
    @Autowired
    private CheckFundIncomeStatusPredicate checkFundIncomeStatusPredicate;

    /**
     * 分期维度的部分还款规则
     */
    @Autowired
    private CheckOfflinePartRepayPredicate checkOfflinePartRepayPredicate;

    /**
     * 分期维度的全额还款规则
     */
    @Autowired
    private CheckOfflineFullRepayPredicate checkOfflineFullRepayPredicate;

    /**
     * 分期维度的对资结清前还款校验
     */
    @Autowired
    private CheckOfflineBeforeFundPayOffPredicate checkOfflineBeforeFundPayOffPredicate;

    /**
     * 分期维度的对资结清后还款校验
     */
    @Autowired
    private CheckOfflineAfterFundPayOffPredicate checkOfflineAfterFundPayOffPredicate;

    /**
     * 订单提前还款后订单结清
     */
    @Autowired
    private CheckOfflineEarlySettleAfterEarlyRepayPredicate checkOfflineEarlySettleAfterEarlyRepayPredicate;

    /**
     * 灵活还款业务相关校验规则
     */
    @Autowired
    private CheckFreeRepayConfigPredicate checkFreeRepayConfigPredicate;

    @Override
    public void afterPropertiesSet() throws Exception {
        orderStatusPredicates = Predicates.and(
                firstRepayLimitPredicate,
                checkNotLastClearRepayPredicate,
                assembleFromBgStageOrderPredicate,
                checkFundIncomeStatusPredicate,
                checkOfflinePartRepayPredicate,
                checkOfflineFullRepayPredicate,
                checkOfflineBeforeFundPayOffPredicate,
                checkFreeRepayConfigPredicate,
                checkOfflineAfterFundPayOffPredicate,
                checkOfflineEarlySettleAfterEarlyRepayPredicate
        );
    }

    public void validate(RepayOrderBo repayOrderBo) {
        orderStatusPredicates.test(repayOrderBo);
    }
}
