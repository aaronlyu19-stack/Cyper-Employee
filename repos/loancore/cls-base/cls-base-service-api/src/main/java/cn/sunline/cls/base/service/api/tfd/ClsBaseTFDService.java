package cn.sunline.cls.base.service.api.tfd;

import cn.sunline.cls.base.service.api.tfd.proto.*;

public interface ClsBaseTFDService {

	public TFDSetupWithdrawResp setupWithdraw(TFDSetupWithdrawReq req);

	public TFDWithdrawResp withdraw(TFDWithdrawReq req);

	public TFDLoanBatchRecommitResp loanBatchRecommit(TFDLoanBatchRecommitReq req);
}
