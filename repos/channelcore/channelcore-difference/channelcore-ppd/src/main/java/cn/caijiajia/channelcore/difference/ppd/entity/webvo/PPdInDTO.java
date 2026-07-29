package cn.caijiajia.channelcore.difference.ppd.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Tolerate;

import javax.validation.constraints.NotBlank;
@Data
public class PPdInDTO implements Request{
	/** API请求的签名 **/
	@NotBlank(message = "sign签名不能为空")
	private String sign ;
	/** 请求的业务数据 **/
	@NotBlank(message = "业务数据不能为空")
	private String biz_data ;
	
	@Tolerate
	public PPdInDTO() {
	}
	
	@Builder
	public PPdInDTO(@NotBlank(message = "sign签名不能为空") String sign, @NotBlank(message = "业务数据不能为空") String biz_data) {
		super();
		this.sign = sign;
		this.biz_data = biz_data;
	} ;
	
	
}
