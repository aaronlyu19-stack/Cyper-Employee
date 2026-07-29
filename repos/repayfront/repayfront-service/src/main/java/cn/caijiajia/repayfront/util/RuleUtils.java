package cn.caijiajia.repayfront.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2020/4/20
 */
public class RuleUtils {

    private RuleUtils() {
    }

    /**
     * 根据应还日期进行判断，用户是否逾期
     *
     * @param repaymentDate 应还日期
     * @return 逾期
     */
    public static boolean dayExceed(Date repaymentDate) {
        if (repaymentDate == null) {
            return false;
        }
        Period period = Period.between(LocalDate.now(), LocalDateTime.ofInstant(repaymentDate.toInstant(), ZoneId.systemDefault()).toLocalDate());
        return period.isNegative();
    }
}
