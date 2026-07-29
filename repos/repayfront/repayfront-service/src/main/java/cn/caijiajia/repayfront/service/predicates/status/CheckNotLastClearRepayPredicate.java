package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;


/**
 * 非最后一期的还款日结清校验
 *
 * @author baizhaojun
 * @since 2021/2/18
 */
@Slf4j
@Component
public class CheckNotLastClearRepayPredicate implements Predicate<RepayOrderBo> {

    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (repayRuleBo == null) {
            return true;
        }
        if (repayRuleBo.isNotLastRepaymentDateSettle() && repayOrderBo.isMultiRepay() && repayOrderBo.isClearRepay()) {
            List<StagePlanBo> repayPlanBoList = repayOrderBo.getRepayPlanBoList();
            List<StagePlanBo> notLastStageList = Lists.newArrayList(repayPlanBoList);
            notLastStageList.remove(repayPlanBoList.size() - 1);
            for (StagePlanBo stagePlanBo : notLastStageList) {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDateTime.ofInstant(stagePlanBo.getRepaymentDate().toInstant(), ZoneId.systemDefault()).toLocalDate());
                if (days == 0) {
                    throw new RepayFrontBizException(ErrorResponseConstants.NOT_LAST_REPAYMENT_DATE_SETTLE_NOT_SUPPORT);
                }
            }
        }
        return true;
    }
}
