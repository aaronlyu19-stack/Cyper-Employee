package cn.caijiajia.loancore.function.bo.rule;

import cn.caijiajia.loancore.common.type.TermComponentType;
import lombok.*;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/9/24 2:06 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayIncomeComponentOrder {

    /**
     * 余额类型
     */
    private TermComponentType componentType;

    /**
     * 优先级
     */
    private int priority;
}
