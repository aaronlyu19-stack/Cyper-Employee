package cn.caijiajia.channelcore.difference.yzf.entity.webvo.lend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class YzfLendQueryResponse extends cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody {
	private static final long serialVersionUID = -9094490702401174669L;
	/** 合作方用户ID **/
	private String userId;
	/** 第三方订单号 **/
	private String thirdOrderNo;
	/** 资金方名称 **/
	private String assetBank;

	private Integer amount;

	private Float annulFeeRate;

	/** 订单变更时间 **/
	private Long resultTime;
	
	@Builder(builderMethodName="yzfLendQueryResponseBuilder")
	public YzfLendQueryResponse(String userId, String thirdOrderNo, String assetBank, Long resultTime, Integer amount,Float annulFeeRate,
			String result , String reasonCode , String reasonMsg) {
		super(result,reasonCode,reasonMsg);
		this.userId = userId;
		this.thirdOrderNo = thirdOrderNo;
		this.assetBank = assetBank;
		this.resultTime = resultTime;
		this.amount=amount;
		this.annulFeeRate=annulFeeRate;
	} ;
	
	public YzfLendQueryResponse() {
		super();
	} ;
}
