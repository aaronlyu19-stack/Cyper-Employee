package cn.caijiajia.loancore.function.enums;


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
public enum FundRepayIncomeProcessorType implements Processor {

    /**
     * 还款入账基础数据加载及校验
     */
    FUND_SETTLE_INCOME_DATA_LOAD_AND_CHECK(10),

    /**
     * 还款配置加载
     */
    FUND_SETTLE_CONFIG(20),
    /**
     * 还款试算(应还计划调整)
     */
    FUND_SETTLE_TRIAL_CALC(40),
    /**
     * 账务调整账务码生成
     */
    FUND_SETTLE_SCHD_LOAN_CODE_GENERATE(41),

    /**
     * 还款金额分配
     */
    FUND_SETTLE_AMOUNT_INCOME(50),
    /**
     * 还款入账账务码生成
     */
    FUND_SETTLE_LOAN_CODE_GENERATE(60),
    /**
     * 入账处理
     */
    FUND_SETTLE_INCOME(70),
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
        return Arrays.stream(FundRepayIncomeProcessorType.values())
                .sorted(Comparator.comparing(FundRepayIncomeProcessorType::getSeq))
                .map(FundRepayIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
