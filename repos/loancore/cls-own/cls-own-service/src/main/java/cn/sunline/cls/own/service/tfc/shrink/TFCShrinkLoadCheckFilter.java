package cn.sunline.cls.own.service.tfc.shrink;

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
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkReq;
import cn.sunline.cls.own.service.api.tfc.shrink.proto.TFCShrinkResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.common.KC;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * @author Lisy
 * @date 2017年8月24日
 * @version 1.0 
 */
@Service
public class TFCShrinkLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFCShrinkReq,TFCShrinkResp>>{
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
	public ExecuteStatus process(ClsTxnContext<TFCShrinkReq, TFCShrinkResp> context) {
		TFCShrinkReq req = context.getReqInfo();
		//加载借据并校验
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		if(loan.getLoanStatus().isEnd()){
			RespCode.E_999.exception("已结清借据不支持提前还款缩额");
		}
		if(KC.date.truncatedDateCompareTo(context.getProcessDate(), loan.getExpireDate()) > 0) {
			RespCode.E_999.exception("已到期借据不支持提前还款缩额");
		}
		if(loan.getLoanTerm().intValue()==loan.getTermNo().intValue()){
			RespCode.E_999.exception("末期不支持提前还款缩额");
		}
		if(blockCodeManager.getTerminalInd(loan.getBlockCode()).getBooleanValue()){
			RespCode.E_999.exception("已终止借据不支持提前还款缩额");
		}
		if(loan.getLoanStatus().isOverDue()){
			RespCode.E_999.exception("逾期借据不支持提前还款缩额");
		}
		if(KC.date.isSameDay(loan.getNextCycleDate(), context.getProcessDate())){
			RespCode.E_999.exception("结息日当天不支持提前还款缩额");
		}
		if(loan.getXfrOutPrin().compareTo(req.getRepayPrin())<=0){
			RespCode.E_999.exception("还款本金大于当前剩余本金，请申请提前结清");
		}
		
		LoanInfo info = context.getLoanInfo();
		//加载产品参数
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), info);
		Product pd = info.getProduct();
		
		if(!pd.isShrink.getBooleanValue()){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品不允许提前还款缩额，产品编号["+ pd.productCd + "]");
		}
		
		
		// 降额最小还款额
//		BigDecimal shrinkPmtMinAmt = pd.shrinkPmtMinAmt;
//		if(shrinkPmtMinAmt == null || shrinkPmtMinAmt.compareTo(BigDecimal.ZERO) <= 0){
//			shrinkPmtMinAmt = BigDecimal.ZERO;
//		}
//		if(req.getRepayPrin().compareTo(shrinkPmtMinAmt)<0) {
//			RespCode.E_001.exception("还款金额不能小于降额最小还款额["+shrinkPmtMinAmt+"]");
//		}
		
		// 降额最小本金
//		BigDecimal shrinkMinPrincipal = pd.shrinkMinPrincipal;
//		if(shrinkMinPrincipal == null || shrinkMinPrincipal.compareTo(BigDecimal.ZERO) <= 0){
//			shrinkMinPrincipal = BigDecimal.ZERO;
//		}
//		if(loan.getXfrOutPrin().compareTo(shrinkMinPrincipal)<0) {
//			RespCode.E_001.exception("剩余本金不能小于降额最小本金["+shrinkMinPrincipal+"]");
//		}
		
		Integer shrinkTerms = req.getShrinkTerms();
		if (shrinkTerms != null) {   //缩期
			
//			if(loan.getLoanTerm()-loan.getTermNo()<=pd.shortenMinTerm) {
//				RespCode.E_001.exception("当前借据剩余剩余期数["+(loan.getLoanTerm()-loan.getTermNo())+"]不能小于提前还款缩期最小期数["+pd.shortenMinTerm+"]");
//			}
			
			if(shrinkTerms<=loan.getTermNo()) {
				RespCode.E_001.exception("缩期期数需大于当期贷款期数["+loan.getTermNo()+"]");
			}
			
			if(shrinkTerms>=loan.getLoanTerm()) {
				RespCode.E_001.exception("缩期期数需小于当期贷款总期数["+loan.getLoanTerm()+"]");
			}
			
			// 缩期最小还款额
//			BigDecimal shortenPmtMinAmt = pd.shortenPmtMinAmt;
//			if(shortenPmtMinAmt == null || shortenPmtMinAmt.compareTo(BigDecimal.ZERO) <= 0){
//				shortenPmtMinAmt = BigDecimal.ZERO;
//			}
//			if(req.getRepayPrin().compareTo(shortenPmtMinAmt)<0) {
//				RespCode.E_001.exception("还款金额不能小于缩期最小还款额["+shrinkPmtMinAmt+"]");
//			}
			
			
			// 缩期最小本金
//			BigDecimal shortenMinPrincipal = pd.shortenMinPrincipal;
//			if(shortenMinPrincipal == null || shortenMinPrincipal.compareTo(BigDecimal.ZERO) <= 0){
//				shortenMinPrincipal = BigDecimal.ZERO;
//			}
//			if(loan.getXfrOutPrin().compareTo(shortenMinPrincipal)<0) {
//				RespCode.E_001.exception("剩余本金不能小于缩期最小本金["+shrinkMinPrincipal+"]");
//			}
			
			
		}
		//合同号校验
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
		
		//加载期供费用
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());
		
		//加载费用定价
		loadService.retrieveLoanDefByBillNo(context, loan.getBillNo());
		loadService.retrieveLoanFeeDefByBillNo(context, loan.getBillNo());
		
		return ExecuteStatus.CONTINUE;
	}
}
