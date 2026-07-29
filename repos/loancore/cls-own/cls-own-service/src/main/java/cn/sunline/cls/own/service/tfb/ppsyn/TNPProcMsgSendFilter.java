package cn.sunline.cls.own.service.tfb.ppsyn;

import java.util.Calendar;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;


/**
 * <p>短信发送（根据场景判断）</p>
 *
 * @version 1.0 2017年7月10日 Zcoup 修改内容:初版
 */

public class TNPProcMsgSendFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@Autowired
	private OrderInquirer orderInquirer;

	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		if (RespCode.isProcessing(context.getReqInfo().getRespCode())) {
			return ExecuteStatus.CONTINUE;
		}
		try {
			ClsOrder order = context.getLoanInfo().getOrder();
			logger.debug("订单号[{}]发送短信场景[{}-{}-{}]", order.getOrderId(), order.getOrderType(), order.getRespCode(), order.getPostingFlag());
			switch (order.getOrderType()) {
				case REPAY_ALL:
				case REPAY_CURR:
				case REPAY_DEPOSIT:
				case DD_REPAY:
					// 还款成功
					if (RespCode.isSuccess(order.getRespCode())) {
					} else if (RespCode.isFailureNoBalacnce(order.getRespCode())) {
						// 还款（逾期）余额不足
					} else {
						// 还款失败

						//if (RespCode.isFailure(order.getRespCode()) || (order.getPostingFlag() != PostingFlag.FFF && order.getPostingFlag() != PostingFlag.F00)) {}
					}
					break;
				case OVER_DUE_REPAY:
					// 逾期代扣-还款成功
					if (RespCode.isSuccess(order.getRespCode())) {
					}else{
						ClsLoan loan = context.getLoanInfo().getLoan();
						List<ClsOrder> orderList = orderInquirer.findCurrDateOrderByBillNo(loan.getBillNo(), context.getProcessDate(), OrderType.OVER_DUE_REPAY);
						// 账单日第二天逾期扣款失败时发送短信，其他日期不发送
						if((orderList == null || orderList.size()==0) && KC.date.truncatedCompareTo(KC.date.addDays(loan.getLastCycleDate(),1),context.getProcessDate(), Calendar.DATE) == 0){
						}
					}
					break;
				case ADV_SETTLE:
					if (RespCode.isSuccess(order.getRespCode())) {
					}else{
					}
					break;
				default:
					logger.debug("暂不支持的短信场景[{}-{}-{}]", order.getOrderType(), order.getRespCode(), order.getPostingFlag());
					break;
			}
		} catch (Exception e) {
			logger.error("短信发送异常:{}", e.getMessage());
		}

		return ExecuteStatus.CONTINUE;
	}
}
