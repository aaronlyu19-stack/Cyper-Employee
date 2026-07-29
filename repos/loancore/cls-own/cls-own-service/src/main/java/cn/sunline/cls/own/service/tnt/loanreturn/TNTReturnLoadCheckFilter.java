/**
 * 
 */
package cn.sunline.cls.own.service.tnt.loanreturn;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tnt.proto.TNTReturnReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTReturnResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 退货试算-加载数据并校验
 * 
 * @author Lisy
 * @date 2017年4月18日
 * @version 1.0 
 */
public class TNTReturnLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNTReturnReq, TNTReturnResp>>{
	
	@Autowired
	private LoadService loadService;
	
	@Autowired
	private ParamManager paramService;
	
	@Autowired
	private OrderManager orderManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNTReturnReq, TNTReturnResp> context) {
		TNTReturnReq req = context.getReqInfo();
		LoanInfo loanInfo = context.getLoanInfo();
		// 查找借据
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		
		//参数中借据及合同不对应，拒绝
		if(!loan.getLoanAcctNo().equals(req.getContrNo())){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+"，合同号["+ req.getContrNo() +"]");
		}
		
		//借据无效，拒绝
		if(loan.getLoanStatus().isEnd()){
			RespCode.E_001.exception("借款[" + loan.getBillNo() + "]状态[" + loan.getLoanStatus() + "]无法还款");
		}
		
		//产品参数不允许退货，拒绝
		paramService.loadProdParam(loan.getProductCd(), loan.getProductSubCd(), loanInfo);
		Product product = loanInfo.getProduct();
		if(Indicator.Y != product.returnInd){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"产品不允许退货，产品编号["+ loan.getProductCd() +"]");
		}
		
		ClsLoanAcct contr = loadService.loadContr(context.getLoanInfo(), loan.getLoanAcctNo());
		
		//合同已经无效，拒绝
		if(Indicator.Y != contr.getIsValid()){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+"，合同号["+ loan.getLoanAcctNo() +"]");
		}
		
//		 存在在途订单，拒绝
		orderManager.hasJourneyOrder(loan.getBillNo());
		
		
		//加载期供信息
		//退货还款顺序：还到期本金-还未到期本金
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());
		
		//加载费用定义信息
		loadService.retrieveLoanFeeDefByBillNo(context, context.getLoanInfo().getLoan().getBillNo());
		loadService.retrieveLoanDefByBillNo(context, context.getLoanInfo().getLoan().getBillNo());
		
		return ExecuteStatus.CONTINUE;
	}

}
