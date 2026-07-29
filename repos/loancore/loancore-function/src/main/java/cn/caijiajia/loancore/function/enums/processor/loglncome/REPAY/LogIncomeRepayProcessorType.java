package cn.caijiajia.loancore.function.enums.processor.loglncome.REPAY;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum LogIncomeRepayProcessorType implements Processor {
    /**
     * 账务数据加载处理器
     */
    LOAD_LOAN_INFO(10),
    /**
     * 还款额外数据加载
     */
    LOG_REPAY_DATA_LOAD(20),
    /**
     * 扣款事件完成校验 & extraInfo读取
     */
    LOG_REPAY_DEDUCT_CHECK(25),
    /**
     * 调账计算
     */
    LOG_REPAY_ADJUST_CALCULATOR(30),
    /**
     * 调账tc码生成
     */
    LOG_REPAY_ADJUST_LOAN_CODE_GENERATE(40),

    /**
     * 还款调账 入账
     */
    LOG_REPAY_ADJUST_INCOME(50),
    /**
     * 还款补计提
     */
    LOG_REPAY_ACCTING_CALCULATOR(60),
    /**
     * 还款计提账务码生成
     */
    LOG_REPAY_ACCTING_LOAN_CODE_GENERATE(70),

    /**
     * 还款计算
     */
    LOG_REPAY_CALCULATOR(80),
    /**
     * 还款tc码生成
     */
    LOG_REPAY_LOAN_CODE_GENERATE(90),

    /**+
     * 还款入账
     */
    LOAN_LOG_INCOME(100),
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
        return Arrays.stream(LogIncomeRepayProcessorType.values())
                .sorted(Comparator.comparing(LogIncomeRepayProcessorType::getSeq))
                .map(LogIncomeRepayProcessorType::name)
                .collect(Collectors.toList());
    }
}
