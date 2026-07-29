package cn.caijiajia.feecalculator.service.configs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author zhangxin
 * @date 2021-03-11 10:13
 */
public class TaskExecutorRejectedHandler implements RejectedExecutionHandler {

    private Logger logger = LoggerFactory.getLogger(TaskExecutorRejectedHandler.class);

    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
        logger.info("executor task queue reach max limit");
    }
}
