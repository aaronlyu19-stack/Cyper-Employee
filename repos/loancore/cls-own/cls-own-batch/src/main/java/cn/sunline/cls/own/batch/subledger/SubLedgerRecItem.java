package cn.sunline.cls.own.batch.subledger;

import cn.sunline.cls.infrastructure.shared.model.ClsSubLoanLog;

import java.util.ArrayList;
import java.util.List;


/**
 * 台账业务前数据收集
 * 
 * @author huyc
 */
public class SubLedgerRecItem {
	
	/**
	 * 借据号
	 */
	private String billNo;
	
	
	/**
	 *  未调用过台账接口的记录
	 */
	private List<ClsSubLoanLog> unLedgerList = new ArrayList<ClsSubLoanLog>();
	
	/**
	 *  调用台账接口失败的记录
	 */
	private List<ClsSubLoanLog> failLedgerList = new ArrayList<ClsSubLoanLog>();
	/**
	 *  调用台账接口数据修复的记录
	 */
	private List<ClsSubLoanLog> repairLedgerList = new ArrayList<>();

	public String getBillNo() {
		return billNo;
	}

	public void setBillNo(String billNo) {
		this.billNo = billNo;
	}

	public List<ClsSubLoanLog> getUnLedgerList() {
		return unLedgerList;
	}

	public void setUnLedgerList(List<ClsSubLoanLog> unLedgerList) {
		this.unLedgerList = unLedgerList;
	}

	public List<ClsSubLoanLog> getFailLedgerList() {
		return failLedgerList;
	}

	public void setFailLedgerList(List<ClsSubLoanLog> failLedgerList) {
		this.failLedgerList = failLedgerList;
	}

	public List<ClsSubLoanLog> getRepairLedgerList() {
		return repairLedgerList;
	}

	public void setRepairLedgerList(List<ClsSubLoanLog> repairLedgerList) {
		this.repairLedgerList = repairLedgerList;
	}
}

