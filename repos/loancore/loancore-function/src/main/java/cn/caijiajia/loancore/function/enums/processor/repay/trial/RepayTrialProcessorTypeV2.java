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
public enum RepayTrialProcessorTypeV2 implements Processor {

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
     * 订单分组
     */
    REPAY_GROUP_BY_BILL(40),
    /**
     * 联合贷订单还款
     */
    JOINT_LOAN_REPAY_TRIAL(50),
    /**
     * 常规订单还款
     */
    NORMAL_REPAY_TRIAL(60),
    /**
     * 还款试算响应
     */
    REPAY_TRIAL_RESP_V2(100),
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
        return Arrays.stream(RepayTrialProcessorTypeV2.values())
                .sorted(Comparator.comparing(RepayTrialProcessorTypeV2::getSeq))
                .map(RepayTrialProcessorTypeV2::name)
                .collect(Collectors.toList());
    }
}
