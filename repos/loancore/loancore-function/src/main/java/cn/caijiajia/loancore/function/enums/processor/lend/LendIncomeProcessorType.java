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
public enum LendIncomeProcessorType implements Processor {

    /**
     * 借款入账幂等
     */
    LEND_INCOME_IDEMPOTENT(1),
    /**
     * 利率计算
     */
    LOAN_RATE_CALCULATE(2),
    /**
     * 借款校验
     */
    LOAN_CHECK(3),
    /**
     * 加载借款配置
     */
    LEND_CONFIG(4),
    /**
     * 还款日计算
     */
    REPAY_DATE_CALCULATE(5),
    /**
     * 本息计算
     */
    PRINCIPAL_INTEREST_CALCULATE(6),
    /**
     * 担保费计算
     */
    GUARANTEE_CALCULATE(7),
    /**
     * 产品优惠计算
     */
    PRODUCT_COUPON_CALCULATE(8),
    /**
     * 优惠券计算
     */
    COUPON_CALCULATE(9),
    /**
     * 借款入账生成账务码
     */
    LEND_INCOME_LOAN_CODE(10),
    /**
     * 借款入账
     */
    LEND_INCOME(11),
    /**
     * 借款入账响应
     */
    LEND_INCOME_RESP(12),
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
        return Arrays.stream(LendIncomeProcessorType.values())
                .sorted(Comparator.comparing(LendIncomeProcessorType::getSeq))
                .map(LendIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
