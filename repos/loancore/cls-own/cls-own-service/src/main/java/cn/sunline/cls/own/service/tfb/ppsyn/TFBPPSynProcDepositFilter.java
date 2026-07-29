package cn.sunline.cls.own.service.tfb.ppsyn;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.base.facility.posting.TxnManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.tfb.ppsyn.abs.IPPSynSupport;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 溢缴款提取
 * 
 * @author Lisy
 * @date 2017年5月3日
 * @version 1.0 
 */
public class TFBPPSynProcDepositFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>>  implements IPPSynSupport{

	@Autowired
	private LoadService loadService;
	@Autowired
	protected TxnManager txnManager;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if(!isSupport(context.getLoanInfo().getOrder().getOrderType())){
			return ExecuteStatus.CONTINUE;
		}
		
		PushReq req = context.getReqInfo();
		// 数据准备 加载合同、订单
		ClsOrder order = context.getLoanInfo().getOrder();
		
		loadService.loadLoan(context, order.getBillNo());
		
		if(RespCode.isSuccess(req.getRespCode())){
			txnManager.postingTxn(context.getLoanInfo(), order, null);
		}
		
		return ExecuteStatus.CONTINUE;
	}

	@Override
	public boolean isSupport(OrderType orderType) {
		if(orderType == OrderType.DEPOSIT){
			return true;
		}
		return false;
	}

}
