package cn.sunline.cls.own.surface.api.trade.protocol;

import java.io.Serializable;

/**
 * <p>
 * TODO 完善类描述：放款管理数据请求体
 * </p>
 *
 * @version 1.0 2017/4/17 yangwq 修改内容:初版
 */
public class TradeLoanManagerReq implements Serializable {

	private static final long serialVersionUID = 2900411223342839791L;
	private String custName;
	private String certNo;
	private String contrNo;
	private String orderId;
	private String setupDate;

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

	public String getContrNo() {
		return contrNo;
	}

	public void setContrNo(String contrNo) {
		this.contrNo = contrNo;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	public String getSetupDate() {
		return setupDate;
	}

	public void setSetupDate(String setupDate) {
		this.setupDate = setupDate;
	}
	
}
