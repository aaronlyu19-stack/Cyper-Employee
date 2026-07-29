package cn.sunline.cls.own.surface.api.loanInq;

import cn.sunline.cls.own.surface.api.loanInq.protocol.LoanApplyInqReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.LoanApplyInqResp;
import cn.sunline.dbs.PageInfo;

/** 
 * <p>贷款申请查询</p>
 * @version 1.0 2017年6月23日 Zcoup 修改内容:初版
 */ 
public interface ILoanApplyInqSurface {
	
	/** 
	 * <p>贷款申请查询表格分页数据获取</p>
	 * <p>date：2017年6月23日下午3:45:10</p>
	 * @author Zcoup
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 */
	PageInfo<LoanApplyInqResp> queryLoanAppleyInqPaging(LoanApplyInqReq param, PageInfo<LoanApplyInqResp> pageInfo);
}
