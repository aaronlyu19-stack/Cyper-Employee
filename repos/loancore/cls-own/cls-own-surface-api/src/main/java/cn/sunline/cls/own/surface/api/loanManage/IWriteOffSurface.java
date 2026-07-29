package cn.sunline.cls.own.surface.api.loanManage;

import cn.sunline.cls.own.surface.api.loanManage.protocol.WriteOffReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.WriteOffResp;
import cn.sunline.dbs.PageInfo;

public interface IWriteOffSurface {
	
	PageInfo<WriteOffResp> findLoanMessage(WriteOffReq param, PageInfo<WriteOffResp> pageInfo);

	WriteOffResp getWriteTier(String billNo);
	
	public void writeOffProc(String billNo);
}
