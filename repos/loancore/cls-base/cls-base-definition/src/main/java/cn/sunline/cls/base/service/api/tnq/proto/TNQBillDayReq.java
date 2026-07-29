package cn.sunline.cls.base.service.api.tnq.proto;

import javax.validation.constraints.NotBlank;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 账单日查询请求体
 * @author gaomeiling
 *
 */
@ApiModel("账单日查询请求对象")
public class TNQBillDayReq extends LockReqInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户uid
	 */
	@ApiModelProperty(value = "客户uid")
	@NotBlank(message="客户uid不能为空")
	@JsonProperty
	private String uid;
	
	/**
	 * 产品组ID
	 */
	@ApiModelProperty(value = "产品组ID")
	@JsonProperty
	private String productGroupCd;

	/**
	 * 是否更新loanAccount标识
	 * 外部调用勿传
	 */
	@ApiModelProperty(value = "是否更新标识,外部调用勿传")
	@JsonProperty
	private boolean updateFlag;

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

	public boolean isUpdateFlag() {
		return updateFlag;
	}

	public void setUpdateFlag(boolean updateFlag) {
		this.updateFlag = updateFlag;
	}
}
