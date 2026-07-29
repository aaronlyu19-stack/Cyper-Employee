package cn.sunline.cls.own.service.tnt.loanreturn;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.ReturnItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.loan.action.term.BuildHandler;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.service.comm.TrialService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.own.service.api.tnt.proto.TNTReturnReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTReturnResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/** 
 * 退货试算接口
 * 
 * @author Lisy
 * @date 2017年3月21日
 * @version 1.0 
 */
@Service
public class TNTReturnProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TNTReturnReq, TNTReturnResp>>{
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private BuildHandler buildHandler;
	@Autowired
	private TrialService trialService;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTReturnReq, TNTReturnResp> context) {
		LoanInfo info = context.getLoanInfo();
		
		TNTReturnReq req = context.getReqInfo();
		TNTReturnResp resp = context.getRespInfo();
		
		//AttachInfo
		ReturnItem item = new ReturnItem();
		item.setReturnAmt(req.getReturnAmt());
		info.setAttachInfo(item);
		
		//新建LoanReg，无事务，仅提供有用的信息
		ClsLoanReg loanReg = new ClsLoanReg();
		loanReg.setLoanAction(LoanAction.R);
		loanReg.setRepayMethod(info.getLoan().getRepayMethod());
		info.setLoanReg(loanReg);
		
		this.getTxnAmt(context);
		
		//退货入账顺序：到期本金->未到期本金
		//如果退货金额>=剩余本金，则[全额退货]，退货金额-剩余本金的剩余金额，进行还款分配到期的Term的欠款；
		//如果退还金额<剩余本金，则[部分退货]，将剩余本金进行缩额；手续费、利息等均按剩余本金计算
		//考虑溢缴款 TODO
//		loanRegHandler.processAction(info, true);
		actionHandler.trial(info, buildHandler.getTermBuilder(info.getLoanReg().getRepayMethod(), info.getLoanReg().getLoanAction()));
		
		//查询还款计划列表并返回响应
		this.makeResp(context,resp);
		
		return ExecuteStatus.CONTINUE;
	}

	// 设置响应
	private void makeResp(ClsTxnContext<TNTReturnReq, TNTReturnResp> context, TNTReturnResp tntReturnResp) {
		LoanInfo loanInfo = context.getLoanInfo();
		
		tntReturnResp.setContrNo(loanInfo.getLoan().getLoanAcctNo());
		tntReturnResp.setBillNo(loanInfo.getLoan().getBillNo());
		
		tntReturnResp.setTxnFeeAmt(context.getLoanInfo().getLoanReg().getTxnFeeAmt());
		//新还款计划列表
		tntReturnResp.setNewScheduleList(trialService.trailNewSchedule( loanInfo.getProduct(), loanInfo.getTermMap(), loanInfo.getTermFeeMap(),loanInfo.getLoanFeeDefList()));
	}

	private void getTxnAmt(ClsTxnContext<TNTReturnReq, TNTReturnResp> context) {
		LoanInfo info = context.getLoanInfo();
		
		BigDecimal txnFee = BigDecimal.ZERO;
		
		ProductSub productSub = info.getProductSub();
		
		Product product = info.getProduct();
		
		ChargeFeeDef returnFeeDef = productSub.returnFeeDef;
		
		ClsLoan loan = info.getLoan();
		
		if(KC.date.daysBetween(loan.getSetupDate(),info.getProcessDate())<=product.returnForFreeDays){
			logger.debug("退货免手续费天数内，免除手续费");
		}else{
			txnFee = RadixUtils.getRadixTotAmt(returnFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
					.multiply(returnFeeDef.chargeFeeRate).add(returnFeeDef.chargeFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
		}
		
		ReturnItem item = (ReturnItem)info.getAttachInfo();
		item.setFlexReduceAmt(BigDecimal.ZERO);
		context.getRespInfo().setFlexReduceAmt(BigDecimal.ZERO);
		
		info.getLoanReg().setTxnFeeAmt(txnFee);
	}
}
