package cn.caijiajia.loancore.component.processor.repay;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.repay.LoanRepayCalcBO;
import cn.caijiajia.loancore.component.processor.IProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;

/**
 * desc: 借据各成分应还金额试算流程基类
 *
 * @author 1+7
 * @date 2024/9/14 11:37 AM
 */
@Slf4j
public abstract class BaseRepayTrialProcessor<T extends LoanRepayCalcBO> implements IProcessor<T> {

    /**
     * 使用泛型参数context执行处理逻辑
     * 该方法是处理流程的核心入口，用于处理特定的业务逻辑
     * 它会根据上下文对象执行特定的处理，并记录执行时间或快照信息
     *
     * @param context 泛型参数，代表处理的上下文对象，用于传递处理所需的信息
     */
    @Override
    public ExecuteStatus process(T context) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        final ExecuteStatus executeStatus = this.doProcess(context);
        stopWatch.stop();
        // 记录快照 ?
//        if (this.snapshot()) {
//        }
        // 记录执行时间
        if (this.executeTime()) {
            log.info("processName:{},executeTime:{}", this.processName(), stopWatch.getTotalTimeMillis());
        }
        return executeStatus;
    }

    /**
     * 处理给定上下文的业务逻辑
     * 该方法首先将给定的上下文转换为适当的输入格式，然后使用计算器处理输入，
     * 最后将输出转换为特定的格式，并记录处理过程的日志
     *
     * @param context 上下文对象，具体类型由泛型T确定，用于处理业务逻辑的输入和输出
     */
    protected abstract ExecuteStatus doProcess(T context);

    /**
     * 判断是否需要保存快照
     * <p>
     * 此方法返回一个布尔值，指示是否应该保存当前状态的快照
     *
     * @return boolean 类型的值，true 表示需要保存快照，false 表示不需要保存快照
     */
    protected boolean snapshot() {
        return true;
    }

    /**
     * 确定是否需要记录执行时间
     *
     * @return 总是返回true，表示总是记录执行时间
     */
    protected boolean executeTime() {
        return true;
    }


    @Override
    public String processName() {
        return this.getClass().getSimpleName();
    }
}
