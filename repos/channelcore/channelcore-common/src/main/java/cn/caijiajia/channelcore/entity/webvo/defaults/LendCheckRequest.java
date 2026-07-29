package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendCheckRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -5099165539352483485L;

	@NotBlank
    private String uid;

	@NotBlank
	private String channel;
	/**
	 * 外部用户标识
	 */
	private String cuid;
	/**
	 * 绑卡id
	 */
	private String bankCardId;

	/**
	 * 授信申请号
	 */
	private String applyNo;

	private String loanLifeToken;

}
