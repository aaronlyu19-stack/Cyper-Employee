package cn.sunline.cls.base.service.api.tnq.proto;

import java.util.List;

import cn.sunline.cls.base.service.api.comm.cust.proto.CustCard;
import cn.sunline.rpc.common.txn.process.RespInfo;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * 银行卡信息查询接口 响应体
 * @author chenpengyu 13526652680
 * 2017年3月28日 上午11:05:01
 */
public class TNQCustCardResp extends RespInfo {
	private static final long serialVersionUID = 1L;
	
	/**
	 * 客户编号
	 */
	@JsonProperty
	private String custId;
	
	/**
	 * 银行卡列表
	 */
	@JsonProperty
	private List<CustCard> cardList;

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public List<CustCard> getCardList() {
		return cardList;
	}

	public void setCardList(List<CustCard> cardList) {
		this.cardList = cardList;
	}
	
	
}
