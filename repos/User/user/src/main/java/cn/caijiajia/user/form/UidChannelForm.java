package cn.caijiajia.user.form;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author : zds
 * @date : 2023/9/24 10:14
 */
@Data
public class UidChannelForm {
	@NotBlank(message = "uid不能为空")
	private String uid;
	// 渠道为空，标识全部退出登录
	private String channel;
}
