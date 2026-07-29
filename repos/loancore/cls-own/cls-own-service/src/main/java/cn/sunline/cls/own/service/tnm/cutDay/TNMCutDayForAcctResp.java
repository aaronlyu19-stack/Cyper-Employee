package cn.sunline.cls.own.service.tnm.cutDay;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;
import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * 台账日切响应体
 * 
 * @author gaomeiling
 */
public class TNMCutDayForAcctResp extends RespInfo {
	private static final long serialVersionUID = 1L;
  
	/**
	 * 
	 * 调用响应体
	 */
	@JsonProperty
	private CutDayResponse cutDayResponse;

	public CutDayResponse getCutDayResponse() {
		return cutDayResponse;
	}

	public void setCutDayResponse(CutDayResponse cutDayResponse) {
		this.cutDayResponse = cutDayResponse;
	}

	
	
	
}
