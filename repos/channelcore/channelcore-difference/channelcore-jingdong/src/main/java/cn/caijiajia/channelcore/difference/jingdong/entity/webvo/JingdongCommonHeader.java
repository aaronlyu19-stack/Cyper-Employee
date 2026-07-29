package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongCommonHeader extends RestFulRequestBody {
	private static final long serialVersionUID = -4620300810567562747L;
	/** 唯一流水号 （全局唯一,不参与业务逻辑） **/
	private String serialNo ;
	/** 发送时间 （yyyyMMddHHmmss） **/
	private String sendTime ;
	/** 资产编号 **/
	@Builder.Default
	private String lenderId = "CRPLV2_HUANBEI";
	/** 接口编号 **/
	private String interfaceId ;
}
