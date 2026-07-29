package cn.caijiajia.user.common.req;


import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户注册接口请求参数（给小贷用的，可以指定uid）
 * @author : zds
 * @date : 2024/6/19 20:19
 */
@Data
public class UserRegistryForXdReq {
	/**
	 * 手机号
	 */
	@NotBlank(message = "mobile不能为空")
	private String mobile;

	/**
	 * uid
	 *
	 */
	private String uid;
}
