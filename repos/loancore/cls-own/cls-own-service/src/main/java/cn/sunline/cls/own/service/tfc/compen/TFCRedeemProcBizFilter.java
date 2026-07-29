package cn.sunline.cls.own.service.tfc.compen;

import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.own.facility.compen.CompenManager;
import cn.sunline.cls.base.facility.loan.LoanManager;
import cn.sunline.cls.base.facility.attach.SettleItem;
import cn.sunline.cls.base.facility.trial.LoanSettleTrialItem;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenReq;
import cn.sunline.cls.own.service.api.tfc.compen.proto.CompenResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.enums.CompenReason;
import cn.sunline.cls.param.enums.CompenType;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 回购 业务处理
 * @author mengfs
 *
 */
public class TFCRedeemProcBizFilter extends AbstractProcessFilter<ClsTxnContext<CompenReq, CompenResp>> {

	@Autowired
	private CompenManager compenManager;
	@Autowired
	private LoanManager loanManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<CompenReq, CompenResp> context) {
        CompenReq req = context.getReqInfo();
		CompenResp resp = context.getRespInfo();

		ClsLoan loan = context.getLoanInfo().getLoan();

        if(req.getRedeemType()== CompenType.LR){
	        loanManager.checkJourneyLoanReg(loan.getBillNo());

			ClsFundCompenOrder compenOrder = compenManager.preLoanCompen(loan, context.getProcessDate(), req.getExCompenOrderId(), CompenReason.R);
			compenOrder.setCompenReason(CompenReason.R);
			SettleItem settleItem = KC.json.reSerializerNoNull(compenOrder.getAttachInfo(), SettleItem.class);
			LoanSettleTrialItem compenTrialItem = settleItem.getItem();

			resp.setBillNo(req.getBillNo());
			resp.setRedeemAmt(compenTrialItem.getTotSettAmt());
			resp.setRedeemInterest(compenTrialItem.getPastInt().add(compenTrialItem.getCurrTermInt()));
			resp.setRedeemFee(compenTrialItem.getPastTxnFee().add(compenTrialItem.getCurrTxnFee()));// 包含代偿手续费
			resp.setRedeemPenalty(compenTrialItem.getPenalty());
			resp.setRedeemPrin(compenTrialItem.getPastPrin().add(compenTrialItem.getUnStmtPrin()));
		}
        return ExecuteStatus.CONTINUE;
	}
}
