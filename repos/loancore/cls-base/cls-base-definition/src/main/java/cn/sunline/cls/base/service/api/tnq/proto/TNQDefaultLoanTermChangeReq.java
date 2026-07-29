package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 *  默认分期期数请求体
 * @author gaomeiling
 *
 */
@ApiModel(value="默认分期期数请求体")
public class TNQDefaultLoanTermChangeReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 用户id
	 */
	@NotBlank(message="用户id不能为空")
	@JsonProperty
	@ApiModelProperty(value="用户id")
	private String uid;
	/**
	 * 默认分期期数
	 */
	@NotBlank(message="默认分期期数不能为空")
	@Pattern(regexp = "^[0-9]*$", message = "必须由数字") 
	@JsonProperty
	@ApiModelProperty(value="默认分期期数")
	private String defaultLoanTerm;
	/**
	 * 产品组类型
	 */
	@ApiModelProperty(value="产品组类型 D|订单制 Z|账单制")
	@JsonProperty
	private ProductGroupType productGroupType;
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public String getDefaultLoanTerm() {
		return defaultLoanTerm;
	}
	public void setDefaultLoanTerm(String defaultLoanTerm) {
		this.defaultLoanTerm = defaultLoanTerm;
	}
	public ProductGroupType getProductGroupType() {
		return productGroupType;
	}
	public void setProductGroupType(ProductGroupType productGroupType) {
		this.productGroupType = productGroupType;
	}
	
	
	
	
}
