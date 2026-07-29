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
public enum JointSubLendIncomeProcessorType implements Processor {
    /**
     * 还款日计算
     */
    REPAY_DATE_CALCULATE(10),
    /**
     * 本息计算
     */
    PRINCIPAL_INTEREST_CALCULATE(20),
    /**
     * 担保费计算
     */
    GUARANTEE_CALCULATE(30),
    /**
     * 产品优惠计算
     */
    PRODUCT_COUPON_CALCULATE(40),
    /**
     * 优惠券计算
     */
    COUPON_CALCULATE(50),
    /**
     * 借款入账生成账务码
     */
    LEND_INCOME_LOAN_CODE(60),
    /**
     * 子借据入账结果处理
     */
    JOINT_SUB_LEND_INCOME_RESULT(70),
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
        return Arrays.stream(JointSubLendIncomeProcessorType.values())
                .sorted(Comparator.comparing(JointSubLendIncomeProcessorType::getSeq))
                .map(JointSubLendIncomeProcessorType::name)
                .collect(Collectors.toList());
    }
}
