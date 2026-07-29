package cn.sunline.cls.own.service.tfc.shrink;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.SYSTEM;
import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.ShrinkItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkReq;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/** 
 * @author Lisy
 * @version 1.0 
 */
@Service
public class TFCShrinkProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFCShrinkReq,TFCShrinkResp>>{
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private OrderManager orderManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCShrinkReq, TFCShrinkResp> context) {
		LoanInfo info = context.getLoanInfo();
		Product product = info.getProduct();
		ClsLoan loan = info.getLoan();
		TFCShrinkReq req = context.getReqInfo();
		//是否需要审核
		Boolean isNeedAudit = null == product.isShrinkAudit ? false : product.isShrinkAudit.getBooleanValue();
		
		TFCShrinkResp resp = context.getRespInfo();
		resp.setBillNo(loan.getBillNo());
		resp.setContrNo(loan.getLoanAcctNo());
		resp.setRepayPrin(req.getRepayPrin());
		
		//计算手续费及减免费用
		this.calTxnFeeAmt(info,resp);
		
		BigDecimal txnFeeAmt = resp.getRepayTxnFee();
		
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
		
		//生成LoanReg
		ClsLoanReg loanReg = loanManager.saveLoanReg(info.getContr(), info.getLoan(),LoanAction.E,txnFeeAmt,
				null, null, null,
				info.getProduct().isShrinkAudit, attachInfo, info);
		
		//需要审批，则退出流程
		if(isNeedAudit){
			// loanReg.setOrderId(new Long(-1));
			return ExecuteStatus.STOP;
		}else{
			ClsOrder order;
			if(req.getShrinkTerms() != null) { //缩期
				 order = orderManager.saveOrder(info.getContr(), loan, OrderType.SHORTEN, resp.getRepayAmt(),
						Indicator.Y, TERMINAL_TYPE_CLS, "-1", SYSTEM, SimpleUUIDUtils.generator(), info.getProcessDate());
				
			}else {
				 order = orderManager.saveOrder(info.getContr(), loan, OrderType.SHRINK, resp.getRepayAmt(),
						Indicator.Y, TERMINAL_TYPE_CLS, "-1", SYSTEM, SimpleUUIDUtils.generator(), info.getProcessDate());
			}
			
		
			order.setOrderStatus(OrderStatus.J);
			order.setSendTime(context.getProcessDate());
			loanReg.setOrderId(order.getOrderId());

			info.setOrder(order);
			return ExecuteStatus.CONTINUE;
		}
	}
	
	private void calTxnFeeAmt(LoanInfo info, TFCShrinkResp resp) {
		ProductSub productSub = info.getProductSub();
		ChargeFeeDef shrinkFeeDef = productSub.shrinkFeeDef;
		//计算展期手续费
		BigDecimal txnFee = RadixUtils.getRadixTotAmt(shrinkFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
				.multiply(shrinkFeeDef.chargeFeeRate).add(shrinkFeeDef.chargeFeeVal);
		
		resp.setRepayTxnFee(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		resp.setFlexReduceFee(BigDecimal.ZERO);
	}
}