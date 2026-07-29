package cn.sunline.cls.own.surface.api.loanManage;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAgeHst;
import cn.sunline.cls.own.surface.api.loanManage.protocol.AgeCodeReq;
import cn.sunline.dbs.PageInfo;

public interface IAgeCodeSurface {
	
	PageInfo<ClsLoanAgeHst> queryList(AgeCodeReq req, PageInfo<ClsLoanAgeHst> pageInfo);
	
}
