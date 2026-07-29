package cn.caijiajia.loancore.function.enums.processor.repay.trial;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 联合贷借据还款试算流程处理器流程
 *
 * @author yinjiaqi
 */
@AllArgsConstructor
@Getter
public enum JointRepayTrialProcessorType implements Processor {

    /**
     * 联合贷子借据数据加载
     */
    JOINT_SUB_REPAY_LOAN_LOAD(10),
    /**
     * 子借据配置处理
     */
    JOINT_SUB_LOAN_CONFIG(20),
    /**
     * 子借据试算
     */
    JOINT_SUB_LOAN_TRIAL(30),
    /**
     * 合并主借据
     */
    JOINT_MERGE_REPAY(40),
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
        return Arrays.stream(JointRepayTrialProcessorType.values())
                .sorted(Comparator.comparing(JointRepayTrialProcessorType::getSeq))
                .map(JointRepayTrialProcessorType::name)
                .collect(Collectors.toList());
    }
}
