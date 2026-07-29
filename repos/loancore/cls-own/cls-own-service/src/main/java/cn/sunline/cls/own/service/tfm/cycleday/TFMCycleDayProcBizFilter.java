package cn.sunline.cls.own.service.tfm.cycleday;

import static cn.sunline.cls.base.facility.constants.Constants.RESULT_SCALE;
import static cn.sunline.cls.base.facility.constants.Constants.ROUNDING_MODE;
import static cn.sunline.cls.base.facility.constants.Constants.SYSTEM;
import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.attach.CycleDayChangeItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.util.RadixUtils;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.def.loan.fee.ChargeFeeDef;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 变更账单日-业务处理
 *
 * @author Lisy
 * @version 1.0
 */
public class TFMCycleDayProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFMCycleDayReq, TFMCycleDayResp>> {
	Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private ActionHandler actionHandler;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFMCycleDayReq, TFMCycleDayResp> context) {
		LoanInfo info = context.getLoanInfo();
		Product pd = info.getProduct();
		ClsLoan loan = info.getLoan();
		TFMCycleDayReq req = context.getReqInfo();
		TFMCycleDayResp resp = context.getRespInfo();

		//计算手续费及减免费用
		this.calTxnFeeAmt(info, resp);

		BigDecimal txnFeeAmt = resp.getTxnFee();

		resp.setBillNo(req.getBillNo());
		resp.setContrNo(info.getLoan().getLoanAcctNo());

		Boolean isNeedAudit = pd.isCycleDayChangeAudit.getBooleanValue();

		CycleDayChangeItem attachInfo = new CycleDayChangeItem();
		attachInfo.setNewCycleDay(req.getNewCycleDay());
		info.setAttachInfo(attachInfo);

		ClsLoanReg loanReg = loanManager.saveLoanReg(info.getContr(), loan,
				LoanAction.C, txnFeeAmt, null, null, null, isNeedAudit ? Indicator.Y : Indicator.N, attachInfo, info);

		//需要审批
		if (isNeedAudit) {
			return ExecuteStatus.STOP;
		} else {
			//不需要审批，且订单金额>0，则生成订单
			if (txnFeeAmt.compareTo(BigDecimal.ZERO) > 0) {
				ClsOrder order = orderManager.saveOrder(info.getContr(), loan, OrderType.CYCLE_DAY, txnFeeAmt, Indicator.Y, TERMINAL_TYPE_CLS, null, SYSTEM, SimpleUUIDUtils.generator(), info.getProcessDate());
				order.setOrderStatus(OrderStatus.J);
				order.setSendTime(context.getProcessDate());
				loanReg.setOrderId(order.getOrderId());

				info.setOrder(order);
				return ExecuteStatus.CONTINUE;
			} else {
				//订单金额<=0，直接做变更账单日
				loanReg.setLoanRegStatus(LoanRegStatus.S);
				loanReg.setActionDate(info.getProcessDate());

//				loanActionHandler.processAction(info, false);

				actionHandler.excute(info);

				resp.setNextCycleDay(KC.date.format(info.getLoan().getNextCycleDate(), KC.datetimePattern.DATE));

				//展期完成，退出流程
				return ExecuteStatus.STOP;
			}
		}
	}

	private void calTxnFeeAmt(LoanInfo info, TFMCycleDayResp resp) {
		ProductSub productSub = info.getProductSub();
		ChargeFeeDef cycleDayChangeFeeDef = productSub.cycleDayChangeFeeDef;
		//计算展期手续费
		BigDecimal txnFee = RadixUtils.getRadixTotAmt(cycleDayChangeFeeDef.chargeFeeRadix, info.getLoan(), info.getTermList())
				.multiply(cycleDayChangeFeeDef.chargeFeeRate).add(cycleDayChangeFeeDef.chargeFeeVal);

		resp.setTxnFee(txnFee.setScale(RESULT_SCALE, ROUNDING_MODE));
		resp.setFlexReduceFee(BigDecimal.ZERO);
	}
}
