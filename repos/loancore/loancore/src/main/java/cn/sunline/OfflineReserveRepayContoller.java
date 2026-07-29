package cn.sunline;

import cn.sunline.cls.own.service.api.tfc.repay.proto.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


/**
 * 线下预约还款
 * @author wangtaotao
 */
@Api(value="线下预约还款")
@RestController
public class OfflineReserveRepayContoller {
	
	/**
	 * 线下预约还款
	 */
	private final static String OFFLINE_RESERVE_REPAY = "offlineReserveRepay";
	/**
	 * 更新预约明细
	 */
	private final static String UPDATE_RESERVE_DETAIL = "updateReserveDetail";
	/**
	 * 查询线下预约还款信息
	 */
	private final static String QUERY_OFFLINE_REPAY_RESERVE_INFO = "queryOfflineRepayReserveInfo";
	/**
	 * 分页查询线下预约还款信息
	 */
	private final static String QUERY_PAGE_OFFLINE_REPAY_RESERVE_INFO = "queryPageOfflineRepayReserveInfo";

	@Autowired
	private ControllerHandler controllerHandler;

	@ApiOperation(value="线下预约还款")
	@PostMapping(value = "/saveOfflineRepayReserveInfo", produces = "application/json;charset=UTF-8")
	public OfflineReserveRepayResp offlineReserveRepay(@RequestBody OfflineReserveRepayReq req) {
		return controllerHandler.handler(OFFLINE_RESERVE_REPAY, req, OfflineReserveRepayResp.class);
	}

	@ApiOperation(value="更新预约明细")
	@PostMapping(value = "/updateReserveDetail", produces = "application/json;charset=UTF-8")
	public OfflineReserveDetailResp updateReserveDetail(@RequestBody OfflineReserveDetailReq req) {
		return controllerHandler.handler(UPDATE_RESERVE_DETAIL, req, OfflineReserveDetailResp.class);
	}

	@ApiOperation(value="查询线下预约还款信息")
	@PostMapping(value = "query/offlineRepayReserveInfo", produces = "application/json;charset=UTF-8")
	public OfflineReserveRepayQueryResp queryOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayQueryReq req) {
		return controllerHandler.handler(QUERY_OFFLINE_REPAY_RESERVE_INFO, req, OfflineReserveRepayQueryResp.class);
	}

	@ApiOperation(value="分页查询线下预约还款信息")
	@PostMapping(value = "query/page/offlineRepayReserveInfo", produces = "application/json;charset=UTF-8")
	public OfflineReserveRepayPageQueryResp queryPageOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayPageQueryReq req) {
		return controllerHandler.handler(QUERY_PAGE_OFFLINE_REPAY_RESERVE_INFO, req, OfflineReserveRepayPageQueryResp.class);
	}
}
