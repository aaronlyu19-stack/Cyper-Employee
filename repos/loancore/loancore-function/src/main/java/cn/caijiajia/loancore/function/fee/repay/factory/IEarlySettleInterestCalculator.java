package cn.caijiajia.loancore.function.fee.repay.factory;

import cn.caijiajia.loancore.function.bo.RepayInterest;
import cn.caijiajia.loancore.function.bo.input.EarlySettleCalcInterest;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * desc: 利息计算类
 *
 * @author 1+7
 * @date 2024/8/7 9:37 AM
 */
public interface IEarlySettleInterestCalculator {

    List<RepayInterest> calculate(EarlySettleCalcInterest interest);

    /**
     *
     * @param repayInterests
     * @param currentTerm
     * @param interestByDays
     * @return
     */
    default List<RepayInterest> buildRepayInterests(List<RepayInterest> repayInterests,
                                                   RepayInterest currentTerm,
                                                   BigDecimal interestByDays) {
        return repayInterests.stream().filter(it -> it.getTermNo().compareTo(currentTerm.getTermNo()) >= 0).map(repayInterest -> {
            RepayInterest target = new RepayInterest();
            BeanUtils.copyProperties(repayInterest, target);
            BigDecimal newInterest = currentTerm.getTermNo().equals(repayInterest.getTermNo()) ? interestByDays : BigDecimal.ZERO;
            BigDecimal changeVal = newInterest.subtract(repayInterest.getInterest());
            // 调减记为正值，这里changeVal取负
            target.setAdjustInterest(BigDecimalUtil.add(repayInterest.getAdjustInterest(), changeVal.negate()));
            target.setInterest(newInterest);
            target.setUnpaidInterest(BigDecimalUtil.add(repayInterest.getUnpaidInterest(), changeVal));
            return target;
        }).collect(Collectors.toList());
    }

    /**
     * 过滤本次实际还款分期
     * @param interest
     * @return
     */
    default List<RepayInterest> filterRepayTerms(EarlySettleCalcInterest interest) {
        return interest.getRepayInterests().stream().filter(e->
                interest.getRepayTermNos().contains(e.getTermNo())).collect(Collectors.toList());
    }

    /**
     * 获取还款首期
     * @param interest
     * @param repayInterests
     * @return
     */
    default RepayInterest getFirstRepayInterest(LocalDate repayDay, List<RepayInterest> repayInterests) {
        return repayInterests.stream()
                .sorted(Comparator.comparing(RepayInterest::getTermNo))
                .filter(it -> !repayDay.isAfter(it.getPmtDueDate())).findFirst().orElseThrow(RuntimeException::new);
    }
}
