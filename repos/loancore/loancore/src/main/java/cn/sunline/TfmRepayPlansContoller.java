package cn.sunline;

import cn.sunline.cls.base.facility.aspect.distributed.DistLock;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyReq;
import cn.sunline.cls.own.service.api.tfm.proto.v2.RepayApplyResp;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMRepayPlansResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 还款锁分期
 */
@Api(value="还款锁分期")
@RestController
public class TfmRepayPlansContoller {

	private final static String TfmRepayplans = "tfmRepayPlans";
	/**
	 * 还款锁分期new
	 */
	private final static String REPAY_APPLY = "repayApply";

	@Autowired
	private ControllerHandler controllerHandler;

	@DistLock(lockKeyPreFix = "loancore:repayLockPlans:", lockKey = "#req.origExtBizOrderId")
	@ApiOperation(value="还款锁分期")
	@PostMapping(value = "/tfmRepayPlans", produces = "application/json;charset=UTF-8")
	public TFMRepayPlansResp TfcRepay(@RequestBody TFMRepayPlansReq req) {
		return controllerHandler.handler(TfmRepayplans, req, TFMRepayPlansResp.class);
	}

	@ApiOperation(value="还款锁分期new")
	@PostMapping(value = "/repay/apply", produces = "application/json;charset=UTF-8")
	public RepayApplyResp repayApply(@RequestBody RepayApplyReq req) {
		return controllerHandler.handler(REPAY_APPLY, req, RepayApplyResp.class);
	}

}
