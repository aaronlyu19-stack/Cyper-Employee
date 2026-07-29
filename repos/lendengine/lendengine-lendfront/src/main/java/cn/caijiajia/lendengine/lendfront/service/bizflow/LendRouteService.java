package cn.caijiajia.lendengine.lendfront.service.bizflow;

import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.req.LendRouteV2Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;

public interface LendRouteService {

	/**
	 * 路由2.0版本 前端入参
	 *
	 * @param lendRouteV2Req
	 * @return
	 */
	LendRouteV2Resp lendRoute(LendRouteV2Req lendRouteV2Req);


	/**
	 * 后置轮询
	 *
	 * @param lendRouteV2Bo
	 * @return
	 */
	LendRouteV2Resp lendRoute(LendRouteV2Bo lendRouteV2Bo);

}
