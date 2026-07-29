package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.SetupMode;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/*** 
 * 产品查询接口响应体
 * 
 * @author Lisy
 * @date 2017年3月15日
 * @version 1.0 
 */
@ApiModel("产品查询响应对象")
public class TNQProductResp extends RespInfo{

	private static final long serialVersionUID = 1L;
	
	/**
	 *产品代码
	*/
	@ApiModelProperty("产品代码")
	@JsonProperty
	protected String productCd;
	/**
	 *产品名称
	*/
	@ApiModelProperty("产品名称")
	@JsonProperty
	protected String productName;
	/**
	 *产品描述
	*/
	@ApiModelProperty("产品描述")
	@JsonProperty
	protected String description;
	/**
	 * 是否启用
	 */
	@ApiModelProperty("是否启用 Y|是 N|否")
	@JsonProperty
	protected Indicator productStatus;
	/**
	 * 开户模式
	 */
	@ApiModelProperty("开户模式 C|仅开户 L|开户放款")
	@JsonProperty
	protected SetupMode setupMode;
	
	/**
	 * 产品组代码
	 */
	@ApiModelProperty("产品组代码")
	@JsonProperty
	protected String productGroupCd;
	
	/**
	 *收取费用列表
	*/
	@ApiModelProperty("收取费用列表码")
	@JsonProperty
	protected List<String> feeList;
	/**
	 *支持服务列表
	*/
	@ApiModelProperty("支持服务列表")
	@JsonProperty
	protected List<String> supportServList;
	/**
	 *子产品列表
	*/
	@ApiModelProperty("子产品列表")
	@JsonProperty
	protected List<TNQProductRespSubProduct> productSubList;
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


	public SetupMode getSetupMode() {
		return setupMode;
	}

	public void setSetupMode(SetupMode setupMode) {
		this.setupMode = setupMode;}
	public List<String> getFeeList() {
		return feeList;
	}
	public void setFeeList(List<String> feeList) {
		this.feeList = feeList;
	}
	public List<String> getSupportServList() {
		return supportServList;
	}
	public void setSupportServList(List<String> supportServList) {
		this.supportServList = supportServList;
	}
	public List<TNQProductRespSubProduct> getProductSubList() {
		return productSubList;
	}
	public void setProductSubList(List<TNQProductRespSubProduct> productSubList) {
		this.productSubList = productSubList;
	}
	public Indicator getProductStatus() {
		return productStatus;
	}
	public void setProductStatus(Indicator productStatus) {
		this.productStatus = productStatus;
	}
	public String getProductGroupCd() {
		return productGroupCd;
	}
	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

}
