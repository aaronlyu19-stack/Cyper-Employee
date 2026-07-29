package cn.sunline.cls.own.service.tfb.depositSyn;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.deposit.DepositAccount;
import cn.sunline.cls.own.service.api.tfb.proto.TFBDepositSynReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBDepositSynResp;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 溢缴款转出回调 逻辑实现
 * @author gaomeiling
 *
 */
public class TFBDepositSynProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFBDepositSynReq, TFBDepositSynResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private DepositAccount depositAccount;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFBDepositSynReq, TFBDepositSynResp> context) {
		String result="";
		TFBDepositSynReq req = context.getReqInfo();
		TFBDepositSynResp resp = context.getRespInfo();
		logger.info("溢缴款订单:[{}],用户ID:[{}],转出金额:[{}],是否确认转出:[{}]", req.getExTxnSeq(), req.getUid(), req.getDepositAmt(),req.getRespCode());
		if(req.getRespCode().equals("Y")){
			result = depositAccount.confirmOut(context.getClsAcct(),context.getClsAcctFlow(),req.getDepositAmt());
		}
		if(req.getRespCode().equals("N")){
			result = depositAccount.backOut(context.getClsAcct(),context.getClsAcctFlow(),req.getDepositAmt());
		}
		resp.setExTxnSeq(req.getExTxnSeq());
		resp.setDepositAmt(req.getDepositAmt());
		
		if(result.equals("F")){
			resp.setSuccessInd("N");
			context.setRespInfo(resp);
			return	ExecuteStatus.STOP;
		}
		resp.setSuccessInd("Y");
		context.setRespInfo(resp);
		return ExecuteStatus.CONTINUE;
	}
	
}
