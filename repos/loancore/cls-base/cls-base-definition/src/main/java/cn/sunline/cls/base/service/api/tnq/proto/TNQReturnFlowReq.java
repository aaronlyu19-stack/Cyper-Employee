package cn.sunline.cls.base.service.api.tnq.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;



/**
 *  退货流水请求体
 *
 */
@ApiModel(value="退货流水请求体")
@Getter
@Setter
public class TNQReturnFlowReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 退货流水号
	 */
	@ApiModelProperty(value="退货流水号")
	@JsonProperty
	private String refundSerNo;

}
