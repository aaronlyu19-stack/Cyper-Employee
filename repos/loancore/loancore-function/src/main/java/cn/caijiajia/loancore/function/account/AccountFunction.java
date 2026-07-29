package cn.caijiajia.loancore.function.account;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.StmtRepayDayType;
import cn.caijiajia.loancore.function.bo.StmtRepayDay;
import cn.caijiajia.loancore.function.bo.input.CalcStmtDate;
import cn.caijiajia.loancore.function.bo.rule.StmtAccountDayRule;
import cn.caijiajia.loancore.function.bo.rule.StmtMappingRepayDayRule;
import cn.caijiajia.loancore.function.bo.rule.StmtRepayDayRule;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections.CollectionUtils;

import java.time.LocalDate;

/**
 * desc: 用户账务相关计算函数
 *
 * @author 1+7
 * @date 2024/9/4 10:47 AM
 */
public class AccountFunction {

    /**
     * 账期制出账日还款日计算
     * @param calcStmtDate 账单日还款日计算规则
     * @return  账户对应账单日、还款日
     */
    public static StmtRepayDay calcStmtDate(CalcStmtDate calcStmtDate){
        Integer repayDay = calcRepayDay(calcStmtDate.getOpenAccountDate(), calcStmtDate.getStmtRepayDayRule());
        Integer accountDay = calcAccountDay(calcStmtDate.getOpenAccountDate(),repayDay, calcStmtDate.getStmtAccountDayRule());
        return StmtRepayDay.builder()
                .pmtDay(repayDay)
                .stmtDay(accountDay)
                .build();
    }

    private static Integer calcAccountDay(LocalDate openAccountDate, Integer repayDay, StmtAccountDayRule stmtAccountDayRule) {
        if (StmtRepayDayType.MINUS_DAY == stmtAccountDayRule.getStmtRepayDayType()) {
            LocalDate t1 = openAccountDate.withDayOfMonth(repayDay);
            LocalDate t2 = t1.minusDays(stmtAccountDayRule.getMinusDays());
            return t2.getDayOfMonth();
        }
        ExceptionUtils.failWithExtraMsg(ErrorResponseEnum.ACCOUNT_STMT_DAY_CONFIG_ERROR, stmtAccountDayRule.getStmtRepayDayType().name());
        return null;
    }

    private static Integer calcRepayDay(LocalDate openAccountDate, StmtRepayDayRule stmtRepayDayRule) {
        int openAccountDay = openAccountDate.getDayOfMonth();
        if (stmtRepayDayRule == null || CollectionUtils.isEmpty(stmtRepayDayRule.getStmtMappingRepayDays())) {
            return openAccountDay;
        }
        for (StmtMappingRepayDayRule rule : stmtRepayDayRule.getStmtMappingRepayDays()) {
            if (rule.getRepayDays().contains(openAccountDay)){
                return rule.getAdjustRepayDay();
            }
        }
        return openAccountDay;
    }

}
