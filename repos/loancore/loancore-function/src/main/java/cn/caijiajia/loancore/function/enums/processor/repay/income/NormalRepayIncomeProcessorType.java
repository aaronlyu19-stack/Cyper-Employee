package cn.caijiajia.loancore.function.enums.processor.repay.income;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 常规订单还款试算流程处理器流程
 *
 * @author yinjiaqi
 */
@AllArgsConstructor
@Getter
public enum NormalRepayIncomeProcessorType implements Processor {
    /**
     * 还款试算(应还计划调整)
     */
    REPAY_TRIAL_CALC(40),
    /**
     * 账务调整账务码生成
     */
    REPAY_SCHD_LOAN_CODE_GENERATE(41),
    /**
     * 还款金额分配
     */
    REPAY_AMOUNT_INCOME(50),
    /**
     * 还款入账账务码生成
     */
    REPAY_LOAN_CODE_GENERATE(60),
    /**
     * 入账处理
     */
    BUILT_REPAY_INCOME_RESULT(70),
    ;

    /**
     * 执行顺序
     */
    private final Integer seq;

    /**
     * 获取执行器列表
     *
     * @return
     */
    public static List<String> getProcessorList() {
        return Arrays.stream(NormalRepayIncomeProcessorType.values())
                .sorted(Comparator.comparing(NormalRepayIncomeProcessorType::getSeq))
                .map(NormalRepayIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
