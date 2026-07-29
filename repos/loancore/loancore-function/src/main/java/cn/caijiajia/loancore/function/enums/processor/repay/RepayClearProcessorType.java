package cn.caijiajia.loancore.function.enums.processor.repay;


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
public enum RepayClearProcessorType implements Processor {

    /**
     * 还款解锁幂等
     */
    REPAY_CLEAR_IDEMPOTENT(1),
    /**
     * 还款配置加载
     */
    REPAY_CONFIG(2),
    /**
     * 还款解锁
     */
    REPAY_CLEAR(3),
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
        return Arrays.stream(RepayClearProcessorType.values())
                .sorted(Comparator.comparing(RepayClearProcessorType::getSeq))
                .map(RepayClearProcessorType::name)
                .collect(Collectors.toList());
    }
}
