package cn.sunline.cls.base.service.api.comm.param.proto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 产品描述
 * 产品组查询接口使用
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午5:35:45
 */
@ApiModel("产品描述请求对象")
public class ProductInfo implements Serializable {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 产品代码
	 */
	@ApiModelProperty("产品代码")
	@JsonProperty
	private String productCd;
	
	/**
	 * 产品名称
	 */
	@ApiModelProperty("产品名称")
	@JsonProperty
	private String productName;

	/**
	 * 产品描述
	 */
	@ApiModelProperty("产品描述")
	@JsonProperty
	private String description;

	public String getProductCd() {
		return productCd;
	}

	public void setProductCd(String productCd) {
		this.productCd = productCd;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
}
