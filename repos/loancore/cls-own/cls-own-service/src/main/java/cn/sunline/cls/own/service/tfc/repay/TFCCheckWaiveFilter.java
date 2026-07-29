package cn.sunline.cls.own.service.tfc.repay;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.own.service.api.tfc.WaiveAble;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.RespCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.Map.Entry;

import static cn.sunline.cls.param.constants.BucketConstants.allowWaiveBnpGroup;
import static cn.sunline.cls.param.constants.BucketConstants.bnpNameMap;

/**
 * 减免检查
 *
 * @author liruilin
 */
public class TFCCheckWaiveFilter extends AbstractProcessFilter<ClsTxnContext<ReqInfo, RespInfo>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private LoanManager loanManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<ReqInfo, RespInfo> context) {
		ReqInfo req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		if (!(req instanceof WaiveAble)) {
			RespCode.E_002.exception("该交易不支持减免");
		}
		WaiveAble waiveReq = (WaiveAble) req;

		if (waiveReq.getWaivedMap() != null) {
			for (Entry<String, BigDecimal> entry : waiveReq.getWaivedMap().entrySet()) {
				BigDecimal waiveAmt = entry.getValue() == null ? BigDecimal.ZERO : entry.getValue();
				// 减免类型校验
				if (!allowWaiveBnpGroup.contains(entry.getKey())) {
					RespCode.E_001.exception("[" + bnpNameMap.get(entry.getKey()) + "]不允许减免");
				}
				// 减免金额校验
				BigDecimal overdueAmt = loanManager.getOverDueBnpGroupAmt(info.getLoan(), info.getTermList(), info.getTermFeeMap(), entry.getKey(), true, info.getProcessDate());
				if (waiveAmt.compareTo(overdueAmt) > 0) {
					logger.debug("减免金额[{}]，逾期金额[{}]", waiveAmt, overdueAmt);
					RespCode.E_001.exception(bnpNameMap.get(entry.getKey()) + "减免金额超过逾期金额");
				}
			}
		}
		return ExecuteStatus.CONTINUE;
	}

}
