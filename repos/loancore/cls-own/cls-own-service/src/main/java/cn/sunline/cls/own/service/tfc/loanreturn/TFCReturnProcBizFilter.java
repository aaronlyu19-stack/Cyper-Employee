package cn.sunline.cls.own.service.tfc.loanreturn;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.ReturnItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCReturnReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCReturnResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/** 
 * 退货-业务处理
 * 
 * @author Lisy
 * @date 2017年3月20日
 * @version 1.0 
 */
@Service
public class TFCReturnProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFCReturnReq, TFCReturnResp>>{
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private LoanManager loanManager;

	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	private void getTxnAmt(ClsTxnContext<TFCReturnReq, TFCReturnResp> context) {
		LoanInfo info = context.getLoanInfo();
		ClsLoan loan = info.getLoan();
		
		Product product = info.getProduct();
		
		ProductSub productSub = info.getProductSub();
		
		ChargeFeeDef returnFeeDef = productSub.returnFeeDef;
		
		BigDecimal txnFee = BigDecimal.ZERO;
		
		if(KC.date.daysBetween(loan.getSetupDate(),info.getProcessDate())<=product.returnForFreeDays){
			logger.debug("退货免手续费天数内，免除手续费");
		}else{
			txnFee = RadixUtils.getRadixTotAmt(returnFeeDef.chargeFeeRadix, info.getLoan(),info.getTermList())
					.multiply(returnFeeDef.chargeFeeRate).add(returnFeeDef.chargeFeeVal).setScale(RESULT_SCALE, ROUNDING_MODE);
		}
		
		info.getLoanReg().setTxnFeeAmt(txnFee);
	}
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCReturnReq, TFCReturnResp> context) {

		LoanInfo info = context.getLoanInfo();
		
		// 保存商户交易流水信息
		
		ClsLoan loan = context.getLoanInfo().getLoan();
		
		//保存AttachInfo
//		ReturnItem item = this.makeReturnItem(req);
//		info.setAttachInfo(item);
		
		//生成loanReg信息
		loanManager.saveLoanReg(info.getContr(), loan, LoanAction.R, BigDecimal.ZERO, null, null, null, Indicator.N, new ReturnItem(), info);
		
		this.getTxnAmt(context);

		TFCReturnResp resp = context.getRespInfo();
		resp.setBillNo(context.getLoanInfo().getLoan().getBillNo());
		resp.setContrNo(context.getLoanInfo().getContr().getLoanAcctNo());
		resp.setReturnTxnFee(context.getLoanInfo().getLoanReg().getTxnFeeAmt());

		// 存在处理中订单，则状态为处理中，等待入账
		if (orderManager.hasJourneyOrder(loan.getBillNo()) ||
				// 退货的reg必定是在途的
				loanInquirer.findLoanRegOnJourney(loan.getBillNo()).size() > 1) {
			info.getLoanReg().setLoanRegStatus(LoanRegStatus.F);
			return ExecuteStatus.CONTINUE;
		}

		//如果不需要审批，直接退货
		// if (!info.getProduct().isReturnAudit.getBooleanValue()) {

			//退货入账顺序：到期本金->未到期本金
			//如果退货金额>=剩余本金，则[全额退货]，退货金额-剩余本金的剩余金额，进行还款分配到期的Term的欠款；
			//如果退还金额<剩余本金，则[部分退货]，将剩余本金进行缩额；手续费、利息等均按剩余本金计算
			actionHandler.excute(info);

			//修改商品退货状态
			// for(ClsShoppingItem shoppingItem : context.getShoppingItems()){
			// 	shoppingItem.setItemStatus(ItemStatus.R);
			// }
		// }
		return ExecuteStatus.CONTINUE;
	}


}
