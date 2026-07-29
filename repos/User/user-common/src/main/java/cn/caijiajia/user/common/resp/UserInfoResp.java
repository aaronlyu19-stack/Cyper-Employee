package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * UserInfoResp
 */
@Data
public class UserInfoResp {
	/**
	 * 用户ID
	 */
	private String uid;

	/**
	 * 手机号
	 */
	private String mobile;

	/**
	 * 状态
	 */
	private String status;

	/**
	 * 留手机号时间
	 */
	private Date leaveMobileTime;

	/**
	 * 注册时间
	 */
	private Date registerTime;
}
