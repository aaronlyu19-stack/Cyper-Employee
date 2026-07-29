package cn.caijiajia.loancore.function.enums.processor.loglncome.ADJUST;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum LogIncomeAdjustProcessorType implements Processor {

    /**
     * 账务数据加载处理器
     */
    LOAD_LOAN_INFO(10),
    /**
     * 调账计算
     */
    LOG_ADJUST_CALCULATOR_PROCESSOR(20),
    /**
     * 调账code码生成
     */
    LOAN_LOG_GENERATE_LOAN_CODE(30),
    /**+
     * 日志变更入账
     */
    LOAN_LOG_INCOME(40),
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
        return Arrays.stream(LogIncomeAdjustProcessorType.values())
                .sorted(Comparator.comparing(LogIncomeAdjustProcessorType::getSeq))
                .map(LogIncomeAdjustProcessorType::name)
                .collect(Collectors.toList());
    }
}
