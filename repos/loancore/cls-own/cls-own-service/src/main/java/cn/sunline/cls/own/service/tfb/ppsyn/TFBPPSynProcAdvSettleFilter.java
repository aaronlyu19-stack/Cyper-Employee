package cn.sunline.cls.own.service.tfb.ppsyn;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.ppsyn.abs.IPPSynSupport;
import cn.sunline.cls.param.enums.DepositPostMethod;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC.json;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 支付结果同步 提前结清
 * @author lisy
 *
 */
public class TFBPPSynProcAdvSettleFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>>  implements IPPSynSupport{
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private ActionHandler actionHandler;
//	@Autowired
//	private LoanSettleTrial settleTrial;
	@Autowired
	private LoadService loadService;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private TxnManager txnManager;
	
	@SuppressWarnings("unused")
	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if(!isSupport(context.getLoanInfo().getOrder().getOrderType())){
			return ExecuteStatus.CONTINUE;
		}
		PushReq req = context.getReqInfo();
		LoanInfo info = context.getLoanInfo();
		
		// 数据准备 加载合同、订单、还款注册、term、termFee
		ClsOrder order = context.getLoanInfo().getOrder();
		ClsLoanReg loanReg = loadService.retrieveLoanRegByOrderId(context, order.getOrderId());
		
		loadService.retrieveTermAndTermFee(context, context.getLoanInfo().getLoan().getBillNo());
		
		loadService.retrieveLoanDefByBillNo(context, loanReg.getBillNo());
		loadService.retrieveLoanFeeDefByBillNo(context, loanReg.getBillNo());
		
		if(RespCode.isSuccess(req.getRespCode())){
			if(loanReg == null){
				throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"无效贷款注册信息");
			}
			if(loanReg.getLoanRegStatus()!=LoanRegStatus.P){
				throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"无效贷款注册信息,loanRegId["+loanReg.getLoanRegId()+"]");
			}
			SettleItem attachInfo = json.reSerializerNoType(loanReg.getAttachInfo(),SettleItem.class);
			context.getLoanInfo().setAttachInfo(attachInfo);
			
			if(attachInfo.getItem().getTermNo().compareTo(context.getLoanInfo().getLoan().getTermNo())!=0){
				logger.debug("跨账单日回盘，入溢缴款");
				context.getLoanInfo().setPostMethod(DepositPostMethod.D);
				txnManager.postingTxn(context.getLoanInfo(), order, null);
				context.getLoanInfo().getLoanReg().setLoanRegStatus(LoanRegStatus.V);
				context.getLoanInfo().getLoanReg().setActionDate(context.getProcessDate());
			}else if(order.getOrderAmt().compareTo(order.getDealAmt())==0){
				logger.debug("订单金额正确，开始结清");
				actionHandler.excute(info);
//				actionHandler.processAction(context.getLoanInfo(), false);
				//还未来期
//				context.getLoanInfo().setPostMethod(DepositPostMethod.A);
//				txnManager.postingTxn(context.getLoanInfo(), order, null);
			}else{
				logger.debug("订单金额不正确，入溢缴款");
				context.getLoanInfo().setPostMethod(DepositPostMethod.D);
				txnManager.postingTxn(context.getLoanInfo(), order, null);
				context.getLoanInfo().getLoanReg().setLoanRegStatus(LoanRegStatus.V);
				context.getLoanInfo().getLoanReg().setActionDate(context.getProcessDate());
			}
			// 更新loan
			loanManager.statLoan(context.getLoanInfo());
		}else if(RespCode.isFailure(req.getRespCode())){
			context.getLoanInfo().getLoanReg().setLoanRegStatus(LoanRegStatus.V);
			context.getLoanInfo().getLoanReg().setActionDate(context.getProcessDate());
		}
		return ExecuteStatus.CONTINUE;
	}


	@Override
	public boolean isSupport(OrderType orderType) {
		if(orderType == OrderType.ADV_SETTLE){
			return true;
		}
		return false;
	}

}
