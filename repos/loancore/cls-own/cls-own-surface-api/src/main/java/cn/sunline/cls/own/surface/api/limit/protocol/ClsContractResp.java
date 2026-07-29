package cn.sunline.cls.own.surface.api.limit.protocol;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
/**
 * 合同管理返回结果实体类
 * @author wufy
 *
 */
public class ClsContractResp implements Serializable{
	private static final long serialVersionUID = 1L;
	
	private ClsLoanAcct contract;
	private ClsLoan loan;
	public ClsLoanAcct getContract() {
		return contract;
	}
	public void setContract(ClsLoanAcct contract) {
		this.contract = contract;
	}
	public ClsLoan getLoan() {
		return loan;
	}
	public void setLoan(ClsLoan loan) {
		this.loan = loan;
	}
	
	
}
