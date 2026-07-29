package cn.caijiajia.payment.service.common.decision;

import cn.caijiajia.payment.domain.bo.common.decision.DecisionContext;

/**
 * DecisionService
 *
 * @author kancy
 * @date 2020/11/11 0:00
 */
public interface DecisionService<I,O> {
    /**
     * 执行
     *
     * @param input
     * @return
     */
    O execute(I input);

    /**
     * 获取当前上下文对象
     * @return
     */
    <Context extends DecisionContext> Context getCurrentContext();
}
