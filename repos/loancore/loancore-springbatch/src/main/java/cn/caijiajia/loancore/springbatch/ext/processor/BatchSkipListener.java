package cn.caijiajia.loancore.springbatch.ext.processor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.listener.StepExecutionListenerSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author zfl
 * @date 2024/9/24 15:22
 */
public abstract class BatchSkipListener extends StepExecutionListenerSupport implements SkipListener {
    private final Logger logger = LoggerFactory.getLogger(BatchSkipListener.class);
    protected StepExecution stepExecution;

    public BatchSkipListener() {
    }

    @Override
    public void onSkipInRead(Throwable t) {
        this.logger.error("批量读取处理过程异常处理{}", this.stepExecution.getJobExecutionId(), t);
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void onSkipInWrite(Object item, Throwable t) {
        this.logger.error("批量写处理过程异常处理{}", item, t);
        this.exceptionHandMethod(item, t);
    }

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void onSkipInProcess(Object item, Throwable t) {
        this.logger.error("批量处理过程异常处理{}", item, t);
        this.exceptionHandMethod(item, t);
    }

    public void exceptionHandMethod(Object item, Throwable t) {
    }

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.stepExecution = stepExecution;
    }
}
