package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.component.bo.common.TermChangeBO;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * NOT逻辑条件表达式
 * 对子条件取反
 *
 * @author zfl
 * @date 2025/12/22
 */
@Getter
@AllArgsConstructor
public class NotCondition implements ConditionExpression {

    /**
     * 子条件
     */
    private ConditionExpression condition;

    @Override
    public boolean evaluate(TermChangeBO termChangeBO) {
        if (condition == null) {
            return false;
        }
        return !condition.evaluate(termChangeBO);
    }
}
