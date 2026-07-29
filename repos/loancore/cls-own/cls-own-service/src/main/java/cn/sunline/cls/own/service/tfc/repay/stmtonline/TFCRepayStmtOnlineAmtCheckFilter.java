package cn.sunline.cls.own.service.tfc.repay.stmtonline;

import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.own.service.api.tfc.repay.proto.CustRepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

import java.math.BigDecimal;

/**
 * 在线还账单还款金额校验
 * @author liruilin
 *
 */
public class TFCRepayStmtOnlineAmtCheckFilter extends AbstractProcessFilter<ClsTxnContext<CustRepayStmtReq, RepayStmtResp>> {
	@Override
	public ExecuteStatus process(ClsTxnContext<CustRepayStmtReq, RepayStmtResp> context) {
		if(context.getReqInfo().getRepayAmt() == null || KcNumberUtils.leZero(context.getReqInfo().getRepayAmt())){
			RespCode.E_001.exception("还款金额必须大于0");
		}
		
		return ExecuteStatus.CONTINUE;
	}
}
