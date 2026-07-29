package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
@NoArgsConstructor
public class TcfqLendTrialRequest extends RestFulRequestBody{
	private static final long serialVersionUID = 2205855274565996161L;
	/** 合作方用户ID **/
	@NotBlank(message="合作方用户ID必填")
	private String userId ;
	/** 请求流水号 **/
	@NotBlank(message="请求流水号必填")
	private String requestNo ;
	/** 产品ID **/
	private String productId ;
	/** 用户选择的金额（分） **/
	@Min(value = 0 , message="借款金额不正确")
	private Integer amount ;
	/** 用户选择的期数 **/
	@Min(value = 0 , message="借款期数不正确")
	private Integer stage ;
	/** 期限单位 （1:天/2:月） **/
	private Integer termUnit ;
}
