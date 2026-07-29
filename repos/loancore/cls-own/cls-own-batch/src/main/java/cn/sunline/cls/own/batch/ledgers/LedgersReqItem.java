package cn.sunline.cls.own.batch.ledgers;

import java.io.Serializable;
import java.util.List;

import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanLog;

/**
 * 
 * @author ly
 *
 */
public class LedgersReqItem implements Serializable {
	private static final long serialVersionUID = 1L;

	private List<SelfStageOrder> unSelfStageOrdersList;

	private List<ClsLoanLog> unLedgerList;

	private List<FailLedgerItem> failLedgerItemList;

	public List<SelfStageOrder> getUnSelfStageOrdersList() {
		return unSelfStageOrdersList;
	}

	public void setUnSelfStageOrdersList(List<SelfStageOrder> unSelfStageOrdersList) {
		this.unSelfStageOrdersList = unSelfStageOrdersList;
	}

	public List<ClsLoanLog> getUnLedgerList() {
		return unLedgerList;
	}

	public void setUnLedgerList(List<ClsLoanLog> unLedgerList) {
		this.unLedgerList = unLedgerList;
	}

	public List<FailLedgerItem> getFailLedgerItemList() {
		return failLedgerItemList;
	}

	public void setFailLedgerItemList(List<FailLedgerItem> failLedgerItemList) {
		this.failLedgerItemList = failLedgerItemList;
	}

	

}
