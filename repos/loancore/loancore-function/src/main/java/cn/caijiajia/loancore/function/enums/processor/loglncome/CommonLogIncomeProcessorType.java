package cn.caijiajia.loancore.function.enums.processor.loglncome;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通用入账处理器
 *
 * @author wangzhicheng
 **/
@Getter
@AllArgsConstructor
public enum CommonLogIncomeProcessorType implements Processor {
    /**
     * 账务数据加载处理器
     */
    LOAD_LOAN_INFO(1),

    /**
     * 事件处理（构建LoanChangeBO）
     */
    LOG_BUILD_LOAN_CHANGE(2),

    /**
     * 账务码生成
     */
    LOAN_LOG_GENERATE_LOAN_CODE(3),

    /**
     * 入账
     */
    LOAN_LOG_INCOME(4),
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
        return Arrays.stream(CommonLogIncomeProcessorType.values())
                .sorted(Comparator.comparing(CommonLogIncomeProcessorType::getSeq))
                .map(CommonLogIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
