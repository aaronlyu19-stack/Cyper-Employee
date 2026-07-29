package cn.sunline.cls.own.service.api.tfb.proto;

import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 调账接口
 * @author chenpengyu 13526652680
 * 2017年5月4日 下午3:21:52
 */
@ApiModel(value="调账接口请求体")
public class TFBTxnAdjRegReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	@NotBlank(message="调账流水号不能为空")
	@JsonProperty
	@ApiModelProperty(value="调账流水号")
	private String exTxnSeq;

	@JsonProperty
	@ApiModelProperty(value="账务锁单流水号")
	private String lockSerial;
	
	@NotBlank(message = "借据号不能为空")
	@JsonProperty
	@ApiModelProperty(value="借据号")
	private String billNo;
	
	@NotNull(message = "调账结构体不能为空")
	@Valid
	@JsonProperty
	@ApiModelProperty(value="调账结构体")
	private List<TxnAdj> txnAdjList;

	public List<TxnAdj> getTxnAdjList() {
		return txnAdjList;
	}

	public void setTxnAdjList(List<TxnAdj> txnAdjList) {
		this.txnAdjList = txnAdjList;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getLockSerial() {
		return lockSerial;
	}

	public void setLockSerial(String lockSerial) {
		this.lockSerial = lockSerial;
	}
}
