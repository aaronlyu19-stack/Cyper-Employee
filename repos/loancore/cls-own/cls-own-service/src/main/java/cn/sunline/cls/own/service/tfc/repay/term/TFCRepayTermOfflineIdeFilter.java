package cn.sunline.cls.own.service.tfc.repay.term;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsRepayReg;
import cn.sunline.cls.base.facility.query.RepayInquirer;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 按期离线还款幂等
 * @author liruilin
 *
 */
public class TFCRepayTermOfflineIdeFilter extends AbstractProcessFilter<ClsTxnContext<TermRepayReq, RepayResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private RepayInquirer repayInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TermRepayReq, RepayResp> context) {
		TermRepayReq req = context.getReqInfo();
		RepayResp resp = context.getRespInfo();
		resp.setContrNo(req.getContrNo());
		resp.setBillNo(req.getBillNo());
		
		ClsRepayReg reg = repayInquirer.findRepayReg(req.getExSystem(), req.getExTxnSeq());
		
		if(reg != null){
			logger.warn("离线按期还款幂等，外部系统[{}]外部交易流水[{}]的还款已受理，还款登记编号为[{}]", req.getExSystem(), req.getExTxnSeq(), reg.getRepayRegId());
			return ExecuteStatus.STOP;
		}
		
		return ExecuteStatus.CONTINUE;
	}
}
