package cn.sunline.cls.base.surface.api.loanInq.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.model.bo.BClsLoan;
import cn.sunline.cls.infrastructure.model.bo.BClsLoanReg;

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
	private BClsLoan clsLoan;
	//贷款信息注册表
	private BClsLoanReg clsLoanReg;
	//产品名称
	private String productName;
	//催收借据信息的逾期天数
	private Integer daysOverDue;
	//下一页中文名称
	private String nextPageTitleNameCN;
	//下一页英文名称
	private String nextPageTitleNameUS;

	public BClsLoan getClsLoan() {
		return clsLoan;
	}

	public void setClsLoan(BClsLoan clsLoan) {
		this.clsLoan = clsLoan;
	}

	public BClsLoanReg getClsLoanReg() {
		return clsLoanReg;
	}

	public void setClsLoanReg(BClsLoanReg clsLoanReg) {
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

	public String getNextPageTitleNameCN() {
		return nextPageTitleNameCN;
	}

	public void setNextPageTitleNameCN(String nextPageTitleNameCN) {
		this.nextPageTitleNameCN = nextPageTitleNameCN;
	}

	public String getNextPageTitleNameUS() {
		return nextPageTitleNameUS;
	}

	public void setNextPageTitleNameUS(String nextPageTitleNameUS) {
		this.nextPageTitleNameUS = nextPageTitleNameUS;
	}
	
}
