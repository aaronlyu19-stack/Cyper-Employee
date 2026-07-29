package cn.sunline.cls.own.service.tfc.repay.offline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.attach.RepayItem;
import cn.sunline.cls.base.facility.attach.WaiveItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.manager.RepayManager;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.facility.query.RepayInquirer;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.own.service.api.tfc.repay.proto.OfflineRepayReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.cls.param.enums.RepayRegStatus;
import cn.sunline.cls.param.enums.RepayType;
import cn.sunline.cls.param.enums.TxnCode;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 离线还款 业务处理
 *
 * @author liruilin
 */
public class TFCRepayOfflineProcBizFilter extends AbstractProcessFilter<ClsTxnContext<OfflineRepayReq, RepayResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private RepayInquirer repayInquirer;
	@Autowired
	private RepayManager repayManager;
	@Autowired
	private LoadService loadService;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;
	@Autowired
    private OrderManager orderManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<OfflineRepayReq, RepayResp> context) {
		OfflineRepayReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		
		
		ClsRepayReg reg = null;
		if(req.getRepayRegId() != null){
			reg = repayInquirer.findRepayRegById(req.getRepayRegId());
		}
		
		if(reg == null ){
			// 找不到repayreg，新增
			reg = repayManager.saveRepayReg(info.getLoan(), req.getRepayAmt(), req.getCustName(), 
					req.getCorpRepay() == null ? RepayType.O : req.getCorpRepay().getBooleanValue()? RepayType.C : RepayType.O, null, Indicator.N,
							KC.threadLocal.getLoginId(), null, info.getProcessDate(), null, 
							req.getExSystem(), req.getExTxnSeq() ,null);
			reg.setTxnDate(null);
			reg.setTxnAmt(req.getRepayAmt());
		} else {
			reg.setExSystem(req.getExSystem());
			reg.setExTxnSeq(req.getExTxnSeq());
		}
		reg.setRepayRegStatus(RepayRegStatus.S);
		
		RepayItem repayItem = new RepayItem();
		if(req.getWaivedMap() != null && !req.getWaivedMap().isEmpty()){
			repayItem.setWaiveItem(WaiveItem.getInstance(req.getWaivedMap()));
		}
		repayItem.setBankFlowNo(req.getBankFlowNo());
		reg.setAttachInfo(KC.json.serializerNoNull(repayItem));
		info.setRepayReg(reg);
		
		
		
		//还款交易入账
		loadService.retrieveTermAndTermFee(context, context.getLoanInfo().getLoan().getBillNo());
		
		DepositPostMethod postMethod = req.getDepositPostMethod();
		if(postMethod == null){
			postMethod = DepositPostMethod.D;
		}

		// 离线还款指定溢缴款入账方式
		TxnCode txnCd = null;
        OrderType orderType = null;
		if(postMethod == DepositPostMethod.C){
			txnCd = TxnCode.T807;
            orderType = OrderType.REPAY_CURR;
		}else if(postMethod == DepositPostMethod.A){
			txnCd = TxnCode.T808;
            orderType = OrderType.REPAY_ALL;
		}else if(postMethod == DepositPostMethod.D){
			txnCd = TxnCode.T806;
            orderType = OrderType.REPAY_DEPOSIT;
		}else{
			RespCode.E_001.exception("传入参数[DepositPostMethod]不正确");
		}
		
		info.setPostMethod(postMethod);

		// 生成支付订单
		ClsOrder order = orderManager.updateOrder(info.getContr(), info.getLoan(), orderType,
				req.getRepayAmt(), Indicator.N, req.getTerminalType(), req.getExTxnSeq(), req.getExSystem(), info.getProcessDate());
		info.setOrder(order);


		reg = repayManager.updateRepayReg(reg, order.getOrderId());
		info.setRepayReg(reg);

		// 生成交易入账
		txnManager.postingTxn(context.getLoanInfo(), context.getLoanInfo().getOrder(), null, txnCd, req.getRepayAmt());
		
		// 更新loan
		loanManager.statLoan(context.getLoanInfo());
		logger.debug("合同[{}]的借款[{}]离线还款，还款金额[{}]，交易码[{}]", info.getContr().getLoanAcctNo(), info.getLoan().getBillNo(), req.getRepayAmt(), txnCd);


		context.getRespInfo().setOrderId(order.getOrderId());
		return ExecuteStatus.CONTINUE;
	}
	
}
