package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

@Getter
@Setter
@ToString
@Accessors(chain = true)
public class TeLendResultMessage {
	/**
     * 用户id
     */
	private String uid;
	/**
     * 借款提交流水号
     */
	private String bizSerial;
	/**
     * 订单号
     */
	private String orderNo;
	/**
     * 订单状态，lent:放款成功、rejected:风控拒绝、lendFailed:放款失败、lending:放款中、auditing:风控审核中
     */
	private String applyStatus;
	/**
     * 申请来源:app,h5,外呼等
     */
	private String source;
}
