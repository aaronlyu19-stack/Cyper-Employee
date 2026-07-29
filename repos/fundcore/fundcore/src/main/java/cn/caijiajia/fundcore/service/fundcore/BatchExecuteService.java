package cn.caijiajia.fundcore.service.fundcore;


import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.task.TaskExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;

@Service
@Slf4j
public class BatchExecuteService {
    @Autowired
    private TaskExecutor taskExecutor;


    public <T> Boolean execute(List<T> processList, Executable <T> executable, Integer threadNum, Integer maxProcess) {
        if(threadNum==null||threadNum<=0){
            threadNum=20;
        }
        if (CollectionUtils.isEmpty(processList)) {
            return true;
        }
        if (processList.size() > maxProcess) {
            return false;
        }

        ConcurrentLinkedQueue<T> queue = new ConcurrentLinkedQueue <>();
        queue.addAll(processList);
        final Boolean[] isException = {true};
        if (threadNum > 1) {
            CountDownLatch latch = new CountDownLatch(threadNum);
            for (int j = 0; j < threadNum; j++) {
                taskExecutor.execute(new RetryTaskThread <>(queue, latch, t -> {
                    try {
                        Boolean excute = executable.excute(t);
                        if (!excute) {
                            isException[0] = false;
                        }
                        return excute;
                    } catch (Exception e) {
                        isException[0] = false;
                        log.warn("当前任务处理异常",e);
                        throw e;
                    }
                }));
            }

            try {
                latch.await();
                return isException[0];
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("latch error", e);
                return false;
            }
        } else {
            new RetryTaskThread <>(queue, t -> {
                try {
                    return executable.excute(t);
                } catch (Exception e) {
                    isException[0] = false;
                    throw e;
                }
            }).run();
            return isException[0];
        }
    }



    public interface Executable<T> {
        Boolean excute(T t);
    }


    private class RetryTaskThread<T> implements Runnable {

        private ConcurrentLinkedQueue <T> queue;

        private CountDownLatch latch;
        private Executable <T> executeAble;

        RetryTaskThread(ConcurrentLinkedQueue <T> queue, CountDownLatch latch, Executable <T> executable) {
            this.queue = queue;
            this.latch = latch;
            this.executeAble = executable;
        }

        RetryTaskThread(ConcurrentLinkedQueue <T> queue, Executable <T> executable) {
            this.queue = queue;
        }

        @Override
        public void run() {
            T task;
            try {
                while ((task = queue.poll()) != null) {
                    try {
                        executeAble.excute(task);
                    } catch (Exception e) {
                        log.warn("批量 执行异常:" + JSON.toJSONString(task), e);
                    }
                }
            } finally {
                if (latch != null) {
                    latch.countDown();
                }
            }
        }
    }
}
