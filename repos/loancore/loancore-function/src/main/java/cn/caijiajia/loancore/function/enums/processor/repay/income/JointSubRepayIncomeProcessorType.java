package cn.caijiajia.loancore.function.enums.processor.repay.income;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 联合贷子借据还款入账流程
 *
 * @author yinjiaqi
 */
@AllArgsConstructor
@Getter
public enum JointSubRepayIncomeProcessorType implements Processor {
    /**
     * 还款校验
     */
    REPAY_PRE_HANDLE(10),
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
    SUB_REPAY_INCOME(70),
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
        return Arrays.stream(JointSubRepayIncomeProcessorType.values())
                .sorted(Comparator.comparing(JointSubRepayIncomeProcessorType::getSeq))
                .map(JointSubRepayIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
