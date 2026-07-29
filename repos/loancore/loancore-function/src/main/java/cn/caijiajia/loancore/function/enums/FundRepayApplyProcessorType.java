package cn.caijiajia.loancore.function.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 资金账-还款申请流程处理器流程
 *
 * @author wangtaotao
 */
@AllArgsConstructor
@Getter
public enum FundRepayApplyProcessorType implements Processor {

    /**
     * 还款申请幂等校验
     */
    FUND_REPAY_APPLY_IDEMPOTENT(1),
    /**
     * 还款订单加载及校验
     */
    FUND_REPAY_ORDER_LOAD(2),
    /**
     * 还款申请保存
     */
    FUND_REPAY_APPLY(3),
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
        return Arrays.stream(FundRepayApplyProcessorType.values())
                .sorted(Comparator.comparing(FundRepayApplyProcessorType::getSeq))
                .map(FundRepayApplyProcessorType::name)
                .collect(Collectors.toList());
    }
}
