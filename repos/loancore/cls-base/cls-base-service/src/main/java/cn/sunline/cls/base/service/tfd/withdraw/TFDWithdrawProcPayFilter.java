package cn.sunline.cls.base.service.tfd.withdraw;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;

/**
 * 开户放款支付处理
 * 
 * @author yuyang
 */
public class TFDWithdrawProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp>> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp> context) {
		TFDWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		LoanInfo info = context.getLoanInfo();
		
		if(info.getOrder()!=null){
			info.getOrder().setSendTime(info.getProcessTime());
			info.getOrder().setOrderStatus(OrderStatus.J);
			em.merge(info.getOrder());
		}
		
		// 响应
		TFDWithdrawResp resp = context.getRespInfo();
		resp.setUid(info.getContr().getUid());
		resp.setContrNo(info.getContr().getLoanAcctNo());
		resp.setBillNo(info.getBillNo());
		resp.setExBizOrderId(wd.getExBizOrderId());
		
		return ExecuteStatus.CONTINUE;
	}
}
