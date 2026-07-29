package cn.caijiajia.user.common.req;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 小贷修改手机号
 */
@Data
public class ChangeMobileReqForXd {
	/**
	 * uid
	 */
	@NotBlank(message = "uid不能为空")
	private String uid;
	/**
	 * 新手机号
	 */
	@NotBlank(message = "新手机不能为空")
	private String newMobile;
}
