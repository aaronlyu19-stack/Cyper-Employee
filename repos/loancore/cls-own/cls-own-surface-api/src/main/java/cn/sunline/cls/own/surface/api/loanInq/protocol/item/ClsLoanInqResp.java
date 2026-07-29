package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;

/**
 * 贷款综合查询返回类
 * @author 侯华兵 
 *
 */
public class ClsLoanInqResp implements Serializable {


	/**
	 * 
	 */
	private static final long serialVersionUID = -8271448319860080856L;
	
	//借据信息
	private ClsLoan clsLoan;
	//贷款信息注册表
	private ClsLoanReg clsLoanReg;
	//产品名称
	private String productName;
	//催收借据信息的逾期天数
	private Integer daysOverDue;

	public ClsLoan getClsLoan() {
		return clsLoan;
	}

	public void setClsLoan(ClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}

	public ClsLoanReg getClsLoanReg() {
		return clsLoanReg;
	}

	public void setClsLoanReg(ClsLoanReg clsLoanReg) {
		this.clsLoanReg = clsLoanReg;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public Integer getDaysOverDue() {
		return daysOverDue;
	}

	public void setDaysOverDue(Integer daysOverDue) {
		this.daysOverDue = daysOverDue;
	}
	
}
