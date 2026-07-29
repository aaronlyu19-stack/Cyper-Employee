package cn.caijiajia.loancore.function.enums.processor.loglncome.REPAY_REVERSE;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款冲销处理器类型枚举
 *
 * 处理流程：
 * 1. 加载账务数据（复用LoanLoadProcessor）
 * 2. 还款冲销计算（更新LoanBo/TermBo，重算出账状态，计提逻辑，生成冲销LoanChangeBO）
 * 3. 还款冲销TC码生成（将原入账流水号inComeserial保存到loanCode.oriBizSerial）
 * 4. 调账计算（复用LogAdjustCalculatorProcessor）
 * 5. 调账TC码生成
 * 6. 调账入账
 * 7. 还款冲销入账
 *
 * @author zfl
 * @date 2026-02-08
 */
@AllArgsConstructor
@Getter
public enum LogIncomeRepayReverseProcessorType implements Processor {
    /**
     * 账务数据加载处理器（复用LoanLoadProcessor）
     */
    LOAD_LOAN_INFO(10),

    /**
     * 还款冲销计算（更新LoanBo/TermBo，重算出账状态，计提逻辑，生成冲销LoanChangeBO）
     */
    LOG_REPAY_REVERSE_CALCULATOR(20),

    /**
     * 还款冲销TC码生成（设置oriBizSerial=inComeserial）
     */
    LOG_REPAY_REVERSE_LOAN_CODE_GENERATE(30),

    /**
     * 调账计算（复用LogAdjustCalculatorProcessor）
     */
    LOG_REPAY_REVERSE_ADJUST_CALCULATOR(40),

    /**
     * 调账TC码生成
     */
    LOG_REPAY_REVERSE_ADJUST_LOAN_CODE_GENERATE(50),

    /**
     * 调账入账
     */
    LOG_REPAY_REVERSE_ADJUST_INCOME(60),

    /**
     * 还款冲销入账
     */
    LOG_REPAY_REVERSE_INCOME(70),
    ;

    /**
     * 执行顺序
     */
    private final Integer seq;

    /**
     * 获取执行器列表
     *
     * @return 执行器列表
     */
    public static List<String> getProcessorList() {
        return Arrays.stream(LogIncomeRepayReverseProcessorType.values())
                .sorted(Comparator.comparing(LogIncomeRepayReverseProcessorType::getSeq))
                .map(LogIncomeRepayReverseProcessorType::name)
                .collect(Collectors.toList());
    }
}
