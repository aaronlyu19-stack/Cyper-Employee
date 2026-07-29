package cn.sunline.cls.base.facility.loan.interest;

import java.io.Serializable;

public class IntAcruMessageBody implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private String uid;

	private String bank;

	private String stageOrderNo;

	private String stagePlanNo;

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getBank() {
		return bank;
	}

	public void setBank(String bank) {
		this.bank = bank;
	}

	public String getStageOrderNo() {
		return stageOrderNo;
	}

	public void setStageOrderNo(String stageOrderNo) {
		this.stageOrderNo = stageOrderNo;
	}

	public String getStagePlanNo() {
		return stagePlanNo;
	}

	public void setStagePlanNo(String stagePlanNo) {
		this.stagePlanNo = stagePlanNo;
	}

}
