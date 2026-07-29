package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * AND逻辑条件表达式
 * 所有子条件都必须满足
 *
 * @author zfl
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public class AndCondition implements ConditionExpression {

    /**
     * 子条件列表
     */
    private List<ConditionExpression> conditions;

    @Override
    public boolean evaluate(TermChangeBO termChangeBO) {
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }
        return conditions.stream().allMatch(condition -> condition.evaluate(termChangeBO));
    }
}
