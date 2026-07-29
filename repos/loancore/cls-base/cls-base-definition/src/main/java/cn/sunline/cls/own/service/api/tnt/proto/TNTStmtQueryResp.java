package cn.sunline.cls.own.service.api.tnt.proto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.cls.own.service.api.tnt.proto.stmt.StmtList;
import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
/**
 * 账单查询响应体
 * 
 * @author gaomeiling
 */
@ApiModel(value="账单查询响应体")
public class TNTStmtQueryResp extends RespInfo{

	private static final long serialVersionUID = 1L;
	/**
	 * 客户UID
	 */
	@ApiModelProperty(value="客户UID")
	@JsonProperty
	private String uid;
	
	/**
	 * 在途金额
	 */
	@ApiModelProperty(value="在途金额")
	@JsonProperty
	private BigDecimal payingAmt;
	
	/**
	 * 合同号
	 */
	@ApiModelProperty(value="合同号")
	@JsonProperty
	private String contrNo;
	
	/**
	 * 账期集合
	 */
	@ApiModelProperty(value="账期集合")
	@JsonProperty
	private List<StmtList> stmtList;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public BigDecimal getPayingAmt() {
		return payingAmt;
	}

	public void setPayingAmt(BigDecimal payingAmt) {
		this.payingAmt = payingAmt;
	}

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public List<StmtList> getStmtList() {
		return stmtList;
	}

	public void setStmtList(List<StmtList> stmtList) {
		this.stmtList = stmtList;
	}
	
	
}
