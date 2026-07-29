package cn.caijiajia.loancore.function.enums.processor.repay.trial;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 联合贷子借据还款试算流程
 *
 * @author yinjiaqi
 */
@AllArgsConstructor
@Getter
public enum JointSubRepayTrialProcessorType implements Processor {

    /**
     * 还款校验
     */
    REPAY_PRE_HANDLE(10),
    /**
     * 还款试算(应还计划调整)
     */
    REPAY_TRIAL_CALC(40),
    /**
     * 还款金额分配
     */
    REPAY_AMOUNT_INCOME(50),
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
        return Arrays.stream(JointSubRepayTrialProcessorType.values())
                .sorted(Comparator.comparing(JointSubRepayTrialProcessorType::getSeq))
                .map(JointSubRepayTrialProcessorType::name)
                .collect(Collectors.toList());
    }
}
