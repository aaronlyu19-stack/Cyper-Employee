package cn.caijiajia.channelcore.difference.eleme.entity.webvo.login;

import javax.validation.constraints.NotBlank;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ElemeLoginRequest extends RestFulRequestBody {
	private static final long serialVersionUID = -6541301970333936093L;
	/** 场景方用户标识 **/
	@NotBlank(message="uid必填")
	private String uid ;
	/** 签名类型 **/
	@NotBlank(message="签名类型必填")
	private String signType ;
	/** 签名 **/
	@NotBlank(message="签名必填")
	private String sign ;
	/** 时间戳 **/
	@NotBlank(message="时间戳必填")
	private String timeStamp;
	/** 随机秘钥 **/
	@NotBlank(message="随机秘钥必填")
	private String secretKey;

	private String requestId;
}