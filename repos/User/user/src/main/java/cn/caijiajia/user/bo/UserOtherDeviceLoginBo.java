package cn.caijiajia.user.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户异设备登录事件bo
 * @author : zds
 * @date : 2024/6/14 9:23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserOtherDeviceLoginBo {
	/**
	 * uid
	 */
	private String uid;
	/**
	 * app名称
	 */
	private String appName;
	/**
	 * 登录时间
	 */
	private Date loginAt;
	/**
	 * 新的短session
	 */
	private String newSessionId;
	/**
	 * 新的cjjid
	 */
	private String newCjjId;
	/**
	 * 新的设备名称
	 */
	private String newDeviceName;
	/**
	 * 老的短session
	 */
	private String oldSessionId;
	/**
	 * 老的cjjid
	 */
	private String oldCjjId;
	/**
	 * 老的设备名称
	 */
	private String oldDeviceName;
}
