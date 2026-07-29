package cn.caijiajia.channelcore.difference.jingdong.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongBankCardInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JingdongLendSubmitRequest extends JingdongRequestBody {
	private static final long serialVersionUID = -1398512710327988033L;
	private String userId;
	@NotBlank(message = "‘申请单号’必填")
	private String applyNo;
	@NotBlank(message = "‘提现单号’必填")
	private String paymentNo;
	@NotBlank(message = "‘提现时间’必填")
	private String paymentTime;
	@NotBlank(message = "‘产品id’必填")
	private String productId;
	@NotNull(message = "‘提现金额’必填")
	private Integer paymentAmount;
	@NotBlank(message = "‘贷款期数’必填")
	private String loanPeriod;
	@NotBlank(message = "‘还款方式’必填")
	private String repaymentMethod;
	@NotBlank(message = "‘回调地址’必填")
	private String notifyUrl;
	@NotBlank(message = "‘贷款用途’必填")
	private String cashUseWay;
	@NotNull(message = "‘银行卡信息’必填")
	@Valid
	private JingdongBankCardInfo bankCardInfo;
	private Object realLenderInfo;
	/**
	 * ocr解析的结果
	 */
	private OcrInfo ocrInfo;

	// @Valid
	private UserInfo userInfo;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class UserInfo {

		/**
		 * 用户ID
		 */
		private String userId;

		/**
		 * 用户姓名不
		 */
		private String username;

		private String certNo;

		/** 用户证件类型*/
		private String certType;

		/** 国籍*/
		private String nationality;

		/** 联系电话*/
		private String userTel;

		/** 常用居住地 址-省*/
		// @NotBlank(message = "常用居住地址-省不为空")
		private String homeAddressProvince;

		/** 常用居住地 址-市*/
		// @NotBlank(message = "常用居住地址-市不为空")
		private String homeAddressCity;

		/** 常用居住地 址-区*/
		// @NotBlank(message = "常用居住地址-区不为空")
		private String homeAddressArea;

		/** 常用居住地-县*/
		private String homeAddressCountry;

		/** 常用居住地 址-详细 省市区县汇总地址*/
		// @NotBlank(message = "常用居住地址不为空")
		private String homeAddressDetail;

		/** 单位名称*/
		// @NotBlank(message = "公司名称不为空")
		private String unitName;

		/** 单位电话*/
		private String unitTel;

		/** 学历
		 *
		 * MIDDLESCHOOL
		 * 初中
		 *
		 * HIGHSCHOOL
		 * 高中/中专
		 *
		 * JUNIORCOLLEGE
		 * 大专
		 * UNDERGRADUATE
		 * 本科
		 * MASTER
		 * 硕士
		 * DOCTOR
		 * 博士及以上
		 * OTHERS
		 * 其他
		 * */
		// @NotBlank(message = "学历不为空")
		private String education;

		/** 婚姻状况
		 * UNMARRIED
		 * 未婚
		 *
		 * MARRIED
		 * 已婚
		 *
		 * MARRIED_CHILD
		 * 已婚有子女
		 * MARRIED_NO_CHILD
		 * 已婚无子女
		 * DIVORCE
		 * 离婚
		 * WIDOWED
		 * 丧偶
		 * */
		// @NotBlank(message = "婚姻不为空")
		private String marriage;

		/** 职业*/
		// @NotBlank(message = "职业不为空")
		private String profession;

		/** 紧急联系人*/
		private List<EmergInfo> emergList;

	}

	/**
	 * ocr解析的结果
	 **/
	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class OcrInfo {
		/**
		 * 姓名
		 */
		private String name;
		/**
		 * 性别
		 */
		private String sex;

		/**
		 * 民族
		 */
		private String ethnicGroups;

		/**
		 * 住址
		 */
		private String address;

		/**
		 * 证件号
		 */
		private String idNumber;

		/**
		 * 有效期
		 */
		private String validDate;

		/**
		 * 签发地
		 */
		private String signPlace;

	}

	/**
	 * 紧急联系人信息
	 **/
	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class EmergInfo {
		@NotBlank(message = "‘姓名’不能为空")
		private String emergName;


		/**
		 *
		 * PARENT
		 *  父母
		 *
		 * SPOUSE
		 *  配偶
		 *
		 * CHILDREN
		 * 子女
		 *
		 * KINSMAN
		 * 亲戚
		 *
		 *
		 * CLASSMATE
		 * 同学
		 *
		 * COLLEAGUE
		 * 同事
		 * FRIEND
		 * 朋友
		 * */
		@NotBlank(message = "‘关系’不能为空")
		private String emergRelation ;

		@NotBlank(message = "‘电话号码’不能为空")
		private String emergTel;

	}
}
