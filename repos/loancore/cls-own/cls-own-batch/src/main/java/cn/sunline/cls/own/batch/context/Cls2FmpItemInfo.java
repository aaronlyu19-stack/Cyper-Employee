//package cn.sunline.cls.own.batch.context;
//
//import java.util.Date;
//import java.util.List;
//import java.util.Map;
//
//import com.google.common.collect.Maps;
//
//import cn.sunline.cls.infrastructure.shared.model.*;
//import cn.sunline.cls.param.def.Product;
//import cn.sunline.cls.param.def.ProductSub;
//import cn.sunline.ppy.dictionary.exchange.fmp.*;
//
//public class Cls2FmpItemInfo {
//
//	private List<ClsRepayDetail> repayDetails;
//
//	private List<ClsTxn> Txns;
//
//	/**
//	 * 借据登记
//	 */
//	private List<ClsLoanReg> loanRegs;
//
//	/*还款登记*/
//	private  List<ClsRepayReg> repayRegs;
//	/**
//	 * 处理日期
//	 */
//	private Date processDate;
//
//	/**
//	 * 产品
//	 */
//	private Product product;
//
//	/**
//	 * 子产品
//	 */
//	private ProductSub productSub;
//
//	/**
//	 * 合同
//	 */
//	private ClsContract contr;
//
//	private ClsCustInfo custInfo;
//	private List<ClsOrder> creditOrders;
//	/**
//	 * 借据
//	 */
//	private ClsLoan loan;
//	private ClsLoanDef loanDef;
//	private List<ClsTerm> terms;
//	private Map<Integer, ClsTerm> termMap = Maps.newLinkedHashMap();
//	private Map<String, ClsTermFee> termFeeMap = Maps.newLinkedHashMap();
//	private List<ClsTxnGl> txnGls;
//
//
//	//文件输出信息
//	// private List<LoanAccEntry> loanAccEntries; 不能以借据维度生成
//	/**
//	 * 日终借据
// 	 */
//	private LoanBill wLoanBill;
//	/**
//	 * 日终期供
//	 */
//	private List<RepayPlan> wRepayPlans;
//	/**
//	 * 新增放款
//	 */
//	private LoanActv wLoanActv;
//	/**
//	 * 初始分期计划
//	 */
//	private List<RepayActvPlan> wRepayActvPlan;
//	/**
//	 * 客户银行卡
//	 */
//	private List<AccountActv> wAccountActvs;
//	/**
//	 * 当日还款流水
//	 */
//	private List<Repay> wRepays;
//	/**
//	 * 当日还款明细
//	 */
//	private List<RepayItem> wRepayItems;
//	/**
//	 * 当日服务费明细
//	 */
//	private List<LoanAccDetail> wLoanAccDetails;
//	/**
//	 * 当日资金流水
//	 */
//	private List<AccountTrans> wAccountTranss;
//	/**
//	 * 单日会计分录明细
//	 */
//	private List<LoanAccEntry> wLoanAccEntrys;
//
//
//	private List<TxnGl> wTxnGls;
//
//
//	public Date getProcessDate() {
//		return processDate;
//	}
//
//	public void setProcessDate(Date processDate) {
//		this.processDate = processDate;
//	}
//
//	public Product getProduct() {
//		return product;
//	}
//
//	public void setProduct(Product product) {
//		this.product = product;
//	}
//
//	public ProductSub getProductSub() {
//		return productSub;
//	}
//
//	public void setProductSub(ProductSub productSub) {
//		this.productSub = productSub;
//	}
//
//	public ClsContract getContr() {
//		return contr;
//	}
//
//	public void setContr(ClsContract contr) {
//		this.contr = contr;
//	}
//
//	public ClsCustInfo getCustInfo() {
//		return custInfo;
//	}
//
//	public void setCustInfo(ClsCustInfo custInfo) {
//		this.custInfo = custInfo;
//	}
//
//	public List<ClsOrder> getCreditOrders() {
//		return creditOrders;
//	}
//
//	public void setCreditOrders(List<ClsOrder> creditOrders) {
//		this.creditOrders = creditOrders;
//	}
//
//	public ClsLoan getLoan() {
//		return loan;
//	}
//
//	public void setLoan(ClsLoan loan) {
//		this.loan = loan;
//	}
//
//	public ClsLoanDef getLoanDef() {
//		return loanDef;
//	}
//
//	public void setLoanDef(ClsLoanDef loanDef) {
//		this.loanDef = loanDef;
//	}
//
//	public List<ClsTerm> getTerms() {
//		return terms;
//	}
//
//	public void setTerms(List<ClsTerm> terms) {
//		this.terms = terms;
//	}
//
//	public Map<Integer, ClsTerm> getTermMap() {
//		return termMap;
//	}
//
//	public void setTermMap(Map<Integer, ClsTerm> termMap) {
//		this.termMap = termMap;
//	}
//
//	public Map<String, ClsTermFee> getTermFeeMap() {
//		return termFeeMap;
//	}
//
//	public void setTermFeeMap(Map<String, ClsTermFee> termFeeMap) {
//		this.termFeeMap = termFeeMap;
//	}
//
//	public List<ClsTxnGl> getTxnGls() {
//		return txnGls;
//	}
//
//	public void setTxnGls(List<ClsTxnGl> txnGls) {
//		this.txnGls = txnGls;
//	}
//
//	public LoanBill getwLoanBill() {
//		return wLoanBill;
//	}
//
//	public void setwLoanBill(LoanBill wLoanBill) {
//		this.wLoanBill = wLoanBill;
//	}
//
//	public List<RepayPlan> getwRepayPlans() {
//		return wRepayPlans;
//	}
//
//	public void setwRepayPlans(List<RepayPlan> wRepayPlans) {
//		this.wRepayPlans = wRepayPlans;
//	}
//
//	public LoanActv getwLoanActv() {
//		return wLoanActv;
//	}
//
//	public void setwLoanActv(LoanActv wLoanActv) {
//		this.wLoanActv = wLoanActv;
//	}
//
//	public List<RepayActvPlan> getwRepayActvPlan() {
//		return wRepayActvPlan;
//	}
//
//	public void setwRepayActvPlan(List<RepayActvPlan> wRepayActvPlan) {
//		this.wRepayActvPlan = wRepayActvPlan;
//	}
//
//	public List<AccountActv> getwAccountActvs() {
//		return wAccountActvs;
//	}
//
//	public void setwAccountActvs(List<AccountActv> wAccountActvs) {
//		this.wAccountActvs = wAccountActvs;
//	}
//
//	public List<Repay> getwRepays() {
//		return wRepays;
//	}
//
//	public void setwRepays(List<Repay> wRepays) {
//		this.wRepays = wRepays;
//	}
//
//	public List<RepayItem> getwRepayItems() {
//		return wRepayItems;
//	}
//
//	public void setwRepayItems(List<RepayItem> wRepayItems) {
//		this.wRepayItems = wRepayItems;
//	}
//
//	public List<LoanAccDetail> getwLoanAccDetails() {
//		return wLoanAccDetails;
//	}
//
//	public void setwLoanAccDetails(List<LoanAccDetail> wLoanAccDetails) {
//		this.wLoanAccDetails = wLoanAccDetails;
//	}
//
//	public List<AccountTrans> getwAccountTranss() {
//		return wAccountTranss;
//	}
//
//	public void setwAccountTranss(List<AccountTrans> wAccountTranss) {
//		this.wAccountTranss = wAccountTranss;
//	}
//
//	public List<LoanAccEntry> getwLoanAccEntrys() {
//		return wLoanAccEntrys;
//	}
//
//	public void setwLoanAccEntrys(List<LoanAccEntry> wLoanAccEntrys) {
//		this.wLoanAccEntrys = wLoanAccEntrys;
//	}
//
//	public List<TxnGl> getwTxnGls() {
//		return wTxnGls;
//	}
//
//	public void setwTxnGls(List<TxnGl> wTxnGls) {
//		this.wTxnGls = wTxnGls;
//	}
//
//	public List<ClsRepayReg> getRepayRegs() {
//		return repayRegs;
//	}
//
//	public void setRepayRegs(List<ClsRepayReg> repayRegs) {
//		this.repayRegs = repayRegs;
//	}
//
//	public List<ClsLoanReg> getLoanRegs() {
//		return loanRegs;
//	}
//
//	public void setLoanRegs(List<ClsLoanReg> loanRegs) {
//		this.loanRegs = loanRegs;
//	}
//
//	public List<ClsRepayDetail> getRepayDetails() {
//		return repayDetails;
//	}
//
//	public void setRepayDetails(List<ClsRepayDetail> repayDetails) {
//		this.repayDetails = repayDetails;
//	}
//
//	public List<ClsTxn> getTxns() {
//		return Txns;
//	}
//
//	public void setTxns(List<ClsTxn> txns) {
//		Txns = txns;
//	}
//}
