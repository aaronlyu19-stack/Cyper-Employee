package cn.caijiajia.loancore.function.enums.processor.repay.income;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 联合贷借据还款流程
 *
 * @author yinjiaqi
 */
@AllArgsConstructor
@Getter
public enum JointRepayIncomeProcessorType implements Processor {

    /**
     * 联合贷子借据数据加载
     */
    JOINT_SUB_REPAY_LOAN_LOAD(10),
    /**
     * 子借据配置处理
     */
    JOINT_SUB_LOAN_CONFIG(20),
    /**
     * 子借据还款处理
     */
    JOINT_SUB_LOAN_REPAY(30),
    /**
     * 合并主借据入账数据
     */
    JOINT_MERGE_REPAY(40),
    /**
     * 联合贷订单账务码生成
     */
    JOINT_LOAN_REPAY_LOAN_CODE_GENERATE(50),
    /**
     * 入账结果处理
     */
    BUILT_REPAY_INCOME_RESULT(70),
    ;

    /**
     * 执行顺序
     */
    private final int seq;

    /**
     * 获取执行器列表
     *
     * @return
     */
    public static List<String> getProcessorList() {
        return Arrays.stream(JointRepayIncomeProcessorType.values())
                .sorted(Comparator.comparing(JointRepayIncomeProcessorType::getSeq))
                .map(JointRepayIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
