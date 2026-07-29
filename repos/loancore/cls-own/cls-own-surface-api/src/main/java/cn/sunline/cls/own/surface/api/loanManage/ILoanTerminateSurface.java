package cn.sunline.cls.own.surface.api.loanManage;

import cn.sunline.cls.own.surface.api.loanManage.protocol.LoanTerminateReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.LoanTerminateResp;
import cn.sunline.dbs.PageInfo;

public interface ILoanTerminateSurface {
	
	public PageInfo<LoanTerminateResp> findLoanMessage(LoanTerminateReq param, PageInfo<LoanTerminateResp> pageInfo);

	LoanTerminateResp getLoanTier(String billNo);
	
	public void doLoanTerminate(String billNo) throws Exception;
}
