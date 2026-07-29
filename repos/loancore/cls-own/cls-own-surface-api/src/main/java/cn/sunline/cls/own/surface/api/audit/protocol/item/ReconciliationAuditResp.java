package cn.sunline.cls.own.surface.api.audit.protocol.item;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ReflectionToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;

/**
 * 调账审核返回类
 * 
 * @author Administrator
 *
 */
public class ReconciliationAuditResp implements Serializable {
	private static final long serialVersionUID = 1L;

	private ClsLoan clsLoan;
	private ClsTxnAdjReg clsTxnAdjReg;
	
	public ClsLoan getClsLoan() {
		return clsLoan;
	}
	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}
	public ClsTxnAdjReg getClsTxnAdjReg() {
		return clsTxnAdjReg;
	}
	public void setClsTxnAdjReg(ClsTxnAdjReg clsTxnAdjReg) {
		this.clsTxnAdjReg = clsTxnAdjReg;
	}

	@Override
	public String toString() {
		return ReflectionToStringBuilder.toString(this, ToStringStyle.NO_CLASS_NAME_STYLE);
	}
	
}
