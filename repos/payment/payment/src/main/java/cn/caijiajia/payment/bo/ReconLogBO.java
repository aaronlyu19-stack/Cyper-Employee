package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.common.resp.UsrpayReconciliationInfoResp;
import cn.caijiajia.payment.repository.dto.ReconciliationLog;

import java.util.Date;
import java.util.List;

/**
 * 对账日志BO类
 * <p>Title:ReconLogBO </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author chencheng
 * @date 2017年2月8日下午4:25:16
 */
public class ReconLogBO {

	//汇总日志
	private UsrpayReconciliationInfoResp reconciliationInfo;

	//明细
	private List<ReconciliationLog> detialLogs;

	//对账时间
	private Date reconDate;

	//订单时间
	private Date merchDate;

	//渠道
	private String channel;

	public List<ReconciliationLog> getDetialLogs() {
		return detialLogs;
	}

	public void setDetialLogs(List<ReconciliationLog> detialLogs) {
		this.detialLogs = detialLogs;
	}

	public Date getReconDate() {
		return reconDate;
	}

	public void setReconDate(Date reconDate) {
		this.reconDate = reconDate;
	}

	public Date getMerchDate() {
		return merchDate;
	}

	public void setMerchDate(Date merchDate) {
		this.merchDate = merchDate;
	}

	public String getChannel() {
		return channel;
	}

	public void setChannel(String channel) {
		this.channel = channel;
	}

	public UsrpayReconciliationInfoResp getReconciliationInfo() {
		return reconciliationInfo;
	}

	public void setReconciliationInfo(UsrpayReconciliationInfoResp reconciliationInfo) {
		this.reconciliationInfo = reconciliationInfo;
	}

}
