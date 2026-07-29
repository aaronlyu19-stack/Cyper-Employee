package cn.caijiajia.loancore.function.enums.processor.lend;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 数禾账务回灌 放款log入账处理器类型
 * </pre>
 *
 * @author wangzhicheng
 **/
@Getter
@AllArgsConstructor
public enum LendLogIncomeProcessorType implements Processor {

    /**
     * 构建放款loanChangeBO
     */
    LEND_BUILD_LOAN_CHANGE(1),
    /**
     * 加载放款配置
     */
    LOAN_LOG_LEND_CONFIG(2),
    /**
     * 放款入账生成账务码
     */
    LOAN_LOG_GENERATE_LOAN_CODE(3),
    /**
     * 放款入账
     */
    LOAN_LOG_LEND_INCOME(4),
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
        return Arrays.stream(LendLogIncomeProcessorType.values())
                .sorted(Comparator.comparing(LendLogIncomeProcessorType::getSeq))
                .map(LendLogIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
