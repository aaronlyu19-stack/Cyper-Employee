package cn.caijiajia.channelcore.difference.didi.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiLendSubmitRequest extends RestFulRequestBody{
	private static final long serialVersionUID = -2398512710327988033L;
	/** 授信ID **/
	@NotBlank(message = "授信ID必填")
	private String applicationId ;
	/** 贷款ID **/
	@NotBlank(message = "贷款ID必填")
	private String loanOrderId ;
	/** 贷款金额，单位分 **/
	@NotNull(message = "贷款金额必填")
	private Integer loanAmount ;
	/** 贷款总期数 **/
	@NotNull(message = "‘贷款总期数’必填")
	private Integer totalInstallment ;
	/** 计息方式：1 等额本金；2 等额本息；3 先息后本 **/
	@NotNull(message = "‘计息方式’必填")
	private Integer interestType ;
	/** 贷款利率/天：整数存储，放大100万倍，例如天利息万分子3，则是300 **/
//	@NotBlank(message = "‘贷款利率’必填")
	private Integer loanRating ;
	/** 罚息费率/天：整数存储，放大100万倍，例如天利息万分子6，则是600 **/
//	@NotBlank(message = "‘罚息费率’必填")
	private Integer penaltyInterestRate ;
	/** 用户姓名 **/
	@NotBlank(message = "‘用户姓名’必填")
	private String name ;
	/** 用户身份证信息 **/
	@NotBlank(message = "‘用户身份证信息’必填")
	private String idNo ;
	/** 银行卡号 **/
	@NotNull(message = "‘银行卡号’必填")
	private String bankCardNo ;
	/** 银行预留手机号 **/
	@NotNull(message = "‘银行预留手机号’必填")
	private String mobile ;

	/** 借款用途
	 *
	 * 1：日常消费、2：汽车加油、3：修车保养、
	 * 4：购买汽车、5：医疗支出、6：教育深造、
	 * 7：房屋装修、8：旅游出行、9：其他消费。默认日常消费
	 *
	 * **/
	@NotNull(message = "‘借款用途’必填")
	private String loanUsage;

	/** 补充信息JSON 格式
	 *
	 * city：申请人城市，包含省、市、区
	 * address：申请人地址
	 * maritalStatus：婚姻状况（非必填）
	 * 10：未婚、20：已婚、30：丧偶、40：离婚
	 * jobType：职业
	 * 0:机关、党群组织、企事业单位负责人、1:专业技术人员、2:办事人员和有关人员、3:商业、服务业人员、4:农林牧渔水利业生产人员、X：军人、Y：其他从业人员
	 * monthIncome: 月收入，1,(3000以及以下);2,(3001-5000);3,(5001-8000);4,(8001-10000);5,(10001-15000);6,(15001-20000);7,(20000以上)
	 * education：学历,1:初中及以下，2:高中，3:本科，4:硕士及以上
	 * companyName: 公司名称
	 * companyAddress:公司地址
	 * companyMobile:公司电话
	 * contactInfoList：联系人列表
	 * ---name: 联系人名字
	 * ---mobile: 联系人电话
	 * ---relation: 联系人关系，1：父母、2：配偶、3：子女、4：兄弟姐妹
	 * **/
//	@NotNull(message = "‘补充信息’必填")
	private String withdrawContactInfo;
	/** 还款日,滴滴侧计算生成还款日,用于资方生成还款计划 **/
	private String repayDay;
	/** 风控特征字段，map格式。如果有，这里只负责透传信息，具体看风控文档的描述 **/
	private Map didiRcFeature;
	/** 接收异步通知回调的地址 **/
	private String notifyUrl;

	/** 活体图片地址，如图片从sftp读取无需关注，过渡字段 **/
	private Map livingImageUrl;

	/** /data/业务码/我司机构码/return/日期/
	 sftp路径，滴水贷业务码是2001，贷超业务码是2018，机构码我司给资方分配的 **/
	private String sftpDir;

	/** 试算还款计划列表（标识为斜线的为该List中详细参数) **/
	private List<RepayPlan> repayPlanList;



	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class RepayPlan {
		/** 期数 **/
		private Integer loanNumber ;

		/** 借款信息：包括失败原因 **/
		private String repayPlanBeginDate ;

		/** 计划还款日期 格式yyyy-MM-dd **/
		private String repayPlanEndDate ;

		/** 金额汇总信息 **/
		private DidiLendTrialResponse.AmountInfo loanAmountInfo ;

		/**借款剩余本金，单位分 **/
		private Integer residualPrincipal ;

	}


	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class WithdrawContactInfo {
		/** 申请人城市，包含省、市、区 **/
		private String city ;

		/** 申请人地址**/
		private String address ;

		/** 婚姻状况   10：未婚、20：已婚、30：丧偶、40：离婚 **/
		private String maritalStatus ;

		/** 职业  0:机关、党群组织、企事业单位负责人、1:专业技术人员、2:办事人员和有关人员、
		 * 3:商业、服务业人员、4:农林牧渔水利业生产人员、X：军人、Y：其他从业人员**/
		private String jobType ;

		/** 月收入，1,(3000以及以下);2,(3001-5000);3,(5001-8000);4,(8001-10000);5,(10001-15000);6,(15001-20000);7,(20000以上) **/
		private Integer monthIncome ;

		/**学历,1:初中及以下，2:高中，3:本科，4:硕士及以上 **/
		private Integer education ;

		/**公司名称 **/
		private String companyName ;

		/**公司地址 **/
		private String companyAddress ;

		/**公司电话 **/
		private String companyMobile ;

		/**联系人列表 **/
		private List<ContactInfo> contactInfoList ;
	}

	@Getter
	@Setter
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ContactInfo {
		/**联系人名字 **/
		private String name ;

		/**联系人电话 **/
		private String mobile ;

		/** 联系人关系，1：父母、2：配偶、3：子女、4：兄弟姐妹 **/
		private String relation ;

	}


}
