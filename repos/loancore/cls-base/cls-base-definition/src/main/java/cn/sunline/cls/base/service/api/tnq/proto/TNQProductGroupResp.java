package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.base.service.api.comm.param.proto.ProductInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 产品组查询返回体
 * @author chenpengyu 13526652680
 * 2017年3月16日 下午5:28:31
 */
@ApiModel("产品组查询响应对象")
public class TNQProductGroupResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 产品组代码
	 */
	@ApiModelProperty("产品组代码")
	@JsonProperty
	private String productGroupCd;
	
	/**
	 * 产品组名称
	 */
	@ApiModelProperty("产品组名称")
	@JsonProperty
	private String productGroupName;

	/**
	 * 产品组描述
	 */
	@ApiModelProperty("产品组描述")
	@JsonProperty
	private String description;
	
	/**
	 * 产品列表
	 */
	@ApiModelProperty("产品列表")
	@JsonProperty
	private List<ProductInfo> productList;

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

	public String getProductGroupName() {
		return productGroupName;
	}

	public void setProductGroupName(String productGroupName) {
		this.productGroupName = productGroupName;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<ProductInfo> getProductList() {
		return productList;
	}

	public void setProductList(List<ProductInfo> productList) {
		this.productList = productList;
	}
	
}
