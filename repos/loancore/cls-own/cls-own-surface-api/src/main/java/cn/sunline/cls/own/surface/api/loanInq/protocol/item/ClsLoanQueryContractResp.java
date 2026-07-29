package cn.sunline.cls.own.surface.api.loanInq.protocol.item;

import java.io.Serializable;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;

/**
 * 贷款综合下合同详情返回类
 * @author 侯华兵 
 *
 */
public class ClsLoanQueryContractResp implements Serializable {


	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6714699941626940587L;
	//合同信息
	private ClsLoanAcct clsContract;
	//资金计划名称
	private String fundPlanName;
	//产品组名称
	private String productGroupName;
	//产品名称
	private String productName;
	
	public ClsLoanAcct getClsContract() {
		return clsContract;
	}
	public void setClsContract(ClsLoanAcct clsContract) {
		this.clsContract = clsContract;
	}
	public String getFundPlanName() {
		return fundPlanName;
	}
	public void setFundPlanName(String fundPlanName) {
		this.fundPlanName = fundPlanName;
	}
	public String getProductGroupName() {
		return productGroupName;
	}
	public void setProductGroupName(String productGroupName) {
		this.productGroupName = productGroupName;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	
}
