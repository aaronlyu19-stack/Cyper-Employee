package cn.caijiajia.loancore.function.enums.processor.repay;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款申请流程处理器流程
 *
 * @author wangtaotao
 */
@AllArgsConstructor
@Getter
public enum RepayApplyProcessorType implements Processor {

    /**
     * 还款申请幂等校验
     */
    REPAY_APPLY_IDEMPOTENT(1),
    /**
     * 还款订单加载及校验
     */
    REPAY_ORDER_LOAD(2),
    /**
     * 还款申请保存
     */
    REPAY_APPLY(3),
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
        return Arrays.stream(RepayApplyProcessorType.values())
                .sorted(Comparator.comparing(RepayApplyProcessorType::getSeq))
                .map(RepayApplyProcessorType::name)
                .collect(Collectors.toList());
    }
}
