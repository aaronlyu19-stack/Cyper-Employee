package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.datacheck;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.datacheck.base.BfLendApplyDataCheckCommonModule;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendCommitPredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;

import java.util.List;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DATA_CHECK_ECOM_PAY)
public class BfLendApplyDataCheckEcomPayModule extends BfLendApplyDataCheckCommonModule implements InitializingBean {

    private List<ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput>> predicateServiceList = Lists.newArrayList();

    @Override
    protected List<ILendCommitPredicate<LendApplyCommitContext, ? extends SimpleLendApplyPredicateInput, ? extends SimpleLendApplyPredicateOutput>> fetchPredicateServiceList() {
        return predicateServiceList;
    }

    @Override
    public void afterPropertiesSet() {
        predicateServiceList = Lists.newArrayList(
                bankCompleteByFundConfigDefender,
//                preCardIdDefender,
                lendAmountByProductDefender,
                couponDefender,
                userInfoDefender,
//                minLendAmountDefender,
                userAuditStatusDefender,
//                lendAmountLegalityDefender,
                lendAmountAvailableLimitDefender,
                userAccountDefender,
                blockedDefender,
//                cardDefender,
//                repayAnyDefender,
//                stageDefender
                limitAccountFrozenDefender,
                fundFeeLimitDefender,
                fundStageFeeRateDefender,
                dataNotNullDefender
        );
    }
}
