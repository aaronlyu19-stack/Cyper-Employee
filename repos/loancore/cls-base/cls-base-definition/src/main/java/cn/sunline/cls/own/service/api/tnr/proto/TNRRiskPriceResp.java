/**
 * 
 */
package cn.sunline.cls.own.service.api.tnr.proto;

import java.util.List;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;

/**
 * @author niuxiwei
 * @version 1.0
 */
public class TNRRiskPriceResp extends RespInfo {

	private static final long serialVersionUID = 7864973060029950288L;
	
	/**
	 * UID
	 */
	@NotBlank(message = "UID不能为空")
	@JsonProperty
	private String uId;
	
	/**
	 * 客户编号
	 */
	@NotBlank(message = "客户编号不能为空")
	@JsonProperty
    private String custId;
	
	/**
	 * 风险等级
	 */
	@NotBlank(message = "风险等级不能为空")
	@JsonProperty
    private String userLevel;
	
	/**
	 * 客户风险定价列表
	 */
	@JsonProperty
    private List<RiskPriceList> riskPriceList;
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

    public void setUserLevel(String userLevel) {
         this.userLevel = userLevel;
     }
     public String getUserLevel() {
         return userLevel;
     }

    public void setRiskPriceList(List<RiskPriceList> riskPriceList) {
         this.riskPriceList = riskPriceList;
     }
     public List<RiskPriceList> getRiskPriceList() {
         return riskPriceList;
     }
	
}
