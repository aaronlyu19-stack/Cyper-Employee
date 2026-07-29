/**
 * 
 */
package cn.sunline.cls.own.service.api.tfc.adv.proto;

import java.math.BigDecimal;
import java.util.Map;

import cn.sunline.cls.own.service.api.tfc.WaiveAble;

import com.fasterxml.jackson.annotation.JsonProperty;


/** 
 * 提前结清请求体
 * 
 * @author Lisy
 * @date 2017年3月16日
 * @version 1.0 
 */
public class TFCAdvSettleReq extends AdvanceReq implements WaiveAble{

	private static final long serialVersionUID = 1L;
	
	/**
	 * 幂等-外部系统编号
	 */
	@JsonProperty
	private String exSystem;
	
	/**
	 * 幂等-外部交易流水号
	 */
	@JsonProperty
	private String exTxnSeq;
	
	/**
	 * 卡号
	 */
	@JsonProperty
	protected String cardNo;
	
	/**
	 * 减免息费Map
	 */
	@JsonProperty
	private Map<String, BigDecimal> waivedMap;
	
	public String getCardNo() {
		return cardNo;
	}

	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}
	
	@Override
	public Map<String, BigDecimal> getWaivedMap() {
		return waivedMap;
	}

	public void setWaivedMap(Map<String, BigDecimal> waivedMap) {
		this.waivedMap = waivedMap;
	}

	public String getExSystem() {
		return exSystem;
	}

	public void setExSystem(String exSystem) {
		this.exSystem = exSystem;
	}

	public String getExTxnSeq() {
		return exTxnSeq;
	}

	public void setExTxnSeq(String exTxnSeq) {
		this.exTxnSeq = exTxnSeq;
	}
}
