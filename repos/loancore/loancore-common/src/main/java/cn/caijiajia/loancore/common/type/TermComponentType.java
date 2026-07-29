package cn.caijiajia.loancore.common.type;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


/**
 * desc: 分期金额成分
 *
 * @author 1+7
 * @date 2024/8/19 4:40 PM
 */
@AllArgsConstructor
@Getter
public enum TermComponentType {

    /**
     * 本金
     */
    PRINCIPAL("本金","PRINCIPAL"),
    /**
     * 利息
     */
    INTEREST("利息","LEGAL_INTEREST"),
    /**
     * 罚息
     */
    PENALTY("罚息","PENALTY"),
    /**
     * 复利
     */
    COMPOUND( "复利","COMPOUND"),
    /**
     * 滞纳金
     */
    LATE_FEE( "滞纳金","LATE_FEE"),
    /**
     * 提前结清手续费
     */
    ADV_SETTLE_FEE( "提前结清手续费","ADV_SETTLE_FEE"),
    /**
     * 担保费
     */
    GUARANTEE_FEE("担保费","GUARANTEE_FEE"),

    ACCTING("计提利息","ACCTING"),
    UN_ACCTING("未计提利息","UN_ACCTING")
    ;

    private final String desc;

    private final String alias;

    /**
     * 根据别名获取
     * @param alias 别名
     * @return TermComponentType
     */
    public static TermComponentType getByAlias(String alias) {
        for (TermComponentType termComponentType : TermComponentType.values()) {
            if (termComponentType.getAlias().equals(alias)) {
                return termComponentType;
            }
        }
        return null;
    }

    /**
     * 获取sum自平衡校验的成分
     * @return List<TermComponentType>
     */
    public static List<TermComponentType> getUnSumTermComponentType() {
        return Lists.newArrayList(TermComponentType.UN_ACCTING,
                TermComponentType.ACCTING);
    }

    /**
     * 获取需要自平衡校验的成分
     * @return List<TermComponentType> 成分列表
     */
    public static List<TermComponentType> getTermSumComponent() {
        return Arrays.stream(TermComponentType.values())
                .filter(termComponentType -> !getUnSumTermComponentType().contains(termComponentType))
                .collect(Collectors.toList());
    }

}
