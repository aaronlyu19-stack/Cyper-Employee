package cn.caijiajia.lendengine.base.bizflow;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author limingliang
 */
@Slf4j
public class ThreadPoolTaskExecutorForBizFlow extends ThreadPoolTaskExecutor {

    private static final long serialVersionUID = -8415349417557528472L;

    @Override
    public void execute(Runnable task) {
        RunnableForBizFlow runnable = new RunnableForBizFlow(task);
        printAlert(getThreadPoolExecutor());
        super.execute(runnable);
    }

    private void printAlert(ThreadPoolExecutor threadPoolExecutor) {
        int count = threadPoolExecutor.getQueue().size();
        if (count > 150) {
            long completedTaskCount = threadPoolExecutor.getCompletedTaskCount();
            log.warn("bizflow线程池中有任务积压, 已完成任务: {}，积压任务: {}", completedTaskCount, count);
        }
    }
}
