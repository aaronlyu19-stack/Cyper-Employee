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
public enum LendTrialProcessorType implements Processor {

    /**
     * 利率计算及校验
     */
    LOAN_RATE_CALCULATE(10),
    /**
     * 账务基本信息校验
     */
    LOAN_TRIAL_CHECK(20),
    /**+
     * 加载借款配置
     */
    LEND_CONFIG(30),
    /**
     * 还款日计算
     */
    REPAY_DATE_CALCULATE(40),
    /**
     * 本息计算
     */
    PRINCIPAL_INTEREST_CALCULATE(50),
    /**
     * 担保费计算
     */
    GUARANTEE_CALCULATE(60),
    /**
     * 产品优惠计算
     */
    PRODUCT_COUPON_CALCULATE(70),
    /**
     * 优惠券计算
     */
    COUPON_CALCULATE(80),
    /**
     * 借款试算响应
     */
    LEND_TRIAL_RESP(90),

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
        return Arrays.stream(LendTrialProcessorType.values())
                .sorted(Comparator.comparing(LendTrialProcessorType::getSeq))
                .map(LendTrialProcessorType::name)
                .collect(Collectors.toList());
    }

}
