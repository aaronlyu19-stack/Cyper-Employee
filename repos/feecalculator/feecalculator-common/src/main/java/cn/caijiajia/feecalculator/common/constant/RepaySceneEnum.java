package cn.caijiajia.feecalculator.common.constant;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum RepaySceneEnum {
    OVERDUE_REPAY(10, "逾期还款"),
    EARLY_SETTLE(20, "提前结清"),
    DUE_REPAY(30, "到期日还款"),
    EARLY_REPAY(40, "提前还款"),
    AFTER_EARLY_REPAY(50, "未来期还款"),
    ;

    /**
     * 执行优先级
     */
    private int order;
    /**
     * 描述
     */
    private String desc;


    public static final List<RepaySceneEnum> repaySceneSortList = Arrays.stream(RepaySceneEnum.values()).sorted(Comparator.comparingInt(RepaySceneEnum::getOrder)).collect(Collectors.toList());

    /**
     * 需要重算的还款场景
     */
    public static final List<RepaySceneEnum> recalcRepaySceneList = Lists.newArrayList(EARLY_REPAY, EARLY_SETTLE);

}
