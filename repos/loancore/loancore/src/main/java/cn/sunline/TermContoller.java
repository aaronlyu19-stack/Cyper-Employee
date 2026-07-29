package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQTermReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQTermResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
/**
 * 分期明细查询
 * @author admin
 *
 */
@Api(value="分期明细查询")
@RestController
public class TermContoller {
	
	private final static String tnqTerm = "tnqTerm";

	@Autowired
	private ControllerHandler controllerHandler; 
	
	@ApiOperation(value="分期明细查询")
	@PostMapping(value = "/tnqTerm", produces = "application/json;charset=UTF-8")
	public TNQTermResp tnqTerm(@RequestBody TNQTermReq req) {
		return controllerHandler.handler(tnqTerm, req, TNQTermResp.class);
	}

}
