package cn.sunline.cls.own.batch.export.s1000;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermFee;
import cn.sunline.cls.infrastructure.shared.model.ClsTxn;
import cn.sunline.cls.own.batch.export.s1000.items.CustAddressExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.CustBillExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.CustCarExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.CustContactExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.CustHouseExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.CustInfoExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.CustWorkExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.LoanExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.LoanTermExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.LoanTermFeeExpItem;
import cn.sunline.cls.own.batch.export.s1000.items.LoanTxnExpItem;

/**
 * 催收卸数文件
 * @author chenpengyu 13526652680
 * 2017年6月7日 下午4:27:20
 */
public class I1000OverDueInfo implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private Date batchDate;
	
	private ClsLoan loan = new ClsLoan();
	private List<ClsTerm> termList = new ArrayList<ClsTerm>();
	private List<ClsTermFee> termFeeList = new ArrayList<ClsTermFee>();
	private List<ClsTxn> txnList = new ArrayList<ClsTxn>();
	
	private ClsTerm xfrOutTerm = new ClsTerm(); 
	
	private LoanExpItem loanItem;
	private List<LoanTermExpItem> loanTermItemList;
	private List<LoanTermFeeExpItem> loanTermFeeItemList;
	private List<LoanTxnExpItem> loanTxnItemList;
	private CustInfoExpItem custInfoItem;
	private List<CustContactExpItem> custContactItemList;
	private List<CustAddressExpItem> custAddressItemList;
	private List<CustWorkExpItem> custWorkItemList;
	private CustHouseExpItem custHouseItem;
	private CustCarExpItem custCarItem;
	private CustBillExpItem custBillItem;
	
	public ClsLoan getLoan() {
		return loan;
	}
	public void setLoan(ClsLoan loan) {
		this.loan = loan;
	}
	public List<ClsTerm> getTermList() {
		return termList;
	}
	public void setTermList(List<ClsTerm> termList) {
		this.termList = termList;
	}
	public List<ClsTermFee> getTermFeeList() {
		return termFeeList;
	}
	public void setTermFeeList(List<ClsTermFee> termFeeList) {
		this.termFeeList = termFeeList;
	}
	public List<ClsTxn> getTxnList() {
		return txnList;
	}
	public void setTxnList(List<ClsTxn> txnList) {
		this.txnList = txnList;
	}
	public LoanExpItem getLoanItem() {
		return loanItem;
	}
	public void setLoanItem(LoanExpItem loanItem) {
		this.loanItem = loanItem;
	}
	public List<LoanTermExpItem> getLoanTermItemList() {
		return loanTermItemList;
	}
	public void setLoanTermItemList(List<LoanTermExpItem> loanTermItemList) {
		this.loanTermItemList = loanTermItemList;
	}
	public List<LoanTermFeeExpItem> getLoanTermFeeItemList() {
		return loanTermFeeItemList;
	}
	public void setLoanTermFeeItemList(List<LoanTermFeeExpItem> loanTermFeeItemList) {
		this.loanTermFeeItemList = loanTermFeeItemList;
	}
	public List<LoanTxnExpItem> getLoanTxnItemList() {
		return loanTxnItemList;
	}
	public void setLoanTxnItemList(List<LoanTxnExpItem> loanTxnItemList) {
		this.loanTxnItemList = loanTxnItemList;
	}
	public CustInfoExpItem getCustInfoItem() {
		return custInfoItem;
	}
	public void setCustInfoItem(CustInfoExpItem custInfoItem) {
		this.custInfoItem = custInfoItem;
	}
	public List<CustContactExpItem> getCustContactItemList() {
		return custContactItemList;
	}
	public void setCustContactItemList(List<CustContactExpItem> custContactItemList) {
		this.custContactItemList = custContactItemList;
	}
	public List<CustAddressExpItem> getCustAddressItemList() {
		return custAddressItemList;
	}
	public void setCustAddressItemList(List<CustAddressExpItem> custAddressItemList) {
		this.custAddressItemList = custAddressItemList;
	}
	public List<CustWorkExpItem> getCustWorkItemList() {
		return custWorkItemList;
	}
	public void setCustWorkItemList(List<CustWorkExpItem> custWorkItemList) {
		this.custWorkItemList = custWorkItemList;
	}
	public CustHouseExpItem getCustHouseItem() {
		return custHouseItem;
	}
	public void setCustHouseItem(CustHouseExpItem custHouseItem) {
		this.custHouseItem = custHouseItem;
	}
	public CustCarExpItem getCustCarItem() {
		return custCarItem;
	}
	public void setCustCarItem(CustCarExpItem custCarItem) {
		this.custCarItem = custCarItem;
	}
	public CustBillExpItem getCustBillItem() {
		return custBillItem;
	}
	public void setCustBillItem(CustBillExpItem custBillItem) {
		this.custBillItem = custBillItem;
	}
	public Date getBatchDate() {
		return batchDate;
	}
	public void setBatchDate(Date batchDate) {
		this.batchDate = batchDate;
	}
	public ClsTerm getXfrOutTerm() {
		return xfrOutTerm;
	}
	public void setXfrOutTerm(ClsTerm xfrOutTerm) {
		this.xfrOutTerm = xfrOutTerm;
	}
	
}
