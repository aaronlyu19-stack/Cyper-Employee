package cn.caijiajia.channelcore.difference.liantong.entity.webvo.lend;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import com.alibaba.fastjson.JSONObject;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongLendSubmitRequest extends RestFulRequestBody{
	private static final long serialVersionUID = -1398512710327988033L;
	/** 沃支付借款订单编号幂等 **/
	@NotBlank(message = "‘沃支付借款订单编号’必填")
	private String loanNo ;
	/** 授信流水号 **/
	@NotBlank(message = "‘授信流水号’必填")
	private String creditNo ;
	/** 手机号 **/
	@NotBlank(message = "‘手机号’必填")
	private String mobile ;
	/** 分期期数 **/
	@NotBlank(message = "‘分期期数’必填")
	private String totalInstallmentNo ;
	/** 借款金额 **/
	@NotBlank(message = "‘借款金额’必填")
	@Min(value = 500 , message = "借款金额最低500元")
	private String loanAmount ;
	/** 借款时间 **/
	@NotBlank(message = "‘借款时间’必填")
	private String loanDate ;
	/** 还款方式 **/
	@NotBlank(message = "‘还款方式’必填")
	private String repayWay ;
	/** 资金方编码 **/
	@NotBlank(message = "‘资金方编码’必填")
	private String fundCode ;
	/** 借款用途 **/
	@NotBlank(message = "‘借款用途’必填")
	private String loanPurpose ;
	/** 放款银行卡信息 **/
	@NotNull(message = "‘放款银行卡信息’必填")
	private LiantongDebitCardInfo debitCardInfo ;
	/** 平台征信数据 Json格式,见附录 **/
	private JSONObject otherCreditInfo ;
	/** 渠道编码 **/
	private String channel;
	/** 券ID **/
	private String vouchersId;
	/** 人脸识别照片 **/
	private String faceReconImage;
	/** 人脸识别分数 **/
	private String faceReconNo;
	/** 借款补全信息流水号 **/
	private String inforCompleteNo;
	
	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class LiantongDebitCardInfo { 
		/** 银行编码 **/
		@NotBlank(message = "‘银行编码’必填")
		private String bankCode ;
		/** 银行户名 **/
		@NotBlank(message = "‘银行户名’必填")
		private String bankName ;
		/** 银行卡号 **/
		@NotBlank(message = "‘银行卡号’必填")
		private String bankCard ;
		/** 银行预留手机号 **/
		@NotBlank(message = "‘银行预留手机号’必填")
		private String bankMobile ;
		/** 短信验证码 **/
		private String verifyCode ;
		/** 短验业务码 **/
		private String verifyBizNo ;
	}

}
