package cn.sunline.cls.own.service.api.tnt.proto;

import java.util.List;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 账单查询请求体
 * 
 * @author gaomeiling
 */
@ApiModel(value="账单查询请求体")
public class TNTStmtQueryReq extends ReqInfo {
	private static final long serialVersionUID = 8533808270983990372L;

	/**
	 * 合同号
	 */
	@ApiModelProperty(value="合同号")
	@NotBlank(message="合同号不能为空")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 还款状态
	 */
	@JsonProperty
	@ApiModelProperty(value="还款状态")
	private String repayStatus;
	
	/**
	 * 账期ID集合
	 */
	@JsonProperty
	@ApiModelProperty(value="账期ID集合")
	private List<String> stmtNoList;

	/**
	 * 是否查询归档分期
	 */
	@JsonProperty
	@ApiModelProperty(value="是否查询归档分期")
	private Boolean queryArch;


	public List<String> getStmtNoList() {
		return stmtNoList;
	}

	public void setStmtNoList(List<String> stmtNoList) {
		this.stmtNoList = stmtNoList;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getRepayStatus() {
		return repayStatus;
	}

	public void setRepayStatus(String repayStatus) {
		this.repayStatus = repayStatus;
	}

	public Boolean getQueryArch() {
		return queryArch;
	}

	public void setQueryArch(Boolean queryArch) {
		this.queryArch = queryArch;
	}
}
