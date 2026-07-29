package cn.sunline.cls.own.service.tfc.repay;

import java.math.BigDecimal;

import cn.sunline.cls.base.facility.util.KcNumberUtils;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 还款金额校验
 * @author liruilin
 *
 */
public class TFCRepayAmtCheckFilter extends AbstractProcessFilter<ClsTxnContext<RepayReq, RepayResp>> {
	@Override
	public ExecuteStatus process(ClsTxnContext<RepayReq, RepayResp> context) {
		if(context.getReqInfo().getRepayAmt() == null || KcNumberUtils.leZero(context.getReqInfo().getRepayAmt())){
			RespCode.E_001.exception("还款金额必须大于0");
		}

		// 最小还款金额
		BigDecimal repayMinAmt = context.getLoanInfo().getProduct().pmtMinAmt;
		if(repayMinAmt == null || repayMinAmt.compareTo(BigDecimal.ZERO) <= 0){
			repayMinAmt = BigDecimal.ZERO;
		}
		if(context.getReqInfo().getRepayAmt().compareTo(repayMinAmt) <0){
			RespCode.E_001.exception("还款金额不能小于最小还款金额["+repayMinAmt+"]");
		}

		return ExecuteStatus.CONTINUE;
	}
}
