package cn.sunline.cls.own.service.tfm.loanextend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.posting.BlockCodeManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMLoanExtendResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 展期接口
 * 
 * @author Lisy
 * @version 1.0 
 */
@Service
public class TFMLoanExtendLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFMLoanExtendReq,TFMLoanExtendResp>>{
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
	public ExecuteStatus process(ClsTxnContext<TFMLoanExtendReq, TFMLoanExtendResp> context) {
		TFMLoanExtendReq req = context.getReqInfo();
		//加载借据并校验
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		if(loan.getLoanStatus().isEnd()){
			RespCode.E_999.exception("已结清借据不支持展期");
		}
		if(KC.date.truncatedDateCompareTo(context.getProcessDate(), loan.getExpireDate()) > 0) {
			RespCode.E_999.exception("已到期借据不支持展期");
		}
		if(loan.getLoanTerm().intValue()==loan.getTermNo().intValue()){
			RespCode.E_999.exception("末期不支持展期");
		}
		if(loan.getLoanStatus().isOverDue()){
			RespCode.E_999.exception("已逾期借据不支持展期");
		}
		if(blockCodeManager.getTerminalInd(loan.getBlockCode()).getBooleanValue()){
			RespCode.E_999.exception("已终止借据不支持展期");
		}
		//期数校验
		if (loan.getLoanTerm() >= req.getApplyExtendTerm()) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"无效展期期数["+req.getApplyExtendTerm()+"]，当前期数["+loan.getLoanTerm()+"]");
		}
		if(!loan.getLoanAcctNo().equals(req.getContrNo())){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc());
		}
		
		//加载合同并校验
		ClsLoanAcct contr = loadService.loadContr(context.getLoanInfo(), loan.getLoanAcctNo());
		if(Indicator.Y != contr.getIsValid()){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+"，合同号["+ loan.getLoanAcctNo() +"]");
		}
		
		//检查在途订单
		orderManager.checkJourneyOrder(loan.getBillNo());
		loanManager.checkJourneyLoanReg(loan.getBillNo());
		
		LoanInfo info = context.getLoanInfo();
		//加载产品参数
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);
		Product pd = info.getProduct();
		if(!pd.isExtend.getBooleanValue()){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品不允许展期，产品编号["+ pd.productCd + "]");
		}
		if (pd.extendMinTerm > req.getApplyExtendTerm()) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品允许展期最小期数为["+ pd.extendMinTerm + "]");
		}
		//展期最小本金
		if(pd.extendMinPrincipal.compareTo(loan.getXfrOutPrin())>0){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品允许展期最小本金为["+ pd.extendMinPrincipal + "]");
		}
		
		//期限1年内
		if(loan.getLoanTerm() <= 12 && req.getApplyExtendTerm() > 24){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"期限1年内贷款展期不能超过1年");
		//期限在1至5年之间	
		}else if(loan.getLoanTerm() <= 60 && req.getApplyExtendTerm() > (loan.getLoanTerm()+loan.getLoanTerm()/2)){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"期限1年-5年的展期不超过原期限的一半");
		//期限在5年以上	
		}else if(loan.getLoanTerm() > 60 && req.getApplyExtendTerm() > (loan.getLoanTerm()+ 36)){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"期限在5年以上展期期限不得超过3年");
		}
		
		
		//加载期供费用
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());
		
		//加载费用定价
		loadService.retrieveLoanDefByBillNo(context, loan.getBillNo());
		loadService.retrieveLoanFeeDefByBillNo(context, loan.getBillNo());
		
		return ExecuteStatus.CONTINUE;
	}
}
