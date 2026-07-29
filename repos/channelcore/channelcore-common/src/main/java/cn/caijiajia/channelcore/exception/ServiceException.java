package cn.caijiajia.channelcore.exception;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;

/**
 * <strong> Service异常 </strong>
 * @author shaowei.duan
 */
public class ServiceException extends RuntimeException {
	
	private static final long serialVersionUID = 3090255864907796316L;
	/** 返回码 */
	private String errorCode;
	/** 信息 */
	private String errorMessage;
	/** 处理状态(提交成功 T 处理成功S 失败F 未知 U)
	 *  @see cn.caijiajia.channelcore.enums.RespChannelCoreCode **/
	private String st;
	/** 返回结果消息对象 **/
	private Object response ;
	
	/**
	 * 构造函数
	 */
	public ServiceException() {
		super();
	}
	/**
	 * 构造函数
	 * 
	 * @param errorCode
	 */
	public ServiceException(String errorCode) {
		super(errorCode);
	}
	/**
	 * 构造函数
	 * 
	 * @param cause
	 */
	public ServiceException(Throwable cause) {
		super(cause);
	}

	/**
	 * 构造函数
	 * 
	 * @param errorCode
	 * @param cause
	 */
	public ServiceException(String errorCode, Throwable cause) {
		super(cause);
		this.errorCode = errorCode;
	}

	/**
	 * 构造函数
	 * 
	 * @param errorCode
	 * @param message
	 */
	public ServiceException(String errorCode, String message) {
		super(message);
		this.errorCode = errorCode;
		this.errorMessage = message;
	}
	
	/**
	 * 构造函数
	 * 
	 * @param errorCode
	 * @param message
	 */
	public ServiceException(String errorCode, String message, String st) {
		super(message);
		this.errorCode = errorCode;
		this.errorMessage = message;
		this.st = st;
	}
	public ServiceException(ChannelBusinessErrorEnum errorEnum) {
		super(errorEnum.getMsg());
		this.errorCode = errorEnum.getCode();
		this.errorMessage = errorEnum.getMsg();
		this.st = RespChannelCoreCode.STATUS_F.getCode();
	}

	public ServiceException(ChannelBusinessErrorEnum errorEnum, String st) {
		super(errorEnum.getMsg());
		this.errorCode = errorEnum.getCode();
		this.errorMessage = errorEnum.getMsg();
		this.st = st;
	}
	/**
	 * 构造函数
	 * 
	 * @param errorCode
	 * @param message
	 * @param cause
	 */
	public ServiceException(String errorCode, String message, Throwable cause) {
		super(cause);
		this.errorCode = errorCode;
		this.errorMessage = message;
	}

	/**
	 * Getter method for property <tt>errorCode</tt>.
	 * 
	 * @return property value of errorCode
	 */
	public String getErrorCode() {
		return errorCode;
	}

	/**
	 * Setter method for property <tt>errorCode</tt>.
	 * 
	 * @param errorCode
	 *            value to be assigned to property errorCode
	 */
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	/**
	 * Getter method for property <tt>errorMessage</tt>.
	 * 
	 * @return property value of errorMessage
	 */
	public String getErrorMessage() {
		return errorMessage;
	}

	/**
	 * Setter method for property <tt>errorMessage</tt>.
	 * 
	 * @param errorMessage
	 *            value to be assigned to property errorMessage
	 */
	public void setErrorMessage(String errorMessage) {
		this.errorMessage = errorMessage;
	}

	public String getSt() {
		return st;
	}

	public void setSt(String st) {
		this.st = st;
	}
	
	public Object getResponse() {
		return response;
	}
	public void setResponse(Object response) {
		this.response = response;
	}
	
}
