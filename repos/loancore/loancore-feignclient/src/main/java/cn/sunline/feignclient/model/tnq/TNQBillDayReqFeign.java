package cn.sunline.feignclient.model.tnq;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 账单日查询请求体
 * @author gaomeiling
 *
 */
public class TNQBillDayReqFeign extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户uid
	 */
	@NotBlank(message="客户uid不能为空")
	@JsonProperty
	private String uid;
	
	/**
	 * 产品组ID
	 */
	@JsonProperty
	private String productGroupCd;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getProductGroupCd() {
		return productGroupCd;
	}

	public void setProductGroupCd(String productGroupCd) {
		this.productGroupCd = productGroupCd;
	}

}
