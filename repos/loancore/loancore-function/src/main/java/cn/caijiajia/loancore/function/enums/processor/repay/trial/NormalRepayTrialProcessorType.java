package cn.caijiajia.loancore.function.enums.processor.repay.trial;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 常规订单还款试算流程处理器
 *
 * @author yinjiaqi
 */
@AllArgsConstructor
@Getter
public enum NormalRepayTrialProcessorType implements Processor {

    /**
     * 还款试算(应还计划调整)
     */
    REPAY_TRIAL_CALC(10),
    /**
     * 还款金额分配
     */
    REPAY_AMOUNT_INCOME(20),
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
        return Arrays.stream(NormalRepayTrialProcessorType.values())
                .sorted(Comparator.comparing(NormalRepayTrialProcessorType::getSeq))
                .map(NormalRepayTrialProcessorType::name)
                .collect(Collectors.toList());
    }
}
