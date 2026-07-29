package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 订单流水查询实体类
 * @author 侯华兵
 *
 */
public class ClsOrderReq implements Serializable{
	
	private static final long serialVersionUID = -3297096984681926337L;
	private String billNo;
	private String orderId;
	private String cardNo;
	private String orderType;
	private String dealTime;
	private String instrType;
	private String orderStatus;
	private String respCode;

	public String getBillNo() {
		return billNo;
	}



	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}



	public String getOrderId() {
		return orderId;
	}



	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getCardNo() {
		return cardNo;
	}



	public void setCardNo(String cardNo) {
		this.cardNo = cardNo;
	}



	public String getOrderType() {
		return orderType;
	}



	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}



	public String getDealTime() {
		return dealTime;
	}



	public void setDealTime(String dealTime) {
		this.dealTime = dealTime;
	}



	public String getInstrType() {
		return instrType;
	}



	public void setInstrType(String instrType) {
		this.instrType = instrType;
	}



	public String getOrderStatus() {
		return orderStatus;
	}



	public void setOrderStatus(String orderStatus) {
		this.orderStatus = orderStatus;
	}



	public String getRespCode() {
		return respCode;
	}



	public void setRespCode(String respCode) {
		this.respCode = respCode;
	}



	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.NO_CLASS_NAME_STYLE);
	}
	
}
