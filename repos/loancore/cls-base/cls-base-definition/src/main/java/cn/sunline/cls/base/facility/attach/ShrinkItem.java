package cn.sunline.cls.base.facility.attach;

import java.math.BigDecimal;

/**
 * 缩额结构体
 * 
 * @author Lisy
 * @version 1.0
 */
public class ShrinkItem {
	// 申请所在期数，用于校验跨账单日
	private Integer applyTerm;
	// 当期截止至当天的利息
	private BigDecimal currTermInt;

	public Integer getApplyTerm() {
		return applyTerm;
	}

	public void setApplyTerm(Integer applyTerm) {
		this.applyTerm = applyTerm;
	}

	public BigDecimal getCurrTermInt() {
		return currTermInt;
	}

	public void setCurrTermInt(BigDecimal currTermInt) {
		this.currTermInt = currTermInt;
	}
}
