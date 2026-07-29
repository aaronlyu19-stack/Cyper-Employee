package cn.sunline.feignclient.model.tnq;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 *  默认分期期数请求体
 * @author gaomeiling
 *
 */
public class TNQDefaultLoanTermReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 用户id
	 */
	@NotBlank(message="用户id不能为空")
	@JsonProperty
	private String uid;
	/**
	 * 产品组类型
	 */
	@JsonProperty
	private ProductGroupType productGroupType;
	public String getUid() {
		return uid;
	}
	public void setUid(String uid) {
		this.uid = uid;
	}
	public ProductGroupType getProductGroupType() {
		return productGroupType;
	}
	public void setProductGroupType(ProductGroupType productGroupType) {
		this.productGroupType = productGroupType;
	}
	
	
	
}
