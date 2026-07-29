package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.NotBlank;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 产品组查询接口请求体
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午5:14:05
 */
@ApiModel("产品组查询请求对象")
public class TNQProductGroupReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 产品组代码
	 */
	@ApiModelProperty("产品组代码")
	@NotBlank(message="产品组代码不能为空")
	@JsonProperty
	private String productGroupCd;

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}
	
}
