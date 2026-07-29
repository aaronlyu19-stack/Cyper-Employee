package cn.caijiajia.loancore.function.enums.processor.accting;

import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 计提处理器
 * @description: AcctingWithoutGuaranteeProcessorType
 * @author: zfl
 * @create: 2026-01-06 18:03
 **/

@AllArgsConstructor
@Getter
public enum AcctingWithoutGuaranteeProcessorType implements Processor {

    /**
     * 计提校验
     */
    ACCTING_INCOME_CHECK_PROCESSOR(10),
    /**
     * 计提计算
     */
    ACCTING_CALCULATOR_PROCESSOR(20),
    /**+
     * 计提tc生成
     */
    ACCTING_LOAN_CODE_GENERATE_PROCESS(30),

    /**
     * 计提调整计算
     */
    ACCTING_ADJUST_CALCULATOR_PROCESSOR(40),

    /**
     * 计提调整生成tc
     */
    ACCTING_ADJUST_LOAN_CODE_GENERATE_PROCESS(50),
    /**
     * 还款日计算
     */
    ACCTING_INCOME_PROCESS(60);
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
        return Arrays.stream(AcctingWithoutGuaranteeProcessorType.values())
                .sorted(Comparator.comparing(AcctingWithoutGuaranteeProcessorType::getSeq))
                .map(AcctingWithoutGuaranteeProcessorType::name)
                .collect(Collectors.toList());
    }
}
