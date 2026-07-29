package cn.caijiajia.feecalculator.common.constant;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

import static cn.caijiajia.feecalculator.common.constant.RepayTxnModel.RepayCount.*;
import static cn.caijiajia.feecalculator.common.constant.RepayTxnModel.RepayPeriod.*;
import static cn.caijiajia.feecalculator.common.constant.RepayTxnModel.RepayResult.FULL;
import static cn.caijiajia.feecalculator.common.constant.RepayTxnModel.RepayResult.PART;


/**
 * @author 1+7
 * @date 2024/1/2 下午2:25
 */
@AllArgsConstructor
@Getter
public enum RepayTxnModel {
    EARLY_SINGLE_FULL(EARLY, SINGLE, FULL, "提前还当期-全部成功"),
    EARLY_SINGLE_PART(EARLY, SINGLE, PART, "提前还当期-部分成功"),
    EARLY_MULTI_FULL(EARLY, MULTI, FULL, "提前还多期-全部成功"),
    EARLY_MULTI_PART(EARLY, MULTI, PART, "提前还多期-部分成功"),
    EARLY_SETTLE_FULL(EARLY, SETTLE, FULL, "提前结清-全部成功"),
    EARLY_SETTLE_PART(EARLY, SETTLE, PART, "提前结清-部分成功"),

    AFTER_EARLY_SINGLE_FULL(AFTER_EARLY, SINGLE, FULL, "提前还未来单期-全部成功"),
    AFTER_EARLY_SINGLE_PART(AFTER_EARLY, SINGLE, PART, "提前还未来单期-部分成功"),
    AFTER_EARLY_MULTI_FULL(AFTER_EARLY, MULTI, FULL, "提前还未来多期-全部成功"),
    AFTER_EARLY_MULTI_PART(AFTER_EARLY, MULTI, PART, "提前还未来多期-部分成功"),
    AFTER_EARLY_SETTLE_FULL(AFTER_EARLY, SETTLE, FULL, "提前还未来结清-全部成功"),
    AFTER_EARLY_SETTLE_PART(AFTER_EARLY, SETTLE, PART, "提前还未来结清-部分成功"),

    REPAY_DAY_SINGLE_FULL(REPAY_DAY, SINGLE, FULL, "当期还单期-全部成功"),
    REPAY_DAY_SINGLE_PART(REPAY_DAY, SINGLE, PART, "当期还单期-部分成功"),
    REPAY_DAY_MULTI_FULL(REPAY_DAY, MULTI, FULL, "当期还多期-全部成功"),
    REPAY_DAY_MULTI_PART(REPAY_DAY, MULTI, PART, "当期还多期-部分成功"),
    REPAY_DAY_SETTLE_FULL(REPAY_DAY, SETTLE, FULL, "当期结清-全部成功"),
    REPAY_DAY_SETTLE_PART(REPAY_DAY, SETTLE, PART, "当期结清-部分成功"),

    OVERDUE_SINGLE_FULL(OVERDUE, SINGLE, FULL, "逾期还单期-全部成功"),
    OVERDUE_SINGLE_PART(OVERDUE, SINGLE, PART, "逾期还单期-部分成功"),
    OVERDUE_MULTI_FULL(OVERDUE, MULTI, FULL, "逾期还多期-全部成功"),
    OVERDUE_MULTI_PART(OVERDUE, MULTI, PART, "逾期还多期-部分成功"),
    OVERDUE_SETTLE_FULL(OVERDUE, SETTLE, FULL, "逾期结清-全部成功"),
    OVERDUE_SETTLE_PART(OVERDUE, SETTLE, PART, "逾期结清-部分成功"),

    OVERDUE_EARLY_SINGLE_FULL(OVERDUE_EARLY, SINGLE, FULL, "逾期提前还单期-全部成功"),
    OVERDUE_EARLY_SINGLE_PART(OVERDUE_EARLY, SINGLE, PART, "逾期提前还单期-部分成功"),
    OVERDUE_EARLY_MULTI_FULL(OVERDUE_EARLY, MULTI, FULL, "逾期提前还多期-全部成功"),
    OVERDUE_EARLY_MULTI_PART(OVERDUE_EARLY, MULTI, PART, "逾期提前还多期-部分成功"),
    OVERDUE_EARLY_SETTLE_FULL(OVERDUE_EARLY, SETTLE, FULL, "逾期提前还清-全部成功"),
    OVERDUE_EARLY_SETTLE_PART(OVERDUE_EARLY, SETTLE, PART, "逾期提前还清-部分成功"),
    ;

    private final RepayPeriod repayPeriod;
    private final RepayCount repayCount;
    private final RepayResult repayResult;
    private final String desc;

    public static RepayTxnModel transferTxnModel(RepayPeriod repayPeriod, RepayCount repayCount, RepayResult repayResult) {
        for (RepayTxnModel repayTxnModel : RepayTxnModel.values()) {
            if (repayTxnModel.getRepayPeriod() == repayPeriod && repayTxnModel.getRepayCount() == repayCount && repayTxnModel.getRepayResult() == repayResult) {
                return repayTxnModel;
            }
        }
        return null;
    }

    /**
     * 逾期类repayPeriod
     */
    public static final List<RepayPeriod> OVERDUE_PERIODS = Lists.newArrayList(OVERDUE, OVERDUE_EARLY);

    @AllArgsConstructor
    public enum RepayPeriod {
        EARLY("提前还"),
        AFTER_EARLY("提前还未来"),
        REPAY_DAY("还款日当天"),
        OVERDUE("逾期"),
        OVERDUE_EARLY("逾期提前还"),
        ;
        private final String desc;
    }

    @AllArgsConstructor
    public enum RepayCount{
        SINGLE("单期"),
        MULTI("多期"),
        SETTLE("整笔订单"),
        ;
        private final String desc;
    }

    /**
     * 全部还款：本次还款提交分期全部结清(灵活还款以整笔订单判断)
     */
    @AllArgsConstructor
    public enum RepayResult{
        FULL("全部还款"),
        PART("部分还款"),
        ;
        private final String desc;
    }
}
