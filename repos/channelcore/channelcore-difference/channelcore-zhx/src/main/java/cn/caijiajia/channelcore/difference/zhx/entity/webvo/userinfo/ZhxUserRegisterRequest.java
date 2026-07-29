package cn.caijiajia.channelcore.difference.zhx.entity.webvo.userinfo;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhxUserRegisterRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 1L;
	/** 注册手机号 **/
	@NotBlank(message = "注册手机号不能为空")
	private String mobile;
	/** zhx用户ID **/
	@NotBlank(message = "zhx用户ID不能为空")
	private String userId;
	
	public String getMobile() {
		return mobile;
	}
	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}
}
