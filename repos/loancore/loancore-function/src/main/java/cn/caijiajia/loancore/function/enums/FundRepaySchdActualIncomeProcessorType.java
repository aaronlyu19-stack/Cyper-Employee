package cn.caijiajia.loancore.function.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资金还款应结入账流程处理器流程
 *
 * @author wangtaotao
 */
@AllArgsConstructor
@Getter
public enum FundRepaySchdActualIncomeProcessorType implements Processor {

    /**
     * 还款入账基础数据加载及校验
     */
    FUND_REPAY_INCOME_DATA_LOAD_AND_CHECK(10),
    /**
     * 还款配置加载
     */
    FUND_REPAY_CONFIG(20),
    /**
     * 还款应结金额入账
     */
    FUND_REPAY_SCHD_ACTUAL_AMOUNT_INCOME(40),
    /**
     * 还款账务应结账务码生成
     */
    FUND_REPAY_LOAN_CODE_GENERATE(41),
    /**
     * 还款应结入账处理
     */
    FUND_REPAY_INCOME(70),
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
        return Arrays.stream(FundRepaySchdActualIncomeProcessorType.values())
                .sorted(Comparator.comparing(FundRepaySchdActualIncomeProcessorType::getSeq))
                .map(FundRepaySchdActualIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
