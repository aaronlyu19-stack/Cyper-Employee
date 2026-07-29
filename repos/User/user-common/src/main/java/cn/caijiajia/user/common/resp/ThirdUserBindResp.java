package cn.caijiajia.user.common.resp;

import lombok.Data;

import java.util.Date;

/**
 * 第三方用户绑定响应
 */
@Data
public class ThirdUserBindResp {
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

	/**
	 * 还呗uid
	 */
	private String uid;

	/**
	 * 绑定状态（BIND：绑定、UNBIND：解绑）
	 */
	private String bindStatus;
	/**
	 * 绑定时间
	 */
	private Date bindAt;

}
