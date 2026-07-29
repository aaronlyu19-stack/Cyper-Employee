package cn.caijiajia.loancore.component.service.loancode.condition;

import cn.caijiajia.loancore.component.bo.common.TermChangeBO;

/**
 * 条件表达式接口
 * 用于判断账务码条件是否满足
 *
 * @author zfl
 * @date 2025/12/22
 */
public interface ConditionExpression {

    /**
     * 评估条件是否满足
     *
     * @param termChangeBO 分期变更信息
     * @return true-满足条件, false-不满足条件
     */
    boolean evaluate(TermChangeBO termChangeBO);
}