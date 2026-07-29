package cn.caijiajia.user.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 注销请求
 */
@Data
public class CloseReq {
	/**
	 * uid
	 */
	@NotBlank(message = "uid不能为空")
	private String uid;
}
