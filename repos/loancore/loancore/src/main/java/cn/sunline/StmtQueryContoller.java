package cn.sunline;

import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.StmtDetailQueryResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryReq;
import cn.sunline.cls.own.service.api.tnt.proto.TNTStmtQueryResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value="账单查询接口")
@RestController
public class StmtQueryContoller {
	
	private final static String tntStmtQuery = "tntStmtQuery";
	/**
	 * 账单明细查询
	 */
	private final static String TNT_STMT_DETAIL_QUERY = "stmtDetailQuery";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="账单查询接口")
	@PostMapping(value = "/tntStmtQuery", produces = "application/json;charset=UTF-8")
	public TNTStmtQueryResp tntStmtQueryGroup(@RequestBody TNTStmtQueryReq req) {
		return controllerHandler.handler(tntStmtQuery, req, TNTStmtQueryResp.class);
	}

	/**
	 * 查询账期号查询账期下订单明细
	 * @param req
	 * @return
	 */
	@ApiOperation(value="账单明细查询接口")
	@PostMapping(value = "/tnt/stmtDetailQuery", produces = "application/json;charset=UTF-8")
	public StmtDetailQueryResp tntStmtDetailQuery(@RequestBody StmtDetailQueryReq req) {
		return controllerHandler.handler(TNT_STMT_DETAIL_QUERY, req, StmtDetailQueryResp.class);
	}
}
