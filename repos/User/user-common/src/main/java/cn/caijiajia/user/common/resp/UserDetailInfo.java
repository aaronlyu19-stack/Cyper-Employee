package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * 用户中心查询详情
 */
@Data
public class UserDetailInfo {
	/**
	 * 手机号
	 */
	private String mobile;

	/**
	 * 用户ID
	 */
	private String uid;

	/**
	 * 状态
	 */
	private String status;

	/**
	 * 留资时间
	 */
	private Date leaveMobileTime;

	/**
	 * 注册时间
	 */
	private Date registerTime;

	/**
	 * 注销时间
	 */
	private Date cancelTime;

	/**
	 * 首次登录时间
	 */
	private Date firstLoginTime;

	/**
	 * 首次登录APP
	 */
	private String firstLoginApp;

	/**
	 * 首次登录设备
	 */
	private String firstLoginDevice;

	/**
	 * 会话更新时间
	 */
	private Date sessionUpdateTime;

}
