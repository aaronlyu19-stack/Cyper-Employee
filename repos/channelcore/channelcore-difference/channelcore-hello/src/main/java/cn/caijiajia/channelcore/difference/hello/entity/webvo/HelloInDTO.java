package cn.caijiajia.channelcore.difference.hello.entity.webvo;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;
import lombok.experimental.Tolerate;
@Getter
@Setter
@Builder
@AllArgsConstructor
public class HelloInDTO implements Request{
	/** http的路径，接口地址。具体见详细接口。请求数据需要参与签名**/
	@NotBlank(message = "http的路径不能为空")
	private String path ;
	/** 为调用方分配的唯一应用标识 **/
	@NotBlank(message = "合作方唯一标识不能为空")
	private String appid ;
	/** 密钥的RSA加密（使用该密钥对data进行加密) **/
	private String key ;
	/** 业务数据，明文为json字符串。具体说明见详细接口，key有值时为对明文加密后的数据 **/
	private String data ;
	/** 请求数据的签名(签名采取SHA1WithRSA方式) **/
	@NotBlank(message = "sign签名不能为空")
	private String sign ;
	/** 交易请求时间戳 **/
	@NotBlank(message = "请求的唯一标示id")
	private String reqid ;
	/** 秒级时间戳 **/
	@NotNull(message = "请求的唯一标示id")
	private Long timestamp ;	
	@Tolerate
	public HelloInDTO() {
	}
}
