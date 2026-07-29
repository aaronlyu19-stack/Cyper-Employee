package cn.sunline.cls.own.service.tfd.overPayOut;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.base.service.deposit.DepositAccount;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutResp;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 溢缴款转出 逻辑实现
 * @author gaomeiling
 *
 */
public class TFDOverPayOutProcBizFilter extends AbstractProcessFilter<ClsTxnContext<TFDOverPayOutReq, TFDOverPayOutResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private DepositAccount depositAccount;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDOverPayOutReq, TFDOverPayOutResp> context) {
		TFDOverPayOutReq req = context.getReqInfo();
		logger.info("溢缴款订单:[{}],用户ID:[{}],转出金额:[{}]", req.getExTxnSeq(), req.getUid(), req.getDepositAmt());
		String result = depositAccount.outDepositAccount(req.getExTxnSeq(), req.getUid(), req.getDepositAmt());
		TFDOverPayOutResp resp = context.getRespInfo();
		resp.setUid(req.getUid());
		resp.setAcctNo(context.getClsAcct().getAcctNo());
		resp.setDepositAmt(req.getDepositAmt());
		context.setRespInfo(resp);
		if(result.equals("F")){
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"缴款账户转出失败");
		}
		return ExecuteStatus.CONTINUE;
	}
	
}
