package cn.sunline.cls.base.service.tfd.setupwithdraw;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;

/**
 * 开户放款支付处理
 * 
 * @author yuyang
 */
public class TFDSetupWithdrawProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp>> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp> context) {
		TFDSetupWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		LoanInfo info = context.getLoanInfo();
		
		if(info.getOrder()!=null){
			info.getOrder().setSendTime(info.getProcessTime());
			info.getOrder().setOrderStatus(OrderStatus.J);
			em.merge(info.getOrder());
		}
		
		// 响应
		TFDSetupWithdrawResp resp = context.getRespInfo();
		resp.setUid(info.getContr().getUid());
		resp.setContrNo(info.getContr().getLoanAcctNo());
		if (info.getOrder() != null) {
			resp.setBillNo(info.getOrder().getBillNo());
		}
		if (wd != null) {
			resp.setExBizOrderId(wd.getExBizOrderId());
		}
		
		return ExecuteStatus.CONTINUE;
	}
}
