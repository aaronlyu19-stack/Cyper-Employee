package cn.sunline.cls.own.service.api.tfc.revoke.proto;


import java.util.List;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value="还款撤销响应体")
public class TFCRepayRevokeResp extends RespInfo {

	private static final long serialVersionUID = 3471406485482522383L;

	/**
     * 合同号
     */
	@ApiModelProperty(value="合同号")
    private String contrNo;

    /**
     * 借据号
     */
	@ApiModelProperty(value="借据号")
    private List<String> billNoList;
    
    /**
     * 撤销流水号
     */
	@ApiModelProperty(value="撤销流水号")
    private String revokeBizOrderId;
    
    /**
     * 成功标识
     */
	@ApiModelProperty(value="成功标识")
    private String successInd;
    
    
    public String getContrNo() {
        return contrNo;
    }

    public void setContrNo(String contrNo) {
        this.contrNo = contrNo;
    }

	public List<String> getBillNoList() {
		return billNoList;
	}

	public void setBillNoList(List<String> billNoList) {
		this.billNoList = billNoList;
	}

	public String getRevokeBizOrderId() {
		return revokeBizOrderId;
	}

	public void setRevokeBizOrderId(String revokeBizOrderId) {
		this.revokeBizOrderId = revokeBizOrderId;
	}

	public String getSuccessInd() {
		return successInd;
	}

	public void setSuccessInd(String successInd) {
		this.successInd = successInd;
	}

   
}
