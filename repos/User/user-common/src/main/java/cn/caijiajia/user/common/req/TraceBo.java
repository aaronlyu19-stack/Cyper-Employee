package cn.caijiajia.user.common.req;

import lombok.Data;

/**
 * 服务端埋点bo
 */
@Data
public class TraceBo {
	/**
	 * 业务流程实例id
	 * */
	private String bizBehaviorId;
	/**
	 * bizTraceId
	 * */
	private String bizTraceId;
	/**
	 * 登录方式
	 */
	private String loginType;

	/**
	 * 渠道编码
	 */
	private String channel;
}