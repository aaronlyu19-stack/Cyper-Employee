package cn.sunline.cls.own.service.tfc.repay.stmt;

import java.util.List;

import cn.sunline.cls.own.service.comm.LoadServiceOwn;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtReq;
import cn.sunline.cls.own.service.api.tfc.repay.proto.RepayStmtResp;
import cn.sunline.cls.own.service.api.tfc.repay.proto.TermRepayReq;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 还款期数加载校验
 * @author tanghaitao
 *
 */
public class TFCRepayStmtCheckFilter extends AbstractProcessFilter<ClsTxnContext<RepayStmtReq, RepayStmtResp>> {
	
	@Autowired
	private LoadServiceOwn loadServiceOwn;
	@Override
	public ExecuteStatus process(ClsTxnContext<RepayStmtReq, RepayStmtResp> context) {
//		String termNo = context.getReqInfo().getStmtNo();
//		ClsLoan loan = context.getLoanInfo().getLoan();
//		//按合同号和账期查询所有期供
//		List<ClsTerm> terms = loadServiceOwn.loadUnpaidStmtList(termNo, context);
//		if(terms.isEmpty()){
//			RespCode.E_001.exception("借据["+ loan.getBillNo() +"]第" + termNo + "期及之前期已还清，无需还款");
//		}
		return ExecuteStatus.CONTINUE;
	}
}
