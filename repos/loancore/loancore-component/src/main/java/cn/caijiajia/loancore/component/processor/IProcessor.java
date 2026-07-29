package cn.caijiajia.loancore.component.processor;

import cn.caijiajia.loancore.common.type.ExecuteStatus;

/**
 * <pre>
 * 放款上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
public interface IProcessor<T> {

    /**
     * 处理给定的上下文对象。
     * 此方法是处理流程的主要入口点，它将根据传入的上下文对象执行特定的处理逻辑，
     * 并记录处理过程的时间消耗或快照信息。
     *
     * @param context 泛型参数，表示处理的上下文对象，用于传递处理所需的业务数据和状态信息。
     */
    ExecuteStatus process(T context);

    /**
     * 获取当前处理过程的名称。
     *
     * @return 返回一个字符串，表示当前处理过程的名称。
     */
    String processName();
}
