package cn.caijiajia.channelcore.difference.hello.entity.webvo;

import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;
import lombok.experimental.Tolerate;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class HelloOutDTO implements Response {
	/** 响应码 **/
	@Builder.Default
	private int code = RespHelloSysCode.SUCCESS.getCode();
	/** 响应消息 **/
	@Builder.Default
	private String msg = RespHelloSysCode.SUCCESS.getMsg();
	/** 密钥的RSA加密（使用该密钥对data进行加密) **/
	private String key ;
	/** 交易请求时间, 时间格式 "1523619204809" **/
	private Long timestamp ;
	/** 业务数据 **/
	private Object data ;
	/** 签名 **/
	private String sign ;

	@Tolerate
	public HelloOutDTO() {
	}
}
