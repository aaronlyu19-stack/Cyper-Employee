package cn.sunline.cls.own.service.tnt.withdraw;

import static cn.sunline.cls.own.service.tnt.withdraw.TNTWithdrawConstants.RANG_B;
import static cn.sunline.cls.own.service.tnt.withdraw.TNTWithdrawConstants.RANG_L;
import static cn.sunline.cls.own.service.tnt.withdraw.TNTWithdrawConstants.RANG_T;

import org.springframework.util.Assert;

import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTWithdrawReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTWithdrawResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 借款试算请求校验
 * 
 * @author yuyang
 */
public class TNTWithdrawReqCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNTWithdrawReq, TNTWithdrawResp>> {
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNTWithdrawReq, TNTWithdrawResp> context) {
		TNTWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		
		try{
			Assert.notNull(wd, "放款信息[withdrawReq]不能为空");
			Assert.notNull(wd.getWithdrawAmt(), "放款金额[withdrawAmt]不能为空");
			Assert.notNull(wd.getLoanTerm(), "期数[loanTerm]不能为空");
			Assert.isTrue(req.getRange()!=null
					&& (RANG_L.equals(req.getRange()) || RANG_T.equals(req.getRange()) || RANG_B.equals(req.getRange())), "数据请求范围不合法");
			
		} catch (IllegalArgumentException e) {
			RespCode.E_001.exception(e.getMessage());
		}
		return ExecuteStatus.CONTINUE;
	}
}
