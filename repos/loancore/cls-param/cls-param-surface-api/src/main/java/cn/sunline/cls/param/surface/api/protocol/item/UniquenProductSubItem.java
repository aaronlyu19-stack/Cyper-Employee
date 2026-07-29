package cn.sunline.cls.param.surface.api.protocol.item;

import java.io.Serializable;

/**
 * 页面做唯一性校验准备数据
 * @author Administrator
 *
 */
public class UniquenProductSubItem implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -407566949951780884L;

	private String productSubCd;
	
	private String repayMethod;

	private String cycleCnt;
	
	private String maxAmt;
	
	private String minAmt;
	
	private String tag;

	
	public String getProductSubCd() {
		return productSubCd;
	}

	public void setProductSubCd(String productSubCd) {
		this.productSubCd = productSubCd;
	}

	public String getRepayMethod() {
		return repayMethod;
	}

	public void setRepayMethod(String repayMethod) {
		this.repayMethod = repayMethod;
	}

	public String getCycleCnt() {
		return cycleCnt;
	}

	public void setCycleCnt(String cycleCnt) {
		this.cycleCnt = cycleCnt;
	}

	public String getMaxAmt() {
		return maxAmt;
	}

	public void setMaxAmt(String maxAmt) {
		this.maxAmt = maxAmt;
	}

	public String getMinAmt() {
		return minAmt;
	}

	public void setMinAmt(String minAmt) {
		this.minAmt = minAmt;
	}

	public String getTag() {
		return tag;
	}

	public void setTag(String tag) {
		this.tag = tag;
	}
	
	
}
