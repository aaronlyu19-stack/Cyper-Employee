package cn.sunline.cls.own.service.tfc.compen;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenReq;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 回购 业务检查
 * @author mengfs
 *
 */
public class TFCRedeemLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<CompenReq, CompenResp>> {
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private ParamManager paramManager;
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private CompenManager compenManager;
	@Override
	public ExecuteStatus process(ClsTxnContext<CompenReq, CompenResp> context) {
		CompenReq req = context.getReqInfo();
		// 检查在途
		orderManager.checkJourneyOrder(req.getBillNo());
		
		if(!KC.Enum.in(req.getRedeemType(), CompenType.LR)){
			RespCode.E_000.exception("回购类型错误");
		}
		
		ClsLoan loan = loanInquirer.findLoanByBillNo(req.getBillNo());
		if(loan == null){
			RespCode.E_000.exception("借据["+req.getBillNo()+"]没有找到");
		}
		
		Product product = paramManager.loadProduct(loan.getProductCd());
		List<ClsTerm> termList = loanInquirer.findTermByBillNo(req.getBillNo());
		
		if(loan.getLoanStatus().isEnd()){
			RespCode.E_000.exception("借据["+req.getBillNo()+"]已经结清，不需要回购");
		}
		
		if(!StringUtils.equalsIgnoreCase(req.getCompenCd(),compenManager.getCompenCd(loan))){
			RespCode.E_000.exception("借据["+req.getBillNo()+"]代偿方编号不一致");
		}
		
		// 回购不需要满足全额代偿条件，
		//if(compenManager.checkLoanCompenTrigger(loan,product,context.getProcessDate()) == null){
		//	RespCode.E_000.exception("借据["+req.getBillNo()+"]不满足代偿条件");
		//}
		
		context.getLoanInfo().setLoan(loan);
		context.getLoanInfo().setProduct(product);
		context.getLoanInfo().setTermList(termList);
		context.getLoanInfo().setProcessDate(context.getProcessDate());
		
		return ExecuteStatus.CONTINUE;
	}
}
