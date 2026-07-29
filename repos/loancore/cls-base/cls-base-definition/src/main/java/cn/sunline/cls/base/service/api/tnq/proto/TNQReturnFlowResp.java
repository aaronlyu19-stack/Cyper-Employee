package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;



/**
 *  退货流水响应体
 *
 */
@ApiModel(value="退货流水响应体")
@Getter
@Setter
public class TNQReturnFlowResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	/**
	 * 退货总金额
	 */
	@ApiModelProperty(value="退货总金额")
	@JsonProperty
	private Integer refundAmt;
	/**
	 * 退货本金
	 */
	@ApiModelProperty(value="退货本金")
	@JsonProperty
	private Integer refundPrin;
	/**
	 * 退货利息
	 */
	@ApiModelProperty(value="退货利息")
	@JsonProperty
	private Integer refundInt;
	/**
	 * 退货担保费
	 */
	@ApiModelProperty(value="退货担保费")
	@JsonProperty
	private Integer refundGuarFee;
	/**
	 * 溢缴款
	 */
	@ApiModelProperty(value="溢缴款")
	@JsonProperty
	private Integer depositBal;

}
