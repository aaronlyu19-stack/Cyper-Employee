package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * OR逻辑条件表达式
 * 任一子条件满足即可
 *
 * @author zfl
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public class OrCondition implements ConditionExpression {

    /**
     * 子条件列表
     */
    private List<ConditionExpression> conditions;

    @Override
    public boolean evaluate(TermChangeBO termChangeBO) {
        if (conditions == null || conditions.isEmpty()) {
            return false;
        }
        return conditions.stream().anyMatch(condition -> condition.evaluate(termChangeBO));
    }
}
