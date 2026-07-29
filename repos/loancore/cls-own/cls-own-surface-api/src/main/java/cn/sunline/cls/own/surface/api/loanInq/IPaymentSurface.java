package cn.sunline.cls.own.surface.api.loanInq;

import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.own.surface.api.loanInq.protocol.QryPaymentOrderReq;
import cn.sunline.dbs.PageInfo;

/**
 * 订单付款管理接口
 * 
 * @author chenshaop
 *
 */
public interface IPaymentSurface {

	/**
	 * 
	 * <p>
	 * 分页查询付款订单信息
	 * </p>
	 * <p>
	 * date：Feb 22, 20179:37:41 AM
	 * </p>
	 * 
	 * @author chenshaop
	 * @param queryParamReq 付款订单页面查询条件实体类
	 * @param pageInfo 返回页面对象
	 * @return
	 */
	PageInfo<ClsOrder> qryPaymentOrderPaging(QryPaymentOrderReq queryParamReq, PageInfo<ClsOrder> pageInfo);
}
