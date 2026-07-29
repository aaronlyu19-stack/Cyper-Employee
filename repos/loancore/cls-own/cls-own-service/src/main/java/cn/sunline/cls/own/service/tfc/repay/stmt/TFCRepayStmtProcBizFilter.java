package cn.sunline.cls.own.service.tfc.repay.stmt;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 按账单还款业务处理
 * @author tanghaitao
 *
 */
public class TFCRepayStmtProcBizFilter extends AbstractProcessFilter<ClsTxnContext<RepayStmtReq, RepayStmtResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private TermManager termManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<RepayStmtReq, RepayStmtResp> context) {
		RepayStmtReq req = context.getReqInfo();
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
		logger.debug("借据[{}]还第[{}]期到第[{}]期，还款金额为[{}]", info.getLoan().getBillNo(), terms.get(0).getTermNo(), terms.get(terms.size() - 1).getTermNo(), repayAmt);
		
//		 生成支付订单
		ClsOrder order = orderManager.saveOrder(info.getContr(), info.getLoan(), OrderType.REPAY_ALL, 
				repayAmt, Indicator.Y, null, null, null, req.getExTxnSeq(), info.getProcessDate());
		info.setOrder(order);
		
		// 修改order为支付中
		order.setOrderStatus(OrderStatus.J);
		order.setSendTime(context.getProcessDate());
		
		
		context.getRespInfo().setOrderId(order.getOrderId());
		
		logger.debug("还款订单{},状态{},金额{}", order.getOrderId(), order.getOrderStatus(), order.getOrderAmt());
		
		return ExecuteStatus.CONTINUE;
	}
	
}
