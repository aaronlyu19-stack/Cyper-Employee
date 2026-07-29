package cn.caijiajia.channelcore.difference.yzf.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 协议列表请求
 */
@Getter
@Setter
@NoArgsConstructor
public class YzfSceneAgreeRequest extends RestFulRequestBody{

	private static final long serialVersionUID = -5371667968821816630L;

	/**
	 * 合作方用户ID
	 */
	@NotBlank(message="合作方用户ID必填")
	private String userId;

	/**
	 * 场景
	 * CREDIT_APPLY 授信
	 * LEND 借款
	 * BIND_CARD 绑卡
	 */
	@NotEmpty(message="场景必填")
	private List<String> scenes;

}
