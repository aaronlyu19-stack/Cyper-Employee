package cn.caijiajia.lendengine.service.event.route;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.TaskUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ErrorHandler;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

@Component
@Slf4j
public class EventErrorHandler implements RejectedExecutionHandler, ErrorHandler {
    @Override
    public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
        log.error("batch job queue reach max limit");
    }

    @Override
    public void handleError(Throwable t) {
        TaskUtils.LOG_AND_SUPPRESS_ERROR_HANDLER.handleError(t);
    }
}
