/**
 * 
 */
package cn.sunline.cls.own.service.tfc.advsettle;

import static cn.sunline.cls.base.facility.constants.Constants.TERMINAL_TYPE_CLS;

import java.math.BigDecimal;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.constants.Constants;
import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.loan.action.ActionBeanNameHolder;
import cn.sunline.cls.base.facility.loan.action.ActionHandler;
import cn.sunline.cls.base.facility.manager.OrderManager;
import cn.sunline.cls.base.facility.trial.LoanSettleTrial;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.base.facility.util.SimpleUUIDUtils;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCAdvSettleOfflineReq;
import cn.sunline.cls.own.service.api.tfc.adv.proto.TFCAdvSettleOfflineResp;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.common.enums.Indicator;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderType;

/** 
 * 离线提前结清接口
 * 
 * @author Lisy
 * @date 2017年3月16日
 * @version 1.0 
 */
@Service
public class TFCAdvSettleOfflineProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFCAdvSettleOfflineReq, TFCAdvSettleOfflineResp>>{
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private LoanManager loanManager;

	@Autowired
	private OrderManager orderManager;

	@Autowired
	private LoanSettleTrial settleTrial;
	@Autowired
	private ActionHandler actionHandler;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFCAdvSettleOfflineReq, TFCAdvSettleOfflineResp> context) {
		LoanInfo info = context.getLoanInfo();
		TFCAdvSettleOfflineReq req = context.getReqInfo();
		
		// 计算结清金额
		LoanSettleTrialItem trialItem = settleTrial.trial(info, null, LoanAction.S);
		
		logger.debug("借据[{}]离线提前结清，试算结果{}", req.getBillNo(), trialItem);
		
		// 生成loanRegAttach
		SettleItem attachItem = new SettleItem();
		attachItem.setItem(trialItem);
		attachItem.setWaivedMap(new HashMap<String,BigDecimal>());
		
		info.setAttachInfo(attachItem);
		
		// 设置响应信息
		TFCAdvSettleOfflineResp resp = context.getRespInfo();
		resp.setBillNo(context.getLoanInfo().getLoan().getBillNo());
		resp.setContrNo(context.getLoanInfo().getLoan().getLoanAcctNo());
		resp.setRepayAmt(trialItem.getTotSettAmt());
		resp.setApplyNo(info.getContr().getApplyNo());
		
		// 生成loanReg
		loanManager.saveLoanReg(info.getContr(), info.getLoan(),LoanAction.S,trialItem.getCurrTxnFee(),
				null, null, null,
				Indicator.N, attachItem, info);


		// 生成订单
		ClsOrder order = orderManager.updateOrder(info.getContr(),info.getLoan(), OrderType.ADV_SETTLE,trialItem.getTotSettAmt(), Indicator.N,TERMINAL_TYPE_CLS,"-1", Constants.SYSTEM, info.getProcessDate());
		info.setOrder(order);
		info.getLoanReg().setOrderId(order.getOrderId());

		actionHandler.excute(info, ActionBeanNameHolder.getAdvSettleOfflineBeanName(info.getLoan().getRepayMethod()));
		
		//退出流程，结清完成
		return ExecuteStatus.STOP;
	}
}
