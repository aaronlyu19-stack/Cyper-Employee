package cn.caijiajia.loancore.function.enums.processor;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 根据tc冲销业务流
 * @description: ReverseLoanCodeProcessType
 * @author: zfl
 * @create: 2025-10-22 18:04
 **/
@AllArgsConstructor
@Getter
public enum ReverseLoanCodeProcessType implements Processor {

    /**
     * 还款入账基础数据加载及校验
     */
    REVERSE_LOAD_AND_CHECK(10),
    /**
     * 反向账务码生成
     */
    REVERSE_LOAN_CODE_GENERATE(20),
    /**
     * 入账处理
     */
    REVERSE_INCOME(30),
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
        return Arrays.stream(ReverseLoanCodeProcessType.values())
                .sorted(Comparator.comparing(ReverseLoanCodeProcessType::getSeq))
                .map(ReverseLoanCodeProcessType::name)
                .collect(Collectors.toList());
    }

}
