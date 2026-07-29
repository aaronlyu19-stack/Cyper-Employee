package cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto;

import javax.validation.constraints.NotBlank;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
@ApiModel(value="退汇清单")
public class BillNoList extends ReqInfo {
	
	private static final long serialVersionUID = 1L;
    /**
     * 借据号
     */
    @NotBlank(message="借据号不能为空")
    @JsonProperty
    @ApiModelProperty(value="借据号")
    private String billNo;
    
    /**
     * 外部交易流水号
     */
    @NotBlank(message="外部交易流水号不能为空")
    @JsonProperty
    @ApiModelProperty(value="外部交易流水号")
    private String exTxnSeq;

    /**
     * 成功标识   Y/成功 N/失败
     */
    @JsonProperty
    @ApiModelProperty(value="成功标识")
    private String successInd;

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}

	public String getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(String successInd) {
		this.successInd = successInd;
	}

}

