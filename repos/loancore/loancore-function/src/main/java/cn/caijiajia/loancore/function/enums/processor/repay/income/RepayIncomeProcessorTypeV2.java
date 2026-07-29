package cn.caijiajia.loancore.function.enums.processor.repay.income;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款试算流程处理器流程
 *
 * @author wangtaotao
 */
@AllArgsConstructor
@Getter
public enum RepayIncomeProcessorTypeV2 implements Processor {

    /**
     * 还款入账基础数据加载及校验
     */
    REPAY_INCOME_DATA_LOAD_AND_CHECK(10),
    /**
     * 还款配置加载
     */
    REPAY_CONFIG(20),
    /**
     * 订单分组
     */
    REPAY_GROUP_BY_BILL(40),
    /**
     * 联合贷订单还款入账
     */
    JOINT_LOAN_REPAY_INCOME(50),
    /**
     * 常规订单还款入账
     */
    NORMAL_LOAN_REPAY_INCOME(60),
    /**
     * 还款入账
     */
    REPAY_INCOME_V2(100),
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
        return Arrays.stream(RepayIncomeProcessorTypeV2.values())
                .sorted(Comparator.comparing(RepayIncomeProcessorTypeV2::getSeq))
                .map(RepayIncomeProcessorTypeV2::name)
                .collect(Collectors.toList());
    }
}
