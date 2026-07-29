package cn.caijiajia.user.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 用户注册接口请求参数（从personas迁过来的）
 * @author : zds
 * @date : 2024/6/19 20:19
 */
@Data
public class UserRegistryReq {
	/**
	 * 手机号
	 */
	@NotBlank(message = "mobile不能为空")
	private String mobile;

	/**
	 * 服务端埋点bo
	 */
	private TraceBo traceBo;
}
