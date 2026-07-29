package cn.sunline.cls.own.service.api.tfc.adv.proto;

import java.util.List;

import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 退货通知接口响应体
 *
 * @author Lisy
 * @version 1.0
 * @date 2017年3月20日
 */
public class TFCRetryReturnResp extends RespInfo {
	private static final long serialVersionUID = 1L;

	@JsonProperty
	private List<Long> failRegIds;

	public List<Long> getFailRegIds() {
		return failRegIds;
	}

	public void setFailRegIds(List<Long> failRegIds) {
		this.failRegIds = failRegIds;
	}
}
