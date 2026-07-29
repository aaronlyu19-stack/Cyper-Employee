package cn.sunline.cls.base.service.context.stmt;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.*;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 交易上下文
 *
 * @author mengfs
 */
public class ClsStmtDetailContext<Q extends ReqInfo, P extends RespInfo> extends ClsTxnContext<ReqInfo, RespInfo> {

	/**
	 * 分期标签集合
	 * key: 分期号
	 */
	private Map<String, List<ClsTermTag>> termTagMap = new HashMap<>();
	/**
	 * 分期扩展集合
	 * key: 分期号
	 */
	private Map<String, ClsTermExt> termExtMap = new HashMap<>();
	/**
	 * 账单集合
	 * key: loanAcctNo + stmtNo
	 */
	private Map<String, ClsStmt> stmtMap = new HashMap<>();
	/**
	 * 账单集合
	 * key: loanAcctNo + stmtNo
	 */
	private Map<String, List<ClsTerm>> termMap = new HashMap<>();

	@Override
	public Q getReqInfo() {
		return (Q) super.getReqInfo();
	}

	@SuppressWarnings("unchecked")
	@Override
	public P getRespInfo() {
		return (P) super.getRespInfo();
	}

	public Map<String, List<ClsTermTag>> getTermTagMap() {
		return termTagMap;
	}

	public void setTermTagMap(Map<String, List<ClsTermTag>> termTagMap) {
		this.termTagMap = termTagMap;
	}

	public Map<String, ClsTermExt> getTermExtMap() {
		return termExtMap;
	}

	public void setTermExtMap(Map<String, ClsTermExt> termExtMap) {
		this.termExtMap = termExtMap;
	}

	public Map<String, ClsStmt> getStmtMap() {
		return stmtMap;
	}

	public void setStmtMap(Map<String, ClsStmt> stmtMap) {
		this.stmtMap = stmtMap;
	}

	public Map<String, List<ClsTerm>> getTermMap() {
		return termMap;
	}

	public void setTermMap(Map<String, List<ClsTerm>> termMap) {
		this.termMap = termMap;
	}

}
