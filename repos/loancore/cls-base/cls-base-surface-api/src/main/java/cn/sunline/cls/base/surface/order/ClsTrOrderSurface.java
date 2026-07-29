package cn.sunline.cls.base.surface.order;

import java.util.List;

import cn.sunline.cls.infrastructure.model.bo.BClsOrder;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_ORDER : 支付订单信息表 Surface 接口
 * </p>
 * @version 1.0 2019-07-05 修改内容:初版
 */ 
public interface ClsTrOrderSurface {

	/** 
	 * <p>
	 * 查询CLS_ORDER : 支付订单信息表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsOrderList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询CLS_ORDER : 收款管理信息表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsOrderReceList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询CLS_ORDER : 收款管理信息表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsOrderPayList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询CLS_ORDER : 支付订单信息表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsErrOrderList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询所有CLS_ORDER : 支付订单信息表
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BClsOrder> findAllClsOrder() throws Exception;

	/** 
	 * <p>
	 * 查询CLS_ORDER : 支付订单信息表详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BClsOrder findClsOrderByOrderId(String orderId) throws Exception;
	
	FetchResponse<?> queryClsOrderAccountList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 重提账
	 * </p>
	 * @throws Exception
	 */
	void rePosting(String orderIds) throws Exception;
	/** 
	 * <p>
	 * 修改状态
	 * </p>
	 * @throws Exception
	 */
	void updateClsErrOrder(String[] orderIds) throws Exception;

}
