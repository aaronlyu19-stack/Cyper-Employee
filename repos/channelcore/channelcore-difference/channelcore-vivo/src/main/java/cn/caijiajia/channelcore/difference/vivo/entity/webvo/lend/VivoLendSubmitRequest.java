package cn.caijiajia.channelcore.difference.vivo.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoLendSubmitRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 8144805795854496966L;
	/** 用户ID **/
	@NotBlank(message="用户ID必填")
	private String openId;
	/** 用户授信申请案件编号 **/
	@NotBlank(message="用户授信申请案件编号必填")
	private String creditRefNo;
	/** vivo借款（交易）流水号 **/
	@NotBlank(message="用户授信申请案件编号必填")
	private String transRefNo;
	/** 借款金额 **/
	@JSONField(deserializeUsing = MoneyParser.class)
	@NotNull(message="借款金额必填")
	private Integer transAmt;
	/** 分期数 **/
	@NotNull(message="分期数必填")
	private Integer installTotalCnt;
	/** 还款方式 **/
	private String repaymentMethod;
	/** 贷款用途 **/
	@NotBlank(message="贷款用途必填")
	private String loanUse;
	/** 银行卡信息 **/
	@NotNull(message="银行卡信息必填")
	private LendBankCardInfo bankCardInfo;
	/** 是否设置为默认银行卡 **/
	private String ifSetDefaultBankCard;
	/** 提现请求时间 **/
	private String loanApplyTime;
	/** 拓展信息 **/
	private ExtendInfo extendInfo;
	/**
	 * 优惠券编码
	 **/
	private String couponNo;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ExtendInfo {
		@JSONField(name="hive_imei_vblue_score")
		private String hiveImeiVblueScore;

		@JSONField(name="hive_imei_vblue_score_map")
		private String hiveImeiVblueScoreMap;

		private String userName;

		private String idNo;

		private String contactName;

		private String contactMobile;

		private String contactRelationship;

		private String emergencyContactName;

		private String emergencyContactPhone;

		private String emergencyRelationship;

		private String industryType;

		private String degree;

		private String marryStatus;

		private AddressInfo homeAddress;

		private AddressInfo dwellingPlace;

		private String dateOfBirth;

		private String validThroughStart;

		private String validThrough;

		private String nation;

		private String authority;

		private LoanAreaInfo loanAreaInfo;

	}

	/**
	 * 地址信息 AddressInfo
	 **/
	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class AddressInfo {

		@NotBlank(message = "省不能为空")
		private String province;

		@NotBlank(message = "市不能为空")
		private String city;

		@NotBlank(message = "区不能为空")
		private String district;

		private String detailedAddress;

	}

	/**
	 * 借款地域信息 AddressInfo
	 **/
	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class LoanAreaInfo {

		private String province;

		private String city;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class LendBankCardInfo {
		/**
		 * 银行机构编号
		 **/
		@NotBlank(message = "银行机构编号必填")
		private String bankCode;
		/**
		 * 银行手机号
		 **/
		@NotBlank(message = "银行手机号必填")
		private String mobilePhoneNo;
		/**
		 * 银行名称
		 **/
		@NotBlank(message = "银行名称必填")
		private String bankName;
		/**
		 * 卡号
		 **/
		@NotBlank(message = "卡号必填")
		private String cardNo;
		/**
		 * 是否为默认使用卡
		 **/
		private Boolean isDefaultCard;
		/**
		 * 姓名
		 **/
		@NotBlank(message = "姓名必填")
		private String userName;
		/**
		 * 银行卡id
		 **/
		@NotBlank(message = "银行卡id必填")
		private String bankCardId;
	}


}
