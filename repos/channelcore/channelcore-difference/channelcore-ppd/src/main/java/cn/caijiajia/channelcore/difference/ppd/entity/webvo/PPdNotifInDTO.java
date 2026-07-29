package cn.caijiajia.channelcore.difference.ppd.entity.webvo;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Tolerate;

import javax.validation.constraints.NotBlank;
import java.util.Optional;

@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PPdNotifInDTO extends PPdInDTO{
	/** 要请求的API方法名称 **/
	private String method ;
	/** 支持RSA **/
	private String sign_type = "RSA";
	/** biz_data加密方式（0不加密，1加密：采用DES加密算法） **/
	private String biz_enc = "1" ;
	/** RSA加密后的密钥（biz_enc为1时为必传） **/
	private String des_key ;
	/** 分配给应用的唯一标识 **/
	private String app_id ;
	/** API协议版本，默认值：1.0 **/
	private String version = "1.0" ;
	/** 响应格式。仅支持json **/
	private String format = "json" ;
	/** 10位时间戳，精确到秒 **/
	private String timestamp ;
	/** 回调url **/
	private String return_url ;
	
	@Tolerate
	public PPdNotifInDTO() {
	}
	
	@Builder( builderMethodName = "builderPPdNotifInDTO")
	public PPdNotifInDTO(@NotBlank(message = "sign签名不能为空") String sign, @NotBlank(message = "业务数据不能为空") String biz_data,
			String method, String sign_type, String biz_enc, String des_key, String app_id, String version,
			String format, String timestamp, String return_url) {
		super(sign, biz_data);
		this.method = method;
		this.sign_type = Optional.ofNullable(sign_type).orElse(this.sign_type);
		this.biz_enc = Optional.ofNullable(biz_enc).orElse(this.biz_enc);
		this.des_key = des_key;
		this.app_id = app_id;
		this.version = Optional.ofNullable(version).orElse(this.version);
		this.format = Optional.ofNullable(format).orElse(this.format);
		this.timestamp = timestamp;
		this.return_url = return_url;
	}
	
	
	
}
