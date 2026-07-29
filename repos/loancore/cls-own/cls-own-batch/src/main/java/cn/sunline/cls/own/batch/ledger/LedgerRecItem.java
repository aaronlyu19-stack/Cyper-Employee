package cn.sunline.cls.own.batch.ledger;

import java.util.ArrayList;
import java.util.List;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;


/**
 * 台账业务前数据收集
 * 
 * @author huyc
 */
public class LedgerRecItem {
	
	/**
	 * 借据号
	 */
	private String billNo;
	
	
	/**
	 *  未调用过台账接口的记录
	 */
	private List<ClsLoanLog> unLedgerList = new ArrayList<ClsLoanLog>();
	
	/**
	 *  调用台账接口失败的记录
	 */
	private List<ClsLoanLog> failLedgerList = new ArrayList<ClsLoanLog>();
	/**
	 *  调用台账接口数据修复的记录
	 */
	private List<ClsLoanLog> repairLedgerList = new ArrayList<>();

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public List<ClsLoanLog> getUnLedgerList() {
		return unLedgerList;
	}

	public void setUnLedgerList(List<ClsLoanLog> unLedgerList) {
		this.unLedgerList = unLedgerList;
	}

	public List<ClsLoanLog> getFailLedgerList() {
		return failLedgerList;
	}

	public void setFailLedgerList(List<ClsLoanLog> failLedgerList) {
		this.failLedgerList = failLedgerList;
	}

	public List<ClsLoanLog> getRepairLedgerList() {
		return repairLedgerList;
	}

	public void setRepairLedgerList(List<ClsLoanLog> repairLedgerList) {
		this.repairLedgerList = repairLedgerList;
	}
}

