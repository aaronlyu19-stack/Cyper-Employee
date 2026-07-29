package cn.caijiajia.loancore.function.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 资金借款入账处理器类型
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/17
 */
@AllArgsConstructor
@Getter
public enum FundLendIncomeProcessorType implements Processor {

    /**
     * 借款入账幂等
     */
    FUND_LEND_INCOME_IDEMPOTENT(1),
    /**
     * 利率计算
     */
    FUND_LOAN_RATE_CALCULATE(2),
    /**
     * 借款校验
     */
    FUND_LOAN_CHECK(3),
    /**
     * 加载借款配置
     */
    FUND_LEND_CONFIG(4),
    /**
     * 还款日计算
     */
    FUND_REPAY_DATE_CALCULATE(5),
    /**
     * 本息计算
     */
    FUND_PRINCIPAL_INTEREST_CALCULATE(6),
    /**
     * 担保费计算
     */
    FUND_GUARANTEE_CALCULATE(7),
    /**
     * 产品优惠计算
     */
    FUND_PRODUCT_COUPON_CALCULATE(8),
    /**
     * 优惠券计算
     */
    FUND_COUPON_CALCULATE(9),
    /**
     * 借款入账生成账务码
     */
    FUND_LEND_INCOME_LOAN_CODE(10),
    /**
     * 借款入账
     */
    FUND_LEND_INCOME(11),
    /**
     * 借款入账响应
     */
    FUND_LEND_INCOME_RESP(12),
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
        return Arrays.stream(FundLendIncomeProcessorType.values())
                .sorted(Comparator.comparing(FundLendIncomeProcessorType::getSeq))
                .map(FundLendIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
