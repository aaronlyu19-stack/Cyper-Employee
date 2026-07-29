package cn.caijiajia.channelcore.difference.zhx.entity.mqdto.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ZhxLendResultPushNotifyBody extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;
	/** 融担前置UID（必填） **/
	private String userid;
	/** 渠道（必填） **/
	private String channel;

	//订单号
	private String thirdOrderNo;
	// 资方借款流水号
	private String fundsOrderNo;

	//借款状态
	private LendOrderStatusEnum lendStatus;

	//贷中风险审核状态
	private String auditStatus;

	//借款时间
	private Date lendTime;

	private String message;


}
