package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * APP微信绑定
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppWxLoginBindReq {
	/**
	 * 第三方平台类型
	 * WEIXIN：微信
	 * BAIDU：百度
	 * DOUYIN：抖音
	 * ALI：阿里
	 */
	private String thirdPartyPlatform;

	/**
	 * 应用类型
	 * APP：移动应用
	 * GZH：公众号
	 * MINI_APP：小程序
	 */
	private String appType;

	private String appId;

	private String openId;

	private String unionId;

	private String uid;
	/**
	 * 第三方的用户信息
	 */
	private String userInfo;
	/**
	 *第三方的用户设置
	 */
	private String userSetting;
}
