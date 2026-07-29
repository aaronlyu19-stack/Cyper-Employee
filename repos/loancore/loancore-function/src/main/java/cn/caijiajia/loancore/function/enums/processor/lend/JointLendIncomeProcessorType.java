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
 * 借款试算处理器类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/17
 */
@AllArgsConstructor
@Getter
public enum JointLendIncomeProcessorType implements Processor {

    /**
     * 借款入账幂等
     */
    LEND_INCOME_IDEMPOTENT(10),
    /**
     * 利率计算
     */
    LOAN_RATE_CALCULATE(20),
    /**
     * 加载借款配置
     */
    LEND_CONFIG(30),
    /**
     * 借款校验
     */
    JOINT_LOAN_CHECK(40),
    /**
     * 联合贷子借据放款入账
     */
    JOINT_SUB_LEND_INCOME(50),
    /**
     * 合并联合贷主订单
     */
    JOINT_LEND_INCOME(60),
    /**
     * 借款试算响应
     */
    JOINT_LEND_INCOME_RESP(70),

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
        return Arrays.stream(JointLendIncomeProcessorType.values())
                .sorted(Comparator.comparing(JointLendIncomeProcessorType::getSeq))
                .map(JointLendIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
