package cn.sunline.cls.own.service.tfc.repay.term;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.RepayManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.cls.param.enums.RepayType;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 按期离线还款业务处理
 * @author liruilin
 *
 */
public class TFCRepayTermOfflineProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TermRepayReq, RepayResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private RepayManager repayManager;
	@Autowired
	private TermManager termManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TermRepayReq, RepayResp> context) {
		TermRepayReq req = context.getReqInfo();
		RepayResp resp = context.getRespInfo();
		LoanInfo info = context.getLoanInfo();
		
		// 计算还款金额
		BigDecimal repayAmt = BigDecimal.ZERO;
		List<ClsTerm> terms = context.getLoanInfo().getTermList();
		for (ClsTerm term : terms) {
			if(term.getTermStatus().isXfr()){
				repayAmt = repayAmt.add(termManager.getTermBalWithAcru(term, info.getProcessDate()));
			} else {
				repayAmt = repayAmt.add(term.getSchdAmt());
			}
		}
		logger.debug("借据[{}]离线还第[{}]期到第[{}]期，还款金额为[{}]", info.getLoan().getBillNo(), terms.get(0).getTermNo(), terms.get(terms.size() - 1).getTermNo(), repayAmt);
		
		// 保存reg
		ClsRepayReg reg = repayManager.saveRepayReg(info.getLoan(), repayAmt, null,
				RepayType.O, null, Indicator.N, 
						KC.threadLocal.getLoginId(), null, info.getProcessDate(), null, 
						req.getExSystem(), req.getExTxnSeq() ,null);
		reg.setTxnDate(info.getProcessDate());
		reg.setTxnAmt(req.getRepayAmt());
		reg.setRepayRegStatus(RepayRegStatus.S);
		info.setRepayReg(reg);
		
		info.setPostMethod(DepositPostMethod.A);
		
		// 离线还款 直接出交易分配
		txnManager.postingTxn(info, null, null, TxnCode.T808, repayAmt);
		
		// 更新loan
		loanManager.statLoan(context.getLoanInfo());
		
		resp.setRepayAmt(repayAmt);
		return ExecuteStatus.CONTINUE;
	}
	
}
