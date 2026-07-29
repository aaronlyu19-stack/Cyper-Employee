package cn.sunline;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQDepositReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQDepositResp;
import cn.sunline.cls.own.service.api.tfb.proto.TFBDepositSynReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBDepositSynResp;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

@Api(value="溢缴款相关接口")
@RestController
public class DepositContoller {
	
	private final static String tnqDeposit = "tnqDeposit";
	private final static String tfdOverPayOut = "tfdOverPayOut";
	private final static String tfbDepositSyn = "tfbDepositSyn";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="溢缴款查询接口")
	@PostMapping(value = "/tnqDeposit", produces = "application/json;charset=UTF-8")
	public TNQDepositResp tnqDepositGroup(@RequestBody TNQDepositReq req) {
		return controllerHandler.handler(tnqDeposit, req, TNQDepositResp.class);
	}
	/**
	 * 溢缴款查询接口
	 * @param req
	 * @return
	 */
	@ApiOperation(value="溢缴款转出接口")
	@PostMapping(value = "/tfdOverPayOut", produces = "application/json;charset=UTF-8")
	public TFDOverPayOutResp tfdOverPayOutGroup(@RequestBody TFDOverPayOutReq req) {
		return controllerHandler.handler(tfdOverPayOut, req, TFDOverPayOutResp.class);
	}

	/**
	 * 溢缴款转出回调接口
	 * @param req
	 * @return
	 */
	@ApiOperation(value="溢缴款转出回调接口")
	@PostMapping(value = "/tfbDepositSyn", produces = "application/json;charset=UTF-8")
	public TFBDepositSynResp tfbDepositSynGroup(@RequestBody TFBDepositSynReq req) {
		return controllerHandler.handler(tfbDepositSyn, req, TFBDepositSynResp.class);
	}

}
