package cn.sunline.feignclient.model.tfm;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;


public class TFCWithdrawVoidRespFeign extends RespInfo {
   
    private static final long serialVersionUID = 1L;
    /**
     * 响应列表
     */
    @JsonProperty
    private List<BillNoListFeign> billNoList;
    
	public List<BillNoListFeign> getBillNoList() {
		return billNoList;
	}
	public void setBillNoList(List<BillNoListFeign> billNoList) {
		this.billNoList = billNoList;
	}
    
    

}
