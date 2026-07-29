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
 * 联合贷借款试算处理器类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/17
 */
@AllArgsConstructor
@Getter
public enum JointLendTrialProcessorType implements Processor {

    /**
     * 联合贷金金额拆分
     */
    JOINT_LOAN_SPLIT_AMT(10),
    /**
     * 联合贷子借据试算
     */
    JOINT_SUB_LEND_TRIAL(20),
    /**
     * 合并联合贷主订单
     */
    JOINT_MERGE_LEND_TRIAL(30),
    /**
     * 借款试算响应
     */
    JOINT_LEND_TRIAL_RESP(40),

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
        return Arrays.stream(JointLendTrialProcessorType.values())
                .sorted(Comparator.comparing(JointLendTrialProcessorType::getSeq))
                .map(JointLendTrialProcessorType::name)
                .collect(Collectors.toList());
    }

}
