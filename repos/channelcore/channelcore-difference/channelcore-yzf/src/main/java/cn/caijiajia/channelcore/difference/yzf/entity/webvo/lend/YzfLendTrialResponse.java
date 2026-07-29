package cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class YzfLendTrialResponse extends cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody{
	private static final long serialVersionUID = 239976103071948677L;
	/** 合作方用户ID **/
    private String userId;
    /** 请求流水号 **/
    private String requestNo;
    /** 实际到账金额（分） **/
    private Integer actualAmount;
    /** 总还款金额（分） **/
    private Integer repayAmount;
    /** 还款组成描述 **/
    private String remark;
    /** 利率说明 **/
    private String rateDesc;
    /** 可用额度 **/
    private Integer availableAmount;
    /** 年化利率 35.99 **/
    private Float annulFeeRate;
    /** 还款计划 **/
    private List<YzfLendTrialPlanSubClass> repayPlans;
    /** 资方所在区域 **/
    private List<String> bankAreas;
	/**
	 * 支持资方
	 */
	private List<String> banks;

    @Builder(builderMethodName = "yzfLendTrialResponseBuilder")
	public YzfLendTrialResponse(String userId, String requestNo, Integer actualAmount, Integer repayAmount,
			String remark, String rateDesc, Integer availableAmount, Float annulFeeRate,
			List<YzfLendTrialPlanSubClass> repayPlans , List<String> bankAreas , String result , String reasonCode ,
								String reasonMsg,List<String> banks) {
		super(result,reasonCode,reasonMsg);
		this.userId = userId;
		this.requestNo = requestNo;
		this.actualAmount = actualAmount;
		this.repayAmount = repayAmount;
		this.remark = remark;
		this.rateDesc = rateDesc;
		this.availableAmount = availableAmount;
		this.annulFeeRate = annulFeeRate;
		this.repayPlans = repayPlans;
		this.bankAreas = bankAreas;
		this.banks = banks;
	}
    
    @Getter
    @Setter
    @Builder(builderMethodName = "yzfLendTrialPlanSubClassBuilder")
	public static class YzfLendTrialPlanSubClass {
		/** 期数 **/
		private Integer periodNo;
		/** 还款日 **/
	    private Long dueTime;
	    /** 当前还款总金额 **/
	    private Integer amount;
	    /** 本金 **/
	    private Integer principal;
	    /** 利息 **/
	    private Integer fee;
	    /** 担保费 **/
	    private Integer warrantyFee;
	}

}
