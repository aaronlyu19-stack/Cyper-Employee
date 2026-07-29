package cn.sunline.cls.own.service.tnt.loanextend;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.ExtendItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.loan.action.term.BuildHandler;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.service.comm.TrialService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.own.service.api.tnt.proto.TNTLoanExtendReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTLoanExtendResp;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/** 
 * 展期试算-业务处理
 * 
 * @author Lisy
 * @version 1.0 
 */
@Service
public class TNTLoanExtendProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTLoanExtendReq,TNTLoanExtendResp>>{
	@Autowired
	private TrialService trialService;
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private BuildHandler buildHandler;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTLoanExtendReq, TNTLoanExtendResp> context) {
		LoanInfo info = context.getLoanInfo();
		ClsLoan loan = info.getLoan();
		TNTLoanExtendReq req = context.getReqInfo();
		
		ExtendItem attachInfo = new ExtendItem();
		attachInfo.setApplyExtendTerm(req.getApplyExtendTerm());
		info.setAttachInfo(attachInfo);
		
		TNTLoanExtendResp resp = context.getRespInfo();
		
		//计算手续费及减免费用
		this.calTxnFeeAmt(info,resp);
		
		BigDecimal txnFeeAmt = resp.getTxnFeeAmt();
		
		//生成LoanReg，只提供有用信息
		ClsLoanReg loanReg = new ClsLoanReg();
		loanReg.setLoanAction(LoanAction.E);
		loanReg.setRepayMethod(loan.getRepayMethod());
		loanReg.setTxnFeeAmt(txnFeeAmt);
		info.setLoanReg(loanReg);
		
		//展期试算
//		loanActionHandler.processAction(info, true);
		actionHandler.trial(context.getLoanInfo(), buildHandler.getTermBuilder(context.getLoanInfo().getLoanReg().getRepayMethod(), context.getLoanInfo().getLoanReg().getLoanAction()));
		
		//查询还款计划列表并返回响应
		this.makeResp(context,resp);
				
		return ExecuteStatus.STOP;
	}
	
	private void makeResp(ClsTxnContext<TNTLoanExtendReq, TNTLoanExtendResp> context, TNTLoanExtendResp resp) {
		resp.setBillNo(context.getLoanInfo().getLoan().getBillNo());
		resp.setContrNo(context.getLoanInfo().getLoan().getLoanAcctNo());
		resp.setTermList(trialService.makeTermList(context.getLoanInfo()));
	}

	private void calTxnFeeAmt(LoanInfo info, TNTLoanExtendResp resp) {
		ProductSub productSub = info.getProductSub();
		ChargeFeeDef extendFeeDef = productSub.extendFeeDef;
		//计算展期手续费
		BigDecimal txnFee = RadixUtils.getRadixTotAmt(extendFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
				.multiply(extendFeeDef.chargeFeeRate).add(extendFeeDef.chargeFeeVal);
		
		resp.setTxnFeeAmt(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		resp.setFlexReduceAmt(BigDecimal.ZERO);
	}
}
