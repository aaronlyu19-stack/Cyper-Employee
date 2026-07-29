package cn.sunline.cls.base.service.tfb.ppsyn;

import cn.sunline.cls.base.facility.attach.WithdrawItem;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.param.enums.LoanRegStatus;
import cn.sunline.common.KC;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.api.pp.protocol.PushReq;
import cn.sunline.yer.dictionary.api.pp.protocol.PushResp;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * 支付结果同步 订单更新
 *
 * @author liruilin
 */
public class TFBPPSynOrderUpdateFilter extends AbstractProcessFilter<ClsTxnContext<PushReq, PushResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private SystemStatusService statusService;


	@Override
	public ExecuteStatus process(ClsTxnContext<PushReq, PushResp> context) {
		PushReq req = context.getReqInfo();
		ClsOrder order = context.getLoanInfo().getOrder();
		ClsLoanReg loanReg = context.getLoanInfo().getLoanReg();
		ClsLoanDef loanDef = context.getLoanInfo().getLoanDef();

		order.setRespTime(statusService.getSystemStatus().getBizDateTime());
		order.setRespCode(req.getRespCode());
		order.setRespMemo(req.getRespDesc());
		
		if (RespCode.isSuccess(req.getRespCode())) {
			if (KC.string.isBlank(req.getBillNo())) {
				RespCode.E_001.exception("找不到指定编号的支付订单");
			}
			// 支付成功
			order.setDealAmt(order.getOrderAmt());

			if (req.getTransAmt().compareTo(loanReg.getLendingAmt()) > 0) {
				logger.debug("放款金额: " + loanReg.getLendingAmt());
				logger.debug("支付订单金额: " + req.getTransAmt());
				RespCode.E_052.exception("支付订单金额大于放款金额");
			}
			updateTransAmount(req, order, loanReg, loanDef);
			order.setDealTime(req.getDealTime());
			order.setOrderStatus(OrderStatus.S);
			order.setPayChannel(req.getPayOrg());
			if (KC.string.isNotBlank(req.getChannel())) {
				order.setChannel(req.getChannel());
			}
		} else if (RespCode.isProcessing(req.getRespCode())) {
			// 支付在途
			order.setOrderStatus(OrderStatus.J);
		} else {
			order.setOrderStatus(OrderStatus.F);
			order.setDealTime(req.getDealTime());
			order.setPayChannel(req.getPayOrg());

			updateTransAmount(req, order, loanReg, loanDef);

			if (KC.string.isNotBlank(req.getChannel())) {
				order.setChannel(req.getChannel());
			}
			loanReg.setLoanRegStatus(LoanRegStatus.F);
			loanReg.setOptMemo(req.getRespDesc());
		}

		return ExecuteStatus.CONTINUE;
	}

	private static void updateTransAmount(PushReq req, ClsOrder order, ClsLoanReg loanReg, ClsLoanDef loanDef) {
		if (req.getTransAmt() != null) {
			// ~ 20230606 降额通过，支付订单金额<放款金额时可以通过,放款金额替换原金额
			order.setOrderAmt(req.getTransAmt());

			order.setDealAmt(req.getTransAmt());
			// ~ 更新loanReg金额
			loanReg.setLendingAmt(req.getTransAmt());
			loanReg.setWithdrawAmt(req.getTransAmt());
			loanReg.setLoanPrin(req.getTransAmt());
			String attachInfo = loanReg.getAttachInfo();
			if(!Objects.isNull(attachInfo) && !"".equals(attachInfo)){
				WithdrawItem withdrawItem = JSONObject.parseObject(attachInfo, WithdrawItem.class);
				withdrawItem.setWithdrawAmt(req.getTransAmt());
				withdrawItem.setLendingAmt(req.getTransAmt());
				withdrawItem.setLoanPrin(req.getTransAmt());
				loanReg.setAttachInfo(JSONObject.toJSONString(withdrawItem));
			}

			// ~ 更新loan_def金额
			loanDef.setWithdrawAmt(req.getTransAmt());
			if(Objects.nonNull(req.getJointLoan())){
				loanDef.setIsJointLoan(req.getJointLoan());
			}
		}
	}
}
