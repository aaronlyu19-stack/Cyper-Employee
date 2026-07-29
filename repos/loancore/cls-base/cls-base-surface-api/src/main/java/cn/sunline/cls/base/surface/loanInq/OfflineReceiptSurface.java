package cn.sunline.cls.base.surface.loanInq;

import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

public interface OfflineReceiptSurface {

	/**
	 * 离线还款数据查询
	 * @param request
	 * @return
	 * @throws Exception
	 */	
	FetchResponse<?> findOfflineReceiptOrderPaging(FetchRequest request) throws Exception;
	

}
