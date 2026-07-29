package cn.sunline.cls.own.surface.api.loanInq.protocol;

import java.io.Serializable;

/**
 * 重入账 请求
 * @author chenpengyu 13526652680
 * 2017年5月24日 下午2:38:31
 */
public class RePostingReq implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private String orderId; //订单编号
	private String contrNo; //合同号
	
	private String custName; //客户姓名
	private String certNo; //身份证号
	
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	public String getContrNo() {
		return contrNo;
	}
	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}
	public String getCustName() {
		return custName;
	}
	public void setCustName(String custName) {
		this.custName = custName;
	}
	public String getCertNo() {
		return certNo;
	}
	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}
	
}
