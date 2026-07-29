/**
 * 
 */
package cn.sunline.cls.own.service.api.tnr.proto;

import java.util.List;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;

/**
 * @author niuxiwei
 * @version 1.0
 */
public class TNRRiskPriceReq extends ReqInfo {

	private static final long serialVersionUID = -5862000603295391835L;
	
	/**
	 * UID
	 */
	@NotNull(message="UID不能为空")
	@JsonProperty
	private String uId;
	
	/**
	 * 客户编号
	 */
	@NotNull(message="UID不能为空")
	@JsonProperty
    private String custId;
	
	/**
	 * 产品集合
	 */
	@JsonProperty
    private List<ProductCdList> productCdList;
	
	/**
	 * 风险等级
	 */
	@NotNull(message="风险等级不能为空")
	@JsonProperty
    private String userLevel;
    public void setUId(String uId) {
         this.uId = uId;
     }
     public String getUId() {
         return uId;
     }

    public void setCustId(String custId) {
         this.custId = custId;
     }
     public String getCustId() {
         return custId;
     }

    public void setProductCdList(List<ProductCdList> productCdList) {
         this.productCdList = productCdList;
     }
     public List<ProductCdList> getProductCdList() {
         return productCdList;
     }

    public void setUserLevel(String userLevel) {
         this.userLevel = userLevel;
     }
     public String getUserLevel() {
         return userLevel;
     }

}
