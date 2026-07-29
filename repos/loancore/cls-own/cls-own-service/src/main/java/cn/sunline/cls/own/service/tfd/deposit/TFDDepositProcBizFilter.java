package cn.sunline.cls.own.service.tfd.deposit;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/**
 * 溢缴款转出接口
 * Part2 组装返回报文
 * @author chenpengyu 13526652680
 * 2017年4月19日 下午2:24:56
 */
public class TFDDepositProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFDDepositReq, TFDDepositResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private OrderManager orderManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDDepositReq, TFDDepositResp> context) {
		TFDDepositReq req = context.getReqInfo();
		LoanInfo loanInfo = context.getLoanInfo();
		
		ClsLoanAcct contr = loanInfo.getContr();
		ClsLoan loan = loanInfo.getLoan();
		
		ClsOrder order = orderManager.saveOrder(contr, loan, OrderType.DEPOSIT, req.getAmount(), Indicator.Y,
				req.getTerminalType(), "-1", req.getExSystem(), req.getExTxnSeq(), context.getProcessDate());
		
		// 修改order为支付中
		order.setOrderStatus(OrderStatus.J);
		order.setSendTime(context.getProcessDate());
		
		logger.debug("溢缴款订单:[{}],状态:[{}],金额:[{}]", order.getOrderId(), order.getOrderStatus(), order.getOrderAmt());
		
		loanInfo.setOrder(order);
		
		TFDDepositResp resp = context.getRespInfo();
		resp.setContrNo(loan.getLoanAcctNo());
		resp.setAmount(req.getAmount());
		resp.setBillNo(loan.getBillNo());
		resp.setOrderId(order.getOrderId().toString());
		context.setRespInfo(resp);
		
		return ExecuteStatus.CONTINUE;
	}
	
}
