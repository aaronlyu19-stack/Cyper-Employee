package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.service.impl.RepayCommonService;
import cn.caijiajia.repayfront.util.DateUtil;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 查询资方订单信息，组装分期订单的资方信息（线上、批扣）
 */
@Slf4j
@Component
public class AssembleByFundConfigsPredicate implements Predicate<List<RepayOrderBo>> {

    @Autowired
    private RepayCommonService repayCommonService;

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderList) {
        for (RepayOrderBo repayOrderBo : repayOrderList) {
            //如果资金配置中心有某一项配置的是"不支持"（if 条件为 true），则需要校验相关还款信息，否则默认支持（即无需校验）
            if (repayCommonService.checkRepayRuleByFund(repayOrderBo)) {
                repayCommonService.refreshByFundStageOrder(repayOrderBo);
            }

            //根据资金配置中心设置APP"部分还款"入口规则
            RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
            if (repayRuleBo == null) {
                continue;
            }
            //默认当前还款是"部分还款"，任意一个配置为"支持"时就需要做"部分还款入口展示"相关校验规则
            if (BooleanUtils.isFalse(repayRuleBo.getAppBeforePartRepayExceed()) ||
                    BooleanUtils.isFalse(repayRuleBo.getAppAfterPartRepayExceedBeforeDebtTransfer()) ||
                    BooleanUtils.isFalse(repayRuleBo.getAppAfterDebtTransferPartRepay())) {
                for (StagePlanBo stagePlanBo : repayOrderBo.getRepayPlanBoList()) {
                    stagePlanBo.setDays(stagePlanBo.getRepaymentDate() != null ? DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), stagePlanBo.getRepaymentDate()) : null);
                    // 设置当前分期的对资结清状态
                    stagePlanBo.setFundPayOff(BooleanUtils.isTrue(repayOrderBo.getExistFundPayOffStagePlan()));
                    stagePlanBo.setShowAppPartRepayTag(repayCommonService.isAppShowPartRepayTag(repayRuleBo, stagePlanBo));
                }
                //所有分期都支持展示，订单才可以支持展示
                repayOrderBo.setShowAppPartRepayTag(repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::isShowAppPartRepayTag).allMatch(BooleanUtils::isTrue));
            }
        }

        return true;
    }


}
