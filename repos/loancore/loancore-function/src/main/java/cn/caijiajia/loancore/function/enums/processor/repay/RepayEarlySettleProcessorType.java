package cn.caijiajia.loancore.function.enums.processor.repay;


import cn.caijiajia.loancore.function.enums.Processor;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 提前结清子流程处理器流程
 *
 * @author wangtaotao
 */
@AllArgsConstructor
@Getter
public enum RepayEarlySettleProcessorType implements Processor {

    /**
     * 优惠追回
     */
    RES_COUPON_BACK(1, false),

    /**
     * 利息计算
     */
    RES_INTEREST(5, true),
    /**
     * 保费计算
     */
    RES_GUARANTEE_FEE(10, true),
    /**
     * 提前结清手续费计算
     */
    RES_ADV_SETTLE_FEE(15, true),

    /**
     * 产品优惠
     */
    RES_PRODUCT_COUPON(20, false),
    /**
     * 放款优惠
     */
    RES_LEND_COUPON(25, false),
    /**
     * 还款优惠
     */
    RES_REPAY_COUPON(30, false),
    ;

    /**
     * 执行顺序
     */
    private final Integer seq;

    /**
     * 成份重算
     */
    private final boolean componentTrial;

    /**
     * 获取执行器列表
     *
     * @return
     */
    public static List<String> getProcessorList() {
        return Arrays.stream(RepayEarlySettleProcessorType.values())
                .sorted(Comparator.comparing(RepayEarlySettleProcessorType::getSeq))
                .map(RepayEarlySettleProcessorType::name)
                .collect(Collectors.toList());
    }

    /**
     * 获取执行器列表
     *
     * @return
     */
    public static List<String> getComponentTrialProcessorList() {
        return Arrays.stream(RepayEarlySettleProcessorType.values())
                .filter(it -> it.componentTrial)
                .sorted(Comparator.comparing(RepayEarlySettleProcessorType::getSeq))
                .map(RepayEarlySettleProcessorType::name)
                .collect(Collectors.toList());
    }
}
