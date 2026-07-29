package cn.sunline.cls.own.service.api.tfc.adv.proto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 退货重提接口
 *
 * @author Lisy
 * @version 1.0
 * @date 2017年3月20日
 */
public class TFCRetryReturnReq extends AdvanceReq {
	private static final long serialVersionUID = 1L;

	@JsonProperty
	private List<String> regIds;

	public List<String> getRegIds() {
		return regIds;
	}

	public void setRegIds(List<String> regIds) {
		this.regIds = regIds;
	}
}
