package cn.caijiajia.channelcore.difference.zhx.entity.webvo.card;

import javax.validation.constraints.NotNull;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhxBindCardAccessRequest extends RestFulRequestBody {
	private static final long serialVersionUID = 1L;
	/** 银行卡号 **/
	@NotNull
	private String bankCardNo;
	/** 融担用户ID **/
	@NotNull
	private String userId;
	/** 三方借据号（还款场景必传） **/
	private String thirdOrderNo;
	/** 借款金额（借款场景必传） **/
	private Integer amount;
	/** 借款期数（借款场景必传） **/
	private Integer stage;
	
	public String getBankCardNo() {
		return bankCardNo;
	}
	public void setBankCardNo(String bankCardNo) {
		this.bankCardNo = bankCardNo;
	}
	public String getThirdOrderNo() {
		return thirdOrderNo;
	}
	public void setThirdOrderNo(String thirdOrderNo) {
		this.thirdOrderNo = thirdOrderNo;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}
	public Integer getAmount() {
		return amount;
	}
	public void setAmount(Integer amount) {
		this.amount = amount;
	}
	public Integer getStage() {
		return stage;
	}
	public void setStage(Integer stage) {
		this.stage = stage;
	}
}
