package cn.sunline.cls.own.surface.api.loanInq;


import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsLoanInqReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.item.ClsLoanInqResp;
import cn.sunline.dbs.PageInfo;


/**
 * 服务接口
 * @author 侯华兵  
 *
 */
public interface IClsCollSurface {
	
	
	/**
	 * 加载数据
	 * @return PageInfo
	 */
	PageInfo<ClsLoanInqResp> queryClsLoanInqList(ClsLoanInqReq queryParam, PageInfo<ClsLoanInqResp> pageInfo);
	


}
