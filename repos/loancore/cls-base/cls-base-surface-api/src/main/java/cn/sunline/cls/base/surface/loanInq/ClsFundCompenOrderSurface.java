package cn.sunline.cls.base.surface.loanInq;

import java.util.List;

import cn.sunline.cls.infrastructure.model.bo.BClsFundCompenOrder;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_FUND_COMPEN_ORDER : 资方代偿订单表 Surface 接口
 * </p>
 * @version 1.0 2019-07-05 修改内容:初版
 */ 
public interface ClsFundCompenOrderSurface {

	/** 
	 * <p>
	 * 查询CLS_FUND_COMPEN_ORDER : 资方代偿订单表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsFundCompenOrderList(FetchRequest request) throws Exception;
	
	/** 
	 * <p>
	 * 查询所有CLS_FUND_COMPEN_ORDER : 资方代偿订单表
	 * </p>
	 * @return
	 * @throws Exception
	 */
	List<BClsFundCompenOrder> findAllClsFundCompenOrder() throws Exception;

	/** 
	 * <p>
	 * 查询CLS_FUND_COMPEN_ORDER : 资方代偿订单表详情
	 * </p>
	 * @return
	 * @throws Exception
	 */
	BClsFundCompenOrder findClsFundCompenOrderByFundCompenId(String fundCompenId) throws Exception;

	/** 
	 * <p>
	 * 新增CLS_FUND_COMPEN_ORDER : 资方代偿订单表
	 * </p>
	 * @param clsFundCompenOrder
	 * @throws Exception
	 */
	void addClsFundCompenOrder(BClsFundCompenOrder clsFundCompenOrder) throws Exception;

	/** 
	 * <p>
	 * 修改CLS_FUND_COMPEN_ORDER : 资方代偿订单表
	 * </p>
	 * @param clsFundCompenOrder
	 * @throws Exception
	 */
	void updClsFundCompenOrder(BClsFundCompenOrder clsFundCompenOrder) throws Exception;

	/** 
	 * <p>
	 * 根据ids删除CLS_FUND_COMPEN_ORDER : 资方代偿订单表s
	 * </p>
	 * @throws Exception
	 */
	void delClsFundCompenOrderByFundCompenIds(List<String> fundCompenIds) throws Exception;

}
