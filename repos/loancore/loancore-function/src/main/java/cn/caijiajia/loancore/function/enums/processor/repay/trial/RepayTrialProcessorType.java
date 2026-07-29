package cn.caijiajia.loancore.function.enums.processor.repay.trial;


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
public enum RepayTrialProcessorType implements Processor {

    /**
     * 还款订单加载
     */
    REPAY_ORDER_LOAD(10),
    /**
     * 还款配置加载
     */
    REPAY_CONFIG(20),
    /**
     * 还款模式计算
     */
    REPAY_MODE_CALCULATOR(30),
    /**
     * 还款试算(应还计划调整)
     */
    REPAY_TRIAL_CALC(40),
    /**
     * 还款金额分配
     */
    REPAY_AMOUNT_INCOME(50),
    /**
     * 还款试算响应
     */
    REPAY_TRIAL_RESP(100),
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
        return Arrays.stream(RepayTrialProcessorType.values())
                .sorted(Comparator.comparing(RepayTrialProcessorType::getSeq))
                .map(RepayTrialProcessorType::name)
                .collect(Collectors.toList());
    }
}
