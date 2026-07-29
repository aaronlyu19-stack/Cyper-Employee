package cn.sunline.cls.base.service.tfd.withdraw;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.comm.loan.proto.WithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDWithdrawResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanReg;
import cn.sunline.cls.param.enums.LoanAction;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

import java.util.Objects;

/**
 * 放款幂等处理
 * 
 * @author yuyang
 */
public class TFDWithdrawIdeFilter extends AbstractProcessFilter<ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private LoanInquirer loanInquirer;
	@Autowired
	private ContrInquirer contrInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDWithdrawReq, TFDWithdrawResp> context) {
		TFDWithdrawReq req = context.getReqInfo();
		WithdrawReq wd = req.getWithdrawReq();
		String exBizOrderId = context.getReqInfo().getWithdrawReq().getExBizOrderId();
		String billNo = context.getReqInfo().getWithdrawReq().getBillNo();
		ClsLoanReg loanReg = loanInquirer.findLoanReg(exBizOrderId, LoanAction.A);// 直接找loan会丢失未建借据的数据
		if(loanReg!=null){
			logger.debug("幂等处理, exBizOrderId=" +exBizOrderId);
			
			context.getLoanInfo().setLoanReg(loanReg);
			ClsLoanAcct contr = contrInquirer.findContrByContrNo(loanReg.getLoanAcctNo());
//			ClsLoan loan = loanInquirer.findLoanByExBizOrderId(context.getReqInfo().getWithdrawReq().getExBizOrderId());
			// 响应
			TFDWithdrawResp resp = context.getRespInfo();
			resp.setUid(contr.getUid());
			resp.setContrNo(contr.getLoanAcctNo());
			resp.setBillNo(wd.getBillNo());
			resp.setExBizOrderId(exBizOrderId);
			
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
			context.setRespInfo(resp);
			
			return ExecuteStatus.STOP;
		}

		loanInquirer.queryLoanReg(billNo);

		return ExecuteStatus.CONTINUE;
		
	}
}
