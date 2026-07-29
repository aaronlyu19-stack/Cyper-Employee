package cn.sunline.cls.own.surface.api.loanManage.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;

public class LoanTerminateResp implements Serializable {
	private static final long serialVersionUID = -8271448319860080856L;
	// 借据信息
	private ClsLoan clsLoan;
	// 逾期天数
	private String overDueDays;

	public ClsLoan getClsLoan() {
		return clsLoan;
	}

	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}

	public String getOverDueDays() {
		return overDueDays;
	}

	public void setOverDueDays(String overDueDays) {
		this.overDueDays = overDueDays;
	}

}
