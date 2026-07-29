package cn.caijiajia.user.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 二次放号，释放手机号请求
 */
@Data
public class ReleaseMobileReq {
	@NotBlank(message = "uid不能为空")
	private String uid;
}
