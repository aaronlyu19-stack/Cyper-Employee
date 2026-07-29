package cn.sunline.cls.own.service.tfm.loanextend;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.SYSTEM;
import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.ExtendItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/** 
 * 展期接口-业务处理
 * 
 * @author Lisy
 * @version 1.0 
 */
@Service
public class TFMLoanExtendProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFMLoanExtendReq,TFMLoanExtendResp>>{
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private TermManager termManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFMLoanExtendReq, TFMLoanExtendResp> context) {
		LoanInfo info = context.getLoanInfo();
		/**
		 * 展期调用台账处理，获取展期前原数据
		 */
		ClsLoan loan1 = loanInquirer.findLoanByBillNo(info.getBillNo());
		ClsLoan preLoan = new ClsLoan();
		preLoan.fillValueFromBO(loan1.toBO());
		Map<String,Map<String,ClsLoan>> trialMap = new HashMap<>();
		Map<String,ClsLoan> loanMap = new HashMap<>();
		loanMap.put(String.valueOf(preLoan.getBillNo()), preLoan);
		trialMap.put(String.valueOf(preLoan.getBillNo()), loanMap);
		List<ClsTerm> preTerm = loanInquirer.findTermByBillNo(info.getBillNo());
		Map<String, Map<String, ClsTerm>> mapInfo = new HashMap<>();
		Map<String, ClsTerm> map = new HashMap<>();
		for(ClsTerm term : preTerm){
			ClsTerm term1 = new ClsTerm();
			map.put(String.valueOf(term.getTermNo()), term1.fillValueFromBO(term.toBO()));
		}
		mapInfo.put(preLoan.getBillNo(), map);
		context.setMapInfo(mapInfo);
		context.setTrialMap(trialMap);
		
		
		Product product = info.getProduct();
		ClsLoan loan = info.getLoan();
		TFMLoanExtendReq req = context.getReqInfo();
		//是否需要审核
		Boolean isNeedAudit = null == product.isExtendAudit ? false : product.isExtendAudit.getBooleanValue();
		
		ExtendItem attachInfo = new ExtendItem();
		attachInfo.setApplyExtendTerm(req.getApplyExtendTerm());
		info.setAttachInfo(attachInfo);
		
		TFMLoanExtendResp resp = context.getRespInfo();
		resp.setBillNo(loan.getBillNo());
		resp.setContrNo(loan.getLoanAcctNo());
		
		//计算手续费及减免费用
		this.calTxnFeeAmt(info,resp);
		
		BigDecimal txnFeeAmt = resp.getTxnFee();
		
		//生成LoanReg
		ClsLoanReg loanReg = loanManager.saveLoanReg(info.getContr(), info.getLoan(),LoanAction.E,txnFeeAmt,
				null, null, null,
				info.getProduct().isExtendAudit, attachInfo, info);
		
		//需要审批，则退出流程
		if(isNeedAudit){
			loanReg.setOrderId("-1");
			return ExecuteStatus.STOP;
		}else{
			//不需要审批，且订单金额>0，则生成订单
			if(txnFeeAmt.compareTo(BigDecimal.ZERO)>0){
				ClsOrder order = orderManager.saveOrder(info.getContr(), loan, OrderType.EXTEND, txnFeeAmt,  
						Indicator.Y, TERMINAL_TYPE_CLS,"-1",SYSTEM, SimpleUUIDUtils.generator(), info.getProcessDate());
				order.setOrderStatus(OrderStatus.J);
				order.setSendTime(context.getProcessDate());
				loanReg.setOrderId(order.getOrderId());
				
				info.setOrder(order);
				return ExecuteStatus.CONTINUE;
			}else{
				//订单金额<=0，直接做展期
//				loanActionHandler.processAction(info, false);
				actionHandler.excute(context.getLoanInfo());
				
				//重新计算逾期信息
//				loanManager.statLoan(info);
//				loanReg.setLoanRegStatus(LoanRegStatus.S);
//				loanReg.setActionDate(info.getProcessDate());
				
				//展期完成，退出流程
				return ExecuteStatus.STOP;
			}
		}
	}

	private void calTxnFeeAmt(LoanInfo info, TFMLoanExtendResp resp) {
		ProductSub productSub = info.getProductSub();
		ChargeFeeDef extendFeeDef = productSub.extendFeeDef;
		//计算展期手续费
		BigDecimal txnFee = RadixUtils.getRadixTotAmt(extendFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
				.multiply(extendFeeDef.chargeFeeRate).add(extendFeeDef.chargeFeeVal);
		
		resp.setTxnFee(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		resp.setFlexReduceFee(BigDecimal.ZERO);
	}
}