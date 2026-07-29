package cn.sunline.cls.own.surface.api.loanInq;

import java.util.List;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.surface.api.loanInq.protocol.ReceiptReq;
import cn.sunline.dbs.PageInfo;


/**
 * 收款管理接口
 *
 */
public interface IReceiptSurface {
	/**
	 * 根据查询条件加载订单信息 -- 页面表格查询
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsOrder> findReceiptOrderPaging(ReceiptReq queryParam, PageInfo<ClsOrder> pageInfo);

	/**
	 * 收款重提
	 * @param orderIds
	 */
	String revisit(List<String> orderIds);
	
}
