package cn.sunline.cls.own.batch.common;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.stereotype.Component;

/**
 * 手动设置Async使用kite线程池
 * @author admin
 *
 */
@Component
public class AsyncCfg implements AsyncConfigurer {
  @Autowired
  @Qualifier("kiteAsyncThreadPool")
  private Executor kiteAsyncThreadPool;
	
  private Logger logger = LoggerFactory.getLogger(getClass());

  @Override
  public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
    return null;
  }

  @Override
  public Executor getAsyncExecutor() {
	  logger.info("使用kite线程池kiteAsyncThreadPool");
    return kiteAsyncThreadPool;
  }

  class LogAsyncExceptionHandler implements AsyncUncaughtExceptionHandler {

    //手动处理捕获的异常
    @Override
    public void handleUncaughtException(Throwable throwable, Method method, Object... obj) {
    	logger.info("Async execute error ",throwable);
    }

  }


}
