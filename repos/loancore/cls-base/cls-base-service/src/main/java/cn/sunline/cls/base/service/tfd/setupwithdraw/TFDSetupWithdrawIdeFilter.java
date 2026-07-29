package cn.sunline.cls.base.service.tfd.setupwithdraw;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 开户放款幂等处理
 * 
 * @author yuyang
 */
public class TFDSetupWithdrawIdeFilter
		extends AbstractProcessFilter<ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private ContrInquirer contrInquirer;
	@Autowired
	private LoanInquirer loanInquirer;

	@Override
	public ExecuteStatus process(ClsTxnContext<TFDSetupWithdrawReq, TFDSetupWithdrawResp> context) {
		// 响应
		TFDSetupWithdrawResp resp = context.getRespInfo();
		TFDSetupWithdrawReq req = context.getReqInfo();
		String applyNo = req.getApplyNo();
		ClsLoanAcct contr = contrInquirer.findContrByApplyNo(applyNo);
		if (contr != null) {
			logger.warn("幂等处理, applyNo=" + applyNo + ", contrNo=" + contr.getLoanAcctNo());

			if (!contr.getLoanAcctNo().equals(context.getReqInfo().getContrNo())) {
				logger.info("申请单编号已存在: " + context.getReqInfo().getContrNo());
			}
			resp.setUid(contr.getUid());
			resp.setContrNo(contr.getLoanAcctNo());
			if (req.getWithdrawReq() != null) {
				resp.setExBizOrderId(req.getWithdrawReq().getExBizOrderId());
			}
			if (context.getReqInfo().getWithdrawReq() != null
					&& StringUtils.isNotBlank(context.getReqInfo().getWithdrawReq().getExBizOrderId())) {
				ClsLoan loan = loanInquirer
						.findLoanByExBizOrderId(context.getReqInfo().getWithdrawReq().getExBizOrderId());
				resp.setBillNo(loan != null ? loan.getBillNo() : null);
			}
			resp.setRespCode(RespCode.S_000.name());
			resp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
			context.setRespInfo(resp);
			return ExecuteStatus.STOP;
		}
		return ExecuteStatus.CONTINUE;
	}
}
