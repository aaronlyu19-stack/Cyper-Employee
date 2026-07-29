package cn.sunline.cls.base.service.filter;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 公共逻辑处理器[创建交易上下文]
 *
 * @author fengliming
 */
public class LoadContextFilter extends AbstractProcessFilter<ClsTxnContext<?, ?>> {

	@Override
	public ExecuteStatus process(ClsTxnContext<?, ?> context) {
		LoanInfo loanInfo = new LoanInfo();
		loanInfo.setBatch(false);
		context.setLoanInfo(loanInfo);
		context.getRespInfo().setRespCode(RespCode.S_000.name());
		return ExecuteStatus.CONTINUE;
	}

}
