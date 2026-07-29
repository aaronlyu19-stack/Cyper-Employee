package cn.sunline.cls.own.service.tnt.shrink;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.ShrinkItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.TermQActionShrink;
import cn.sunline.cls.base.facility.loan.action.term.BuildHandler;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.service.comm.TrialService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tnt.proto.TNTShrinkReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTShrinkResp;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderType;

/** 
 * @author Lisy
 * @date 2017年8月24日
 * @version 1.0 
 */
@Service
public class TNTShrinkProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTShrinkReq,TNTShrinkResp>>{
	@Autowired
	private TermQActionShrink action;
	@Autowired
	private TrialService trialService;
	@Autowired
	private BuildHandler buildHandler;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTShrinkReq, TNTShrinkResp> context) {
		LoanInfo info = context.getLoanInfo();
		ClsLoan loan = info.getLoan();
		TNTShrinkReq req = context.getReqInfo();
		
		TNTShrinkResp resp = context.getRespInfo();
		resp.setRepayPrin(req.getRepayPrin());
		
		//计算手续费及减免费用
		this.calTxnFeeAmt(info,resp);
		
		BigDecimal txnFeeAmt = resp.getTxnFeeAmt();
		
		ShrinkItem attachInfo = new ShrinkItem();
		//当前期数
		attachInfo.setApplyTerm(loan.getTermNo());
		//当期利息，使用计提利息
//		BigDecimal currTermInt = info.getCurrTerm().getAcctingInt();
		
		//从下期开始变更还款计划  无计提利息
		BigDecimal currTermInt = BigDecimal.ZERO;
		attachInfo.setCurrTermInt(currTermInt);
		resp.setRepayInt(currTermInt);
		
		info.setAttachInfo(attachInfo);
		
		//实际扣款金额=还本金+还利息+还手续费
		resp.setRepayAmt(req.getRepayPrin().add(currTermInt).add(txnFeeAmt));
		
		//生成LoanReg，仅提供有用信息
		ClsLoanReg loanReg = new ClsLoanReg();
		if(req.getShrinkTerms() != null) { //缩期
			loanReg.setLoanAction(LoanAction.U);
		}else {
			loanReg.setLoanAction(LoanAction.K);
		}
		
		loanReg.setRepayMethod(loan.getRepayMethod());
		loanReg.setTxnFeeAmt(txnFeeAmt);
		info.setLoanReg(loanReg);
		
		//生成订单，仅提供有用信息
		ClsOrder order = new ClsOrder();
		order.setDealAmt(loanReg.getTxnFeeAmt().add(attachInfo.getCurrTermInt()).add(req.getRepayPrin()));
		if(req.getShrinkTerms() != null) { //缩期
			order.setOrderType(OrderType.SHORTEN);
		}else {
			order.setOrderType(OrderType.SHRINK);
		}
		
		order.setSetupDate(info.getProcessDate());
		info.setOrder(order);
		
		//缩额试算
		action.trial(info, buildHandler.getTermBuilder(loanReg.getRepayMethod(), loanReg.getLoanAction()));
				
		//查询还款计划列表并返回响应
		this.makeResp(context,resp);
						
		return ExecuteStatus.STOP;
	}
	
	private void makeResp(ClsTxnContext<TNTShrinkReq,TNTShrinkResp> context, TNTShrinkResp resp) {
		resp.setBillNo(context.getLoanInfo().getLoan().getBillNo());
		resp.setContrNo(context.getLoanInfo().getLoan().getLoanAcctNo());
		resp.setTermList(trialService.makeTermList(context.getLoanInfo()));
	}
	
	private void calTxnFeeAmt(LoanInfo info, TNTShrinkResp resp) {
		ProductSub productSub = info.getProductSub();
		ChargeFeeDef shrinkFeeDef = productSub.shrinkFeeDef;
		//计算展期手续费
		BigDecimal txnFee = RadixUtils.getRadixTotAmt(shrinkFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
				.multiply(shrinkFeeDef.chargeFeeRate).add(shrinkFeeDef.chargeFeeVal);
		
		resp.setTxnFeeAmt(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		resp.setFlexReduceAmt(BigDecimal.ZERO);
	}
}