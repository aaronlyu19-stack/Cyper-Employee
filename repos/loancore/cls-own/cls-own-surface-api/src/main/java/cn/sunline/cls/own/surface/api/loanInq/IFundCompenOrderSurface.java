package cn.sunline.cls.own.surface.api.loanInq;

import java.util.List;
import java.util.Map;

import cn.sunline.cls.infrastructure.shared.model.ClsFundCompenOrder;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ClsFundCompenOrderReq;
import cn.sunline.dbs.PageInfo;

 
/**
 * @author Administrator
 *
 */
public interface IFundCompenOrderSurface {
	

	
	/**
	 * 代偿订单信息分页查询
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsFundCompenOrder> queryFundCompenOrderPaging(ClsFundCompenOrderReq queryParam, PageInfo<ClsFundCompenOrder> pageInfo);
	
	/**
	 * 待入账代偿订单信息分页查询
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsFundCompenOrder> queryCompenOrderPaging(ClsFundCompenOrderReq queryParam, PageInfo<ClsFundCompenOrder> pageInfo);
	
	/**
	 * 通过id查询代偿订单信息
	 * @param fundCompenId
	 * @return
	 */
	ClsFundCompenOrder getClsFundCompenOrder(String fundCompenId);
	/**
	 * 审核操作
	 * @param ids
	 * @param auditing
	 * @param memo
	 */
	void review(List<String> ids, String auditing, String memo);
	

	/**
	 * 批量放款重提
	 * @author chenpengyu 13526652680
	 * 2017年5月3日 下午6:40:20
	 * @param fundCompenIds
	 * @param resultMemo
	 */
	void revisit(String fundCompenIds);


	Map<String, String> getPartnerMap();
	

}
