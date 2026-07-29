package cn.caijiajia.channelcore.difference.zhx.entity.mqdto.notify;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class ZhxCreditResultPushNotifyBody extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;
	/** 渠道（必填） **/
	private String channel;
	private String result;
	private String uid;
	private String lawId;
	private String serial;
	private String fromApp;
	//发送来源
	private String sendSource;
	private ResultDetail resultDetail;
	private Long approvalTime;//授信通过时间戳
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	@Setter
	@Getter
	public static class ResultDetail {

		//拒绝原因
		private String message;

		//等待天数
		private String waitingDays;

		//是否可再次申请
		private String ifReApply;

		/**
		 * ifReApply =1 时必传，ifReApply =0 时 不传
		 * yyMMdd
		 */
		private String reApplyDate;

	}
	
}
