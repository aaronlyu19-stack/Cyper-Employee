package cn.sunline.cls.base.service.context;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.cls.own.service.api.tnm.proto.ClsOrderBo;
import com.google.common.collect.Lists;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;

/**
 * 交易上下文
 *
 * @author mengfs
 */
public class ClsTxnContext<Q extends ReqInfo, P extends RespInfo> extends Context<ReqInfo, RespInfo> {

	/**
	 * 借款信息
	 */
	private LoanInfo loanInfo;

	/**
	 * 合同列表
	 */
	private List<ClsLoanAcct> contrList = new ArrayList<ClsLoanAcct>();

	/**
	 * 支付联机回盘结果
	 */
	private PayResp payResp;

	/**
	 * 订单列表
	 */
	private List<ClsOrder> orderList = Lists.newArrayList();

	/**
	 * 账户表
	 */
	private ClsAcct clsAcct;

	/**
	 * 账户流水表
	 */
	private ClsAcctFlow clsAcctFlow;

	/**
	 * 借据期供信息表
	 */
	private List<ClsTerm> clsTermList;
	/**
	 * 借据期供信息表
	 */
	private List<ClsStmt> clsStmtList;
	/**
	 * 合同表
	 */
	private ClsLoanAcct contract;
	/**
	 * 客户账单更新表
	 */
	private ClsCustStmtUpdate clsCustStmtUpdate;

	/**
	 * 客户账单更新表
	 */
	private ClsLoan ClsLoan;

	/**
	 * 台账获取借据原数据对象
	 */
	private Map<String, Map<String, ClsTerm>> mapInfo = new HashMap<>();

	private Map<String, Map<String, ClsLoan>> trialMap = new HashMap<>();

	// 还款试算的返回期供信息
	// List<TNTLLoanRepayCalcItem> repayTermList = new
	// ArrayList<TNTLLoanRepayCalcItem>();

	// 本次入账的所有借据信息
	private Map<String, ClsLoan> loanMap = new HashMap<>();

	/**
	 * 还款入账被锁父订单
	 */
	private List<ClsOrder> clsOrderList;

	/**
	 * 线下还款预约信息
	 */
	private OfflineRepayReserveInfo offlineRepayReserveInfo;

	/**
	 * 分期标签列表
	 */
	private List<ClsTermTag> clsTermTags;

	/**
	 * 分期扩展列表
	 */
	private List<ClsTermExt> clsTermExtList;

	private List<ClsOrderBo> clsOrderBos;

	/**
	 * 账户表
	 */
	private Account account;

	public ClsLoan getClsLoan() {
		return ClsLoan;
	}

	public void setClsLoan(ClsLoan clsLoan) {
		ClsLoan = clsLoan;
	}

	public List<ClsStmt> getClsStmtList() {
		return clsStmtList;
	}

	public void setClsStmtList(List<ClsStmt> clsStmtList) {
		this.clsStmtList = clsStmtList;
	}

	public ClsCustStmtUpdate getClsCustStmtUpdate() {
		return clsCustStmtUpdate;
	}

	public void setClsCustStmtUpdate(ClsCustStmtUpdate clsCustStmtUpdate) {
		this.clsCustStmtUpdate = clsCustStmtUpdate;
	}

	public ClsLoanAcct getContract() {
		return contract;
	}

	public void setContract(ClsLoanAcct contract) {
		this.contract = contract;
	}

	public List<ClsTerm> getClsTermList() {
		return clsTermList;
	}

	public void setClsTermList(List<ClsTerm> clsTermList) {
		this.clsTermList = clsTermList;
	}

	public ClsAcctFlow getClsAcctFlow() {
		return clsAcctFlow;
	}

	public void setClsAcctFlow(ClsAcctFlow clsAcctFlow) {
		this.clsAcctFlow = clsAcctFlow;
	}

	public ClsAcct getClsAcct() {
		return clsAcct;
	}

	public void setClsAcct(ClsAcct clsAcct) {
		this.clsAcct = clsAcct;
	}

	public LoanInfo getLoanInfo() {
		return loanInfo;
	}

	public void setLoanInfo(LoanInfo loanInfo) {
		this.loanInfo = loanInfo;
	}

	public List<ClsLoanAcct> getContrList() {
		return contrList;
	}

	public void setContrList(List<ClsLoanAcct> contrList) {
		this.contrList = contrList;
	}

	public PayResp getPayResp() {
		return payResp;
	}

	public void setPayResp(PayResp payResp) {
		this.payResp = payResp;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Q getReqInfo() {
		return (Q) super.getReqInfo();
	}

	@SuppressWarnings("unchecked")
	@Override
	public P getRespInfo() {
		return (P) super.getRespInfo();
	}

	public List<ClsOrder> getOrderList() {
		return orderList;
	}

	public void setOrderList(List<ClsOrder> orderList) {
		this.orderList = orderList;
	}

	public Map<String, Map<String, ClsTerm>> getMapInfo() {
		return mapInfo;
	}

	public void setMapInfo(Map<String, Map<String, ClsTerm>> mapInfo) {
		this.mapInfo = mapInfo;
	}

	public Map<String, Map<String, ClsLoan>> getTrialMap() {
		return trialMap;
	}

	public void setTrialMap(Map<String, Map<String, ClsLoan>> trialMap) {
		this.trialMap = trialMap;
	}

	public Map<String, ClsLoan> getLoanMap() {
		return loanMap;
	}

	public void setLoanMap(Map<String, ClsLoan> loanMap) {
		this.loanMap = loanMap;
	}

	public List<ClsOrder> getClsOrderList() {
		return clsOrderList;
	}

	public void setClsOrderList(List<ClsOrder> clsOrderList) {
		this.clsOrderList = clsOrderList;
	}

	public OfflineRepayReserveInfo getOfflineRepayReserveInfo() {
		return offlineRepayReserveInfo;
	}

	public void setOfflineRepayReserveInfo(OfflineRepayReserveInfo offlineRepayReserveInfo) {
		this.offlineRepayReserveInfo = offlineRepayReserveInfo;
	}

	public List<ClsTermTag> getClsTermTags() {
		return clsTermTags;
	}

	public void setClsTermTags(List<ClsTermTag> clsTermTags) {
		this.clsTermTags = clsTermTags;
	}

	public List<ClsOrderBo> getClsOrderBos() {
		return clsOrderBos;
	}

	public void setClsOrderBos(List<ClsOrderBo> clsOrderBos) {
		this.clsOrderBos = clsOrderBos;
	}

	public Account getAccount() {
		return account;
	}

	public void setAccount(Account account) {
		this.account = account;
	}

	public List<ClsTermExt> getClsTermExtList() {
		return clsTermExtList;
	}

	public void setClsTermExtList(List<ClsTermExt> clsTermExtList) {
		this.clsTermExtList = clsTermExtList;
	}
}
