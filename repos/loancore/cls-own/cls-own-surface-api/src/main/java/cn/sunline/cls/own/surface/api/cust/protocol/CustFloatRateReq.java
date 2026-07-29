package cn.sunline.cls.own.surface.api.cust.protocol;

import java.io.Serializable;

/**
 * 浮动利率维护请求实体类
 * 
 * @author wufy
 *
 */
public class CustFloatRateReq implements Serializable {

	private static final long serialVersionUID = 1L;

	private String custId;
	private String certNo;

	public String getCustId() {
		return custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCertNo() {
		return certNo;
	}

	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}

	@Override
	public String toString() {
		return "CustFloatRateReq [custId=" + custId + ", certNo=" + certNo + "]";
	}

}
