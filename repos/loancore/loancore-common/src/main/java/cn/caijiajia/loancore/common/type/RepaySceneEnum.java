package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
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
    private final int order;
    /**
     * 描述
     */
    private final String desc;

    public static String safeName(RepaySceneEnum repaySceneEnum) {
        return repaySceneEnum == null ? null : repaySceneEnum.name();
    }


    public static final List<RepaySceneEnum> repaySceneSortList = Arrays.stream(RepaySceneEnum.values()).sorted(Comparator.comparingInt(RepaySceneEnum::getOrder)).collect(Collectors.toList());

    /**
     * 存在单独入账逻辑的场景
     */
    public static final List<RepaySceneEnum> extraIncomeSceneList = Lists.newArrayList(EARLY_SETTLE);

    /**
     * 需要重算的还款场景
     */
    public static final List<RepaySceneEnum> recalcRepaySceneList = Lists.newArrayList(EARLY_REPAY, EARLY_SETTLE);

    public static Optional<RepaySceneEnum> instance(String name){
        return Arrays.stream(RepaySceneEnum.values()).filter(item -> item.name().equals(name)).findFirst();
    }

}
