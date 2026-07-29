package cn.sunline.cls.own.service.tnt.cycleday;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.attach.CycleDayChangeItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.TermQActionCycleDay;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.service.comm.TrialService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.own.service.api.tnt.proto.TNTCycleDayReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTCycleDayResp;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * @author Lisy
 * @version 1.0
 */
public class TNTCycleDayProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTCycleDayReq, TNTCycleDayResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private TermQActionCycleDay action;
	@Autowired
	private TrialService trialService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNTCycleDayReq, TNTCycleDayResp> context) {
		LoanInfo info = context.getLoanInfo();
		ClsLoan loan = info.getLoan();
		TNTCycleDayReq req = context.getReqInfo();

		TNTCycleDayResp resp = context.getRespInfo();

		//计算手续费及减免费用
		this.calTxnFeeAmt(info, resp);

		BigDecimal txnFeeAmt = resp.getTxnFeeAmt();

		CycleDayChangeItem attachInfo = new CycleDayChangeItem();
		attachInfo.setNewCycleDay(req.getNewCycleDay());
		info.setAttachInfo(attachInfo);

		//生成LoanReg，只提供有用信息
		ClsLoanReg loanReg = new ClsLoanReg();
		loanReg.setLoanAction(LoanAction.C);
		loanReg.setRepayMethod(loan.getRepayMethod());
		loanReg.setTxnFeeAmt(txnFeeAmt);
		info.setLoanReg(loanReg);

		//还款日变更试算
		action.excute(info, null);

		//查询还款计划列表并返回响应
		this.makeResp(context, resp);

		return ExecuteStatus.STOP;
	}

	private void makeResp(ClsTxnContext<TNTCycleDayReq, TNTCycleDayResp> context, TNTCycleDayResp resp) {
		resp.setBillNo(context.getLoanInfo().getLoan().getBillNo());
		resp.setContrNo(context.getLoanInfo().getLoan().getLoanAcctNo());
		resp.setTermList(trialService.makeTermList(context.getLoanInfo()));
		resp.setNextCycleDay(KC.date.format(context.getLoanInfo().getLoan().getNextCycleDate(), KC.datetimePattern.DATE));
	}

	private void calTxnFeeAmt(LoanInfo info, TNTCycleDayResp resp) {
		ProductSub productSub = info.getProductSub();
		ChargeFeeDef cycleDayChangeFeeDef = productSub.cycleDayChangeFeeDef;
		//计算展期手续费
		BigDecimal txnFee = RadixUtils.getRadixTotAmt(cycleDayChangeFeeDef.chargeFeeRadix, info.getLoan(), info.getTermList())
				.multiply(cycleDayChangeFeeDef.chargeFeeRate).add(cycleDayChangeFeeDef.chargeFeeVal);

		resp.setTxnFeeAmt(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		resp.setFlexReduceAmt(BigDecimal.ZERO);
	}
}