package cn.caijiajia.channelcore.difference.zhx.entity.mqdto;

import javax.validation.constraints.NotBlank;
import cn.caijiajia.channelcore.facade.Request;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ZhxNotifInDto implements Request {
	/** 请求流水号 **/
	@NotBlank(message = "请求流水号不能为空")
	private String requestNo ;
	/** 交易请求时间戳 **/
	@NotBlank(message = "交易请求时间戳不能为空")
	private String requestTime ;
	/** 合作方编码 **/
	@NotBlank(message = "合作方编码不能为空")
	private String partner ;
	/** 对业务数据进行RSA加密 **/
	@NotBlank(message = "业务数据不能为空")
	private String bizContent ;
	
	private String routeNameOrig;
	
}
