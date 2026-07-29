package cn.sunline.cls.own.batch.ledger;

import java.util.HashMap;
import java.util.Map;

import cn.sunline.common.StringUtils;
import cn.sunline.common.exception.ProcessException;

public class RespCodeConstants {

	private static final Map<String, RespCodeConstants> RESP_CODE_MAP = new HashMap<String, RespCodeConstants>();
	
	public static RespCodeConstants MSG_200 = new RespCodeConstants("200", "处理数禾分期计划成功");
	
	public static RespCodeConstants MSG_1001 = new RespCodeConstants("1001", "重复的订单变更事件");
	
	public static RespCodeConstants MSG_1002 = new RespCodeConstants("1002", "处理订单变更事件异常");

	protected String desc;

	protected String code;

	protected RespCodeConstants(String code, String desc) {
		this.desc = desc;
		this.code = code;
		RESP_CODE_MAP.put(code, this);
	}

	public String desc() {
		return this.desc;
	}
	
	public String name() {
		return this.code;
	}
	
	public RespCodeConstants[] values() {
		return RESP_CODE_MAP.values().toArray(new RespCodeConstants[RESP_CODE_MAP.size()]);
	}
	
	public RespCodeConstants valueOf(String code) {
		return RESP_CODE_MAP.get(code);
	}
	
	/**
	 * 是否存在
	 * 
	 * @param code
	 * @return
	 */
	public static boolean contains(RespCodeConstants code) {
		return RESP_CODE_MAP.containsValue(code);
	}

	/**
	 * 是否存在
	 * 
	 * @param code
	 * @return
	 */
	public static boolean contains(String code) {
		return RESP_CODE_MAP.containsKey(code);
	}
	
	/**
	 * 判断是否成功
	 * 
	 * @param code
	 * @return
	 */
	public static boolean isSuccess(RespCodeConstants code) {
		return MSG_200.equals(code);
	}

	/**
	 * 判断是否成功
	 * 
	 * @param code
	 * @return
	 */
	public static boolean isSuccess(String code) {
		return StringUtils.equalsIgnoreCase(MSG_200.name(), code);
	}

	/**
	 * 抛出错误码及对应异常信息
	 * 
	 * @throws ProcessException
	 */
	public void exception() throws ProcessException {
		throw new ProcessException(this.code, this.desc);
	}
	
	/**
	 * 抛出错误码及对应异常信息
	 * 
	 * @throws ProcessException
	 */
	public void exception(Exception e) throws ProcessException {
		throw new ProcessException(this.code, this.desc, e);
	}


	/**
	 * 抛出错误码、对应异常信息
	 * 
	 * @throws ProcessException
	 */
	public void exception(String msg) throws ProcessException {
		throw new ProcessException(this.name(), StringUtils.isBlank(msg) ? this.desc : msg);
	}

	/* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (obj == null) {
			return false;
		}
		if (obj instanceof RespCodeConstants) {
			return this.name().equals(((RespCodeConstants) obj).name());
		} else {
			return false;
		}
	}

	@Override
	public String toString() {
		return this.code;
	}
	
	

}
