package cn.caijiajia.channelcore.exception;

/**
 * <strong> 异步轮询异常类型 </strong>
 * 
 * 场景：当异步处理非终态，需要任务重新执行可以抛这个类，异常类型是继承cn.caijiajia.channelcore.exception.ServiceException
 * 
 * @author shaowei.duan
 */
public class PollingServiceException extends cn.caijiajia.channelcore.exception.ServiceException{
	private static final long serialVersionUID = -1797309616679314965L;

	public PollingServiceException() {
	}
	
	public PollingServiceException(String errorCode, String message) {
		super(errorCode, message, new RuntimeException(message));
	}
}
