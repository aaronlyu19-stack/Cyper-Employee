package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermChangeReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermChangeResp;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDefaultLoanTermResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
@Api(value="默认分期期数相关接口")
@RestController
public class TNQDefaultLoanTermContoller {
	
	private final static String tnqDefaultLoanTerm = "tnqDefaultLoanTerm";
	private final static String tnqDefaultLoanTermChange = "tnqDefaultLoanTermChange";

	@Autowired
	private ControllerHandler controllerHandler;

	/**
	 * 默认分期期数修改
	 * @param req
	 * @return
	 */
	@ApiOperation(value="默认分期期数修改")
	@PostMapping(value = "/tnqDefaultLoanTermChange", produces = "application/json;charset=UTF-8")
	public TNQDefaultLoanTermChangeResp tnqDefaultLoanTermChangeGroup(@RequestBody TNQDefaultLoanTermChangeReq req) {
		return controllerHandler.handler(tnqDefaultLoanTermChange, req, TNQDefaultLoanTermChangeResp.class);
	}
	/**
	 * 默认分期期数查询
	 * @param req
	 * @return
	 */
	@ApiOperation(value="默认分期期数查询")
	@PostMapping(value = "/tnqDefaultLoanTerm", produces = "application/json;charset=UTF-8")
	public TNQDefaultLoanTermResp tnqDefaultLoanTermGroup(@RequestBody TNQDefaultLoanTermReq req) {
		return controllerHandler.handler(tnqDefaultLoanTerm, req, TNQDefaultLoanTermResp.class);
	}
}
