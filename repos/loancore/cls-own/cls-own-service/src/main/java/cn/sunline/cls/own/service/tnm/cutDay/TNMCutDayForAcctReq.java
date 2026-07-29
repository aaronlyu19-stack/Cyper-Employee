package cn.sunline.cls.own.service.tnm.cutDay;

import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.sunline.rpc.common.txn.process.ReqInfo;


/**
 * 台账日切请求体
 * 
 * @author gaomeiling
 */
public class TNMCutDayForAcctReq extends ReqInfo {
	private static final long serialVersionUID = 1L;
	
	
	/**
	 * 调用请求体
	 */
	@NotNull(message="台账日切请求体不能为空")
	@JsonProperty
	private CutDayRequest cutDayRequest;


	public CutDayRequest getCutDayRequest() {
		return cutDayRequest;
	}


	public void setCutDayRequest(CutDayRequest cutDayRequest) {
		this.cutDayRequest = cutDayRequest;
	};

}
