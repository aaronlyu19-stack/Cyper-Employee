package cn.sunline.cls.own.service.tfc.advsettle;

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
import cn.sunline.cls.own.service.api.tfc.adv.proto.AdvanceReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.AdvanceResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * @author Lisy
 * @date 2017年4月18日
 * @version 1.0 
 */
public class TFCAdvSettleLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<AdvanceReq, AdvanceResp>>{
	@Autowired
	private LoadService loadService;
	@Autowired
	private OrderManager orderManager;
	@Autowired
	private ParamManager paramService;
	@Autowired
	private BlockCodeManager blockCodeManager;
	@Autowired
	private LoanManager loanManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<AdvanceReq, AdvanceResp> context) {
		AdvanceReq req = context.getReqInfo();
		LoanInfo loanInfo = context.getLoanInfo();
		// 查找借据
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		
		//参数中借据及合同不对应，拒绝
		if(!loan.getLoanAcctNo().equals(req.getContrNo())){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+"，合同号["+ req.getContrNo() +"]");
		}

		//借据无效，拒绝
		if(loan.getLoanStatus().isEnd()){
			RespCode.E_999.exception("已结清借据不支持提前结清");
		}
		if(KC.date.truncatedDateCompareTo(loanInfo.getProcessDate(), loan.getExpireDate()) > 0) {
			RespCode.E_999.exception("已到期借据请直接还款");
		}
		if(blockCodeManager.getTerminalInd(loan.getBlockCode()).getBooleanValue()){
			RespCode.E_999.exception("已终止借据请直接还款");
		}
		
		//产品参数不允许提前结清，拒绝
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), loanInfo);
		Product product = loanInfo.getProduct();
		if(Indicator.Y != product.advSettleInd){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品不允许提前结清，产品编号["+ loan.getProductCd() +"]");
		}
		
		ClsLoanAcct contr = loadService.loadContr(context.getLoanInfo(), loan.getLoanAcctNo());
		
		//合同已经无效，拒绝
		if(Indicator.Y != contr.getIsValid()){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+"，合同号["+ loan.getLoanAcctNo() +"]");
		}
		
		// 存在在途订单，拒绝
		orderManager.checkJourneyOrder(loan.getBillNo());
		loanManager.checkJourneyLoanReg(loan.getBillNo());

		//加载期供
		loadService.retrieveTermAndTermFee(context, loanInfo.getLoan().getBillNo());
		
		// 加载loanDef
		loadService.retrieveLoanDefByBillNo(context, loan.getBillNo());
		
		//加载loanFeeDef信息
		loadService.retrieveLoanFeeDefByBillNo(context, loanInfo.getLoan().getBillNo());
		
		return ExecuteStatus.CONTINUE;
	}
}
