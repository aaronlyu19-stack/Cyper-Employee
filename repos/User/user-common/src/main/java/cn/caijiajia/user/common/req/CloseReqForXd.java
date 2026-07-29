package cn.caijiajia.user.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 小贷注销
 */
@Data
public class CloseReqForXd {
	/**
	 * uid
	 */
	@NotBlank(message = "uid不能为空")
	private String uid;
}
