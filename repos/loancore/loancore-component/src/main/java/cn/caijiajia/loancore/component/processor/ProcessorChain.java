package cn.caijiajia.loancore.component.processor;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.config.ProcessorConfig;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import cn.caijiajia.loancore.function.util.MapUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 处理器调用链
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Component
public class ProcessorChain {

    @Autowired
    @Qualifier("feeFunctionProcessorMap")
    private Map<String, IProcessor<? extends FeeFunctionContext>> feeFunctionProcessorMap;
    @Autowired
    private ProcessorConfig processorConfig;

    public void doProcess(FeeFunctionContext context, List<String> processorsName) {
        // 读取配置获取processor实现类
        final List<IProcessor<? extends FeeFunctionContext>> lendProcessors = this.getProcessors(processorsName);
        // 执行处理器链
        this.process(context, lendProcessors);
    }

    /**
     * 根据处理器名称列表获取对应的处理器实例
     *
     * @param processorsName 处理器名称列表，这些处理器将被用于贷款处理
     * @return 返回一个IProcessor实现的列表，这些处理器将被用于处理费函数上下文
     * @throws LoanBizException 如果找不到对应的处理器配置或实例，则抛出此异常
     */
    public List<IProcessor<? extends FeeFunctionContext>> getProcessors(List<String> processorsName) {
        return processorsName.stream()
                .map(pn -> MapUtil.getOptional(pn, processorConfig.getProcessorMapping()).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.PROCESSOR_CHECK_FAIL_NULL,
                        pn + " not found")))
                .map(pn -> MapUtil.getOptional(pn, feeFunctionProcessorMap).orElseThrow(() -> new LoanBizException(ErrorResponseEnum.PROCESSOR_CHECK_FAIL_NULL,
                        pn + " not found")))
                .collect(Collectors.toList());
    }

    /**
     * 处理费函数上下文对象
     *
     * @param context    费函数上下文对象，提供了处理费函数所需的上下文信息
     * @param processors 一个或多个处理程序，用于对上下文对象进行处理
     * @param <T>        泛型参数，扩展自FeeFunctionContext，用于确保上下文和处理程序类型一致
     * @return 返回处理后的上下文对象
     */
    public <T extends FeeFunctionContext> T process(T context, IProcessor<T>... processors) {
        return process(context, Arrays.stream(processors).collect(Collectors.toList()));
    }

    /**
     * 处理费函数上下文对象
     * <p>
     * 该方法接收一个费函数上下文对象和一个处理器列表，然后依次通过每个处理器处理上下文对象
     * 它提供了一种通用的方式来处理不同类型的费函数上下文，确保了处理流程的灵活性和扩展性
     *
     * @param <T>        泛型参数，扩展自FeeFunctionContext，表示费函数的上下文对象类型
     * @param context    费函数上下文对象，由方法接收并返回
     * @param processors 处理器列表，每个处理器负责对费函数上下文执行特定的处理逻辑
     * @return 返回处理后的费函数上下文对象
     */
    @SuppressWarnings("unchecked")
    private <T extends FeeFunctionContext> T process(T context, List<IProcessor<? extends FeeFunctionContext>> processors) {
        for (IProcessor<? extends FeeFunctionContext> processor : processors) {
            final ExecuteStatus executeStatus = ((IProcessor<T>) processor).process(context);
            if (ExecuteStatus.STOP.equals(executeStatus)) {
                return context;
            }
        }
        return context;
    }

}
