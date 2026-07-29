package cn.caijiajia.channelcore.difference.jingdong.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.facade.AbstractSerializable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class JingdongCommonMsg<T extends AbstractSerializable> extends RestFulRequestBody {
	private static final long serialVersionUID = 3865221224616080945L;
	/** 报文头 **/
	private JingdongCommonHeader commonHeader = new JingdongCommonHeader();
	/** 报文体
	 * 请求对象 {@link cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody}
	 * 响应对象 {@link cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody} **/
	private T commonBody ;
}
