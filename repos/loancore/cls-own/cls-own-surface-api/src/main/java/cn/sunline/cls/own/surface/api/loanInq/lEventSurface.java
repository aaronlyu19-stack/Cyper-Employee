package cn.sunline.cls.own.surface.api.loanInq;

import java.text.ParseException;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanEvent;
import cn.sunline.cls.own.surface.api.loanInq.protocol.EventReq;
import cn.sunline.cls.own.surface.api.loanInq.protocol.EventResp;
import cn.sunline.dbs.PageInfo;

/** 
 * <p>事件查询</p>
 * @version 1.0 2017年3月6日 Zcoup 修改内容:初版
 */ 
public interface lEventSurface {
	

	/** 
	 * <p>事件分页查询</p>
	 * <p>date：2017年3月6日下午7:22:38</p>
	 * @author Zcoup
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 * @throws ParseException
	 */
	PageInfo<EventResp> queryEventPaging(EventReq queryParam, PageInfo<EventResp> pageInfo)
			throws ParseException;

	ClsLoanEvent getClsLoanEvent(Long id);
	
	

}
