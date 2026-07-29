package cn.caijiajia.loancore.function.enums.processor.refund;

import cn.caijiajia.loancore.function.enums.Processor;
import cn.caijiajia.loancore.function.enums.processor.lend.LendLogIncomeProcessorType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数禾应退log入账处理器类型
 *
 * @author wangzhicheng
 **/
@AllArgsConstructor
@Getter
public enum RefundLogIncomeProcessorType implements Processor {
    /**
     * 加载借据对象
     */
    LOAD_LOAN_INFO(1),
    /**
     * 应退事件构建LoanChangeBO
     */
    REFUND_BUILD_LOAN_CHANGE(2),
    /**
     * 账务码生成
     */
    LOAN_LOG_GENERATE_LOAN_CODE(3),
    /**
     * 应退入账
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
        return Arrays.stream(RefundLogIncomeProcessorType.values())
                .sorted(Comparator.comparing(RefundLogIncomeProcessorType::getSeq))
                .map(RefundLogIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
