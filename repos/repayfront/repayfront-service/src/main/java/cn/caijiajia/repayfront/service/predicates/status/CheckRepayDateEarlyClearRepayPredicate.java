package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 还款日提交结清校验
 * @description: 还款日提交结清校验
 * @author: wuqingwu
 * @create: 2024/07/12 11:10
 */
@Slf4j
@Component
public class CheckRepayDateEarlyClearRepayPredicate implements Predicate<RepayOrderBo> {

    @Autowired
    private Configs configs;


    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (repayRuleBo == null) {
            return true;
        }
        //开关未打开。不进行校验
        if(!Constants.OPEN.equals(configs.getNewCheckAccountConf())){
            return true;
        }

        if (repayRuleBo.isNotLastRepaymentDateSettle() && repayOrderBo.isEarlyClearRepay()) {
            List<StagePlanBo> allPlanBoList = repayOrderBo.getAllPlanBoList();
            List<StagePlanBo> notLastStageList = Lists.newArrayList(allPlanBoList);
            notLastStageList.remove(notLastStageList.size() - 1);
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
