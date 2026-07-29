package cn.sunline.feignclient.model.tfm;


import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;


public class TFCWithdrawVoidReqFeign extends ReqInfo {

    private static final long serialVersionUID = 1L;
    /**
     * 退汇清单
     */
    @Valid
    @NotNull(message="[billNoList]不能为空")
    @JsonProperty
    private List<BillNoListFeign> billNoList;
    
	public List<BillNoListFeign> getBillNoList() {
		return billNoList;
	}
	public void setBillNoList(List<BillNoListFeign> billNoList) {
		this.billNoList = billNoList;
	}
    
}
