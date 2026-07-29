package cn.sunline.cls.own.service.tfm.cycleday;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMCycleDayResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 变更账单日-加载数据并校验
 * 
 * @author Lisy
 * @version 1.0 
 */
public class TFMCycleDayLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMCycleDayReq,TFMCycleDayResp>>{
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private LoanManager loanManager;
	@Autowired
	private LoadService loadService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFMCycleDayReq, TFMCycleDayResp> context) {
		TFMCycleDayReq req = context.getReqInfo();
		//加载借据并校验
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		if(loan.getLoanStatus().isEnd()||loan.getExpireDate().before(context.getLoanInfo().getProcessDate())){
			RespCode.E_999.exception("已到期借据不支持还款日变更");
		}
		if(loan.getLoanStatus().isOverDue()){
			RespCode.E_999.exception("已逾期借据不支持还款日变更");
		}
		if(blockCodeManager.getTerminalInd(loan.getBlockCode()).getBooleanValue()){
			RespCode.E_999.exception("已终止借据不支持还款日变更");
		}
		//账单日不变，则拒绝
		if(loan.getCycleDay().intValue()==req.getNewCycleDay()){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"还款日已为["+ req.getNewCycleDay() +", 无需变更]");
		}
		
		//加载合同并校验
		ClsLoanAcct contr = loadService.loadContr(context.getLoanInfo(), loan.getLoanAcctNo());
		if(Indicator.Y != contr.getIsValid()){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+", 合同号["+ loan.getLoanAcctNo() +"]");
		}
		
		//检查在途订单
		orderManager.checkJourneyOrder(loan.getBillNo());
		loanManager.checkJourneyLoanReg(loan.getBillNo());

		LoanInfo info = context.getLoanInfo();
		//加载产品参数
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);
		Product pd = info.getProduct();
		if(!pd.isCycleDayChange.getBooleanValue()){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品不允许变更账单日，产品编号["+ pd.productCd + "]");
		}
		//校验账单日变更次数
		if (pd.cycleDayChangeMaxCnt <= loan.getCycleChangeCnt()) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"该借据已超过最大变更账单日次数["+ pd.cycleDayChangeMaxCnt + "]");
		}
		//加载期供费用
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());
		
		//加载费用定价
		loadService.retrieveLoanDefByBillNo(context, loan.getBillNo());
		loadService.retrieveLoanFeeDefByBillNo(context, loan.getBillNo());
		
		return ExecuteStatus.CONTINUE;
	}
}