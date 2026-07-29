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
public enum FundRepayClearProcessorType implements Processor {

    /**
     * 还款解锁幂等
     */
    FUND_REPAY_CLEAR_IDEMPOTENT(1),
    /**
     * 还款配置加载
     */
    REPAY_CONFIG(2),
    /**
     * 还款解锁
     */
    FUND_REPAY_CLEAR(3),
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
        return Arrays.stream(FundRepayClearProcessorType.values())
                .sorted(Comparator.comparing(FundRepayClearProcessorType::getSeq))
                .map(FundRepayClearProcessorType::name)
                .collect(Collectors.toList());
    }
}
