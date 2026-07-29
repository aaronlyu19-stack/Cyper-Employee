package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * SessionInfoResp
 */
@Data
public class SessionInfoResp {
	/**
	 * 应用
	 */
	private String appName;

	/**
	 * 设备id
	 */
	private String deviceId;

	/**
	 * 长session最后刷新时间
	 */
	private Date longSessionLastRefreshTime;

	/**
	 * 长session过期时间
	 */
	private Date longSessionExpireTime;

	/**
	 * 长session是否过期
	 */
	private Boolean isLongSessionExpired;

	/**
	 * 短session最后刷新时间
	 */
	private Date shortSessionLastRefreshTime;

	/**
	 * 短session过期时间
	 */
	private Date shortSessionExpireTime;

	/**
	 * 短session是否过期
	 */
	private Boolean isShortSessionExpired;
}
