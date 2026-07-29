package cn.caijiajia.loancore.loancorebatch.processor.daily;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.listener.RetryListenerSupport;

public class OptimisticLockListener extends RetryListenerSupport {
	private final Logger logger = LoggerFactory.getLogger(OptimisticLockListener.class);

	@Override
	public <T, E extends Throwable> boolean open(RetryContext context, RetryCallback<T, E> callback) {
		if (context.getRetryCount() > 0) {
			logger.warn("OptimisticLockListener#open重试次数{}", context.getRetryCount());
		}
		return true;
	}

	@Override
	public <T, E extends Throwable> void close(RetryContext context, RetryCallback<T, E> callback,
			Throwable throwable) {
		if (context.getRetryCount() > 0) {
			logger.warn("OptimisticLockListener#close重试次数{}", context.getRetryCount());
		}
	}

	@Override
	public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback,
			Throwable throwable) {
		if (context.getRetryCount() > 0) {
			logger.warn("OptimisticLockListener#onError重试次数{}", context.getRetryCount());
		}

	}

}
