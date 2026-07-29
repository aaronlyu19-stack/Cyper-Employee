package cn.sunline.cls.own.service.api.tfc.withdrawvoid.proto;


import java.util.List;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value="退汇请求对象")
public class TFCWithdrawVoidReq extends LockReqInfo {

    private static final long serialVersionUID = 1L;
    /**
     * 退汇清单
     */
    @Valid
    @NotNull(message="[billNoList]不能为空")
    @JsonProperty
    @ApiModelProperty(value="退汇清单")
    private List<BillNoList> billNoList;
    
	public List<BillNoList> getBillNoList() {
		return billNoList;
	}
	public void setBillNoList(List<BillNoList> billNoList) {
		this.billNoList = billNoList;
	}
    
}
