/**
 * 
 */
package cn.sunline.cls.own.service.tfc.advsettle;

import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.trial.LoanSettleTrial;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCAdvSettleReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCAdvSettleResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;

/** 
 * 提前结清接口
 * 
 * @author Lisy
 * @date 2017年3月16日
 * @version 1.0 
 */
@Service
public class TFCAdvSettleProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFCAdvSettleReq, TFCAdvSettleResp>>{
//	private Logger logger = LoggerFactory.getLogger(getClass());	
	@Autowired
	private LoanManager loanManager;
	
	@Autowired
	private LoanSettleTrial settleTrial;
	@Autowired
	private ActionHandler actionHandler;
	
	
	@Autowired
	private OrderManager orderManager;
	
	
//	@Autowired
//	private LoanActionHandler actionHandler;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCAdvSettleReq, TFCAdvSettleResp> context) {
		LoanInfo info = context.getLoanInfo();
		TFCAdvSettleReq req = context.getReqInfo();
		
		// 计算结清金额
		LoanSettleTrialItem trialItem = settleTrial.trial(info, req.getWaivedMap(), LoanAction.S);
		
		// 是否需要审批
		Indicator isNeedAudit = info.getProduct().isAdvSettleAudit;
		
		// 生成loanRegAttach
		SettleItem attachItem = new SettleItem();
		attachItem.setItem(trialItem);
		if(req.getWaivedMap()!=null){
			attachItem.setWaivedMap(req.getWaivedMap());
		}else{
			attachItem.setWaivedMap(new HashMap<String,BigDecimal>());
		}
		
		info.setAttachInfo(attachItem);
		
		// 设置响应信息
		TFCAdvSettleResp resp = context.getRespInfo();
		resp.setBillNo(context.getLoanInfo().getLoan().getBillNo());
		resp.setContrNo(context.getLoanInfo().getLoan().getLoanAcctNo());
		resp.setRepayAmt(trialItem.getTotSettAmt());
		resp.setApplyNo(info.getContr().getApplyNo());
		
		// 生成loanReg
		loanManager.saveLoanReg(info.getContr(), info.getLoan(),LoanAction.S,trialItem.getCurrTxnFee(),
				null, null, null,
				info.getProduct().isAdvSettleAudit, attachItem, info);
		
		// 如果需要审批，则退出流程
		if(isNeedAudit.getBooleanValue()){
			// info.getLoanReg().setOrderId(new Long(-1));
			return ExecuteStatus.STOP;
		}else{
			//试算金额>0，则生成订单
			if(trialItem.getTotSettAmt().compareTo(BigDecimal.ZERO)>0){
				
				// 生成订单
				ClsOrder order = orderManager.saveOrder(info.getContr(),info.getLoan(),OrderType.ADV_SETTLE,trialItem.getTotSettAmt(), Indicator.Y,TERMINAL_TYPE_CLS,"-1",req.getExSystem(),req.getExTxnSeq(), info.getProcessDate());
				// 订单状态更改为处理中
				order.setOrderStatus(OrderStatus.J);
				order.setSendTime(context.getProcessDate());
				info.setOrder(order);
				info.getLoanReg().setOrderId(order.getOrderId());
			
				return ExecuteStatus.CONTINUE;
			}else{
				actionHandler.excute(info);
				//试算金额<=0，说明当前借据可以直接做结清(减免金额+溢缴款>提前结清手续费+欠款时)
				//重算还款计划并入账
//				actionHandler.processAction(info, false);
				
//				//提前结清成功
//				info.getLoanReg().setLoanRegStatus(LoanRegStatus.S);
//				info.getLoanReg().setActionDate(info.getProcessDate());
//				// 溢缴款分配后应能结清
//				if(info.getLoan().getDepositBal().compareTo(BigDecimal.ZERO) >0){;
//					logger.debug("溢缴款还款分配开始");
//					//溢缴款还款分配
//					paymentHier.depositHier(info);
//				}
//				
//				//重新计算逾期信息
//				loanManager.statLoan(info);
//				//重新计算账龄
//				ageController.updateAgeCode(info, AgingChgMode.R);
				
				//退出流程，结清完成
				return ExecuteStatus.STOP;
			}
		}
	}
}
