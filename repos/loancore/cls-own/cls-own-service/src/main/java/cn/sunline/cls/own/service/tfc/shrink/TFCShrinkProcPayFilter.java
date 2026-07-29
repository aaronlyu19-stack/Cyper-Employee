package cn.sunline.cls.own.service.tfc.shrink;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkReq;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkResp;
import cn.sunline.cls.base.service.comm.PayCaller;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PayResp;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * @author Lisy
 * @version 1.0 
 */
@Service
public class TFCShrinkProcPayFilter extends AbstractProcessFilter<ClsTxnContext<TFCShrinkReq,TFCShrinkResp>>{
	@Autowired
	private PayCaller payCaller;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCShrinkReq, TFCShrinkResp> context) {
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