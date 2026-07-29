package cn.sunline.cls.own.service.tfm.cycleday;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayResp;
import cn.sunline.cls.base.service.comm.PayCaller;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 变更账单日-调用支付
 * 
 * @author Lisy
 * @version 1.0 
 */
public class TFMCycleDayProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFMCycleDayReq,TFMCycleDayResp>>{
	
	@Autowired
	private PayCaller payCaller;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFMCycleDayReq, TFMCycleDayResp> context) {
		LoanInfo info = context.getLoanInfo();
		
		// 推送订单到支付平台
		PayResp payResp = payCaller.deductOrder(context.getLoanInfo().getOrder(), context);
				
		if(payResp !=null && RespCode.isFailure(payResp.getRespCode())){
			//更新loanReg状态为失败
			info.getLoanReg().setLoanRegStatus(LoanRegStatus.V);
			info.getLoanReg().setActionDate(context.getProcessDate());
			em.merge(info.getLoanReg());
		}
		
		return ExecuteStatus.CONTINUE;
	}
}