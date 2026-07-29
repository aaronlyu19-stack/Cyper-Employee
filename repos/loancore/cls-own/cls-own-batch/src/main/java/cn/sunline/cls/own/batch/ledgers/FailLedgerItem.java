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
public class FailLedgerItem implements Serializable {

	private static final long serialVersionUID = 1L;

	private List<SelfStageOrder> failSelfStageOrdersList;

	private ClsLoanLog failLoanLog;

	public List<SelfStageOrder> getFailSelfStageOrdersList() {
		return failSelfStageOrdersList;
	}

	public void setFailSelfStageOrdersList(List<SelfStageOrder> failSelfStageOrdersList) {
		this.failSelfStageOrdersList = failSelfStageOrdersList;
	}

	public ClsLoanLog getFailLoanLog() {
		return failLoanLog;
	}

	public void setFailLoanLog(ClsLoanLog failLoanLog) {
		this.failLoanLog = failLoanLog;
	}

}
