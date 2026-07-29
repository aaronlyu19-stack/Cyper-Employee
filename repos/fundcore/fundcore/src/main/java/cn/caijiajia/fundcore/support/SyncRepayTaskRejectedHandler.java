package cn.caijiajia.fundcore.support;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Slf4j
public class SyncRepayTaskRejectedHandler implements RejectedExecutionHandler {


    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
        log.warn("同步还款任务没有执行：{}", r.toString());
    }
}
