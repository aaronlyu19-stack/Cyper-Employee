package cn.sunline.cls.own.service.tfc.loanreturn;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.rpccall.ParamManager;
import cn.sunline.cls.base.service.comm.LoadService;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCReturnReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCReturnResp;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.common.enums.Indicator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 退货-加载数据并校验
 * 
 * @author Lisy
 * @date 2017年4月18日
 * @version 1.0 
 */
public class TFCReturnLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFCReturnReq,TFCReturnResp>>{
	
	@Autowired
	private LoadService loadService;
	
	@Autowired
	private ParamManager paramService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFCReturnReq, TFCReturnResp> context) {
		TFCReturnReq req = context.getReqInfo();
		LoanInfo loanInfo = context.getLoanInfo();
		// 查找借据
		ClsLoan loan = loadService.loadLoan(context, req.getBillNo());
		
		//参数中借据及合同不对应，拒绝
		if(!loan.getLoanAcctNo().equals(req.getContrNo())){
			throw new ProcessException(RespCode.E_050.name(),RespCode.E_050.getDesc()+"，合同号["+ req.getContrNo() +"]");
		}
		
		if(loan.getLoanStatus().isEnd()||loan.getLoanStatus() == LoanStatus.T||loan.getExpireDate().before(context.getLoanInfo().getProcessDate())){
			RespCode.E_999.exception("已到期借据不支持退货");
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
		//
		// // 加载商品订单
		// loadService.loadShoppingList(context, req.getShoppingListId());
		// // 加载商品详情
		// loadService.loadShoppingItemById(context, req.getShoppingItemList());
		//
		// ClsShoppingList shoppingList = context.getShoppingList();
		//  // 检查商品信息
		// for(ClsShoppingItem shoppingItem : context.getShoppingItems()){
		// 	// 商品所属订单检查
		// 	if(!shoppingItem.getShoppingListId().equals(shoppingList.getShoppingListId())){
		// 		RespCode.E_999.exception("商品详情与商品订单不符合，商品编号[" + shoppingItem.getShoppingItemId() + "]，商品订单编号[" + shoppingList.getShoppingListId() + "]");
		// 	}
		// 	//商品状态检查
		// 	if(shoppingItem.getItemStatus()==ItemStatus.R){
		// 		RespCode.E_999.exception("该商品已退货，商品编号[" + shoppingItem.getShoppingItemId() + "]，商品订单编号[" + shoppingList.getShoppingListId() + "]");
		// 	}
		// }
		
		//加载期供信息
		//退货还款顺序：还到期本金-还未到期本金
		loadService.retrieveTermAndTermFee(context, loan.getBillNo());
		
		//加载费用定义信息
		loadService.retrieveLoanFeeDefByBillNo(context, context.getLoanInfo().getLoan().getBillNo());
		loadService.retrieveLoanDefByBillNo(context, context.getLoanInfo().getLoan().getBillNo());
		
		return ExecuteStatus.CONTINUE;
	}

}
