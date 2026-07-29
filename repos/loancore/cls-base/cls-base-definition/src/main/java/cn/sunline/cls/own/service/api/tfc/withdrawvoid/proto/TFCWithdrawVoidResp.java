package cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.RespInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value="退汇响应对象")
public class TFCWithdrawVoidResp extends RespInfo {
   
    private static final long serialVersionUID = 1L;
    /**
     * 响应列表
     */
    @JsonProperty
    @ApiModelProperty(value="退汇响应列表")
    private List<BillNoList> billNoList;
    
	public List<BillNoList> getBillNoList() {
		return billNoList;
	}
	public void setBillNoList(List<BillNoList> billNoList) {
		this.billNoList = billNoList;
	}
    
    

}
