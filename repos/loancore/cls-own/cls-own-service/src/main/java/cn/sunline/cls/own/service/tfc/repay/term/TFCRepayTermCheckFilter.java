package cn.sunline.cls.own.service.tfc.repay.term;

import java.util.List;

import cn.sunline.cls.own.service.comm.LoadServiceOwn;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 还款期数加载校验
 * @author liruilin
 *
 */
public class TFCRepayTermCheckFilter extends AbstractProcessFilter<ClsTxnContext<TermRepayReq, RepayResp>> {
	
	@Autowired
	private LoadServiceOwn loadServiceOwn;
	@Override
	public ExecuteStatus process(ClsTxnContext<TermRepayReq, RepayResp> context) {
		int termNo = context.getReqInfo().getTermNo();
		ClsLoan loan = context.getLoanInfo().getLoan();
		if(termNo > loan.getLoanTerm()) {
			RespCode.E_001.exception("借据["+ loan.getBillNo() + "]为" + loan.getLoanTerm() + "期借款，不能还到第" + termNo + "期");
		}
		
		List<ClsTerm> terms = loadServiceOwn.loadUnpaidTermList(termNo, context);
		if(terms.isEmpty()){
			RespCode.E_001.exception("借据["+ loan.getBillNo() +"]第" + termNo + "期及之前期已还清，无需还款");
		}
		return ExecuteStatus.CONTINUE;
	}
}
