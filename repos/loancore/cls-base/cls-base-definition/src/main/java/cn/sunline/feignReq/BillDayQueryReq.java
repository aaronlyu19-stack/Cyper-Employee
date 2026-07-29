package cn.sunline.feignReq;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 账单日查询请求体
 * @author gaomeiling
 *
 */
public class BillDayQueryReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户uid
	 */
	@NotBlank(message="客户uid不能为空")
	@JsonProperty
	private String uid;
	

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}


}
