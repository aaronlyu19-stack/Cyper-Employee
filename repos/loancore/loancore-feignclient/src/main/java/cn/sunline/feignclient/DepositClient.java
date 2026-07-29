package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.sunline.feignclient.model.tfb.TFBDepositSynReqFeign;
import cn.sunline.feignclient.model.tfb.TFBDepositSynRespFeign;
import cn.sunline.feignclient.model.tfd.TFDOverPayOutReqFeign;
import cn.sunline.feignclient.model.tfd.TFDOverPayOutRespFeign;
import cn.sunline.feignclient.model.tnq.TNQDepositReqFeign;
import cn.sunline.feignclient.model.tnq.TNQDepositRespFeign;

@FeignClient(name = "loancore")
public interface DepositClient {
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqDeposit", method = RequestMethod.POST)
	public TNQDepositRespFeign tnqDepositGroup(@RequestBody TNQDepositReqFeign req);

	/**
	 * 溢缴款查询接口
	 * @param req
	 * @return
	 */
	@ResponseBody
	@RequestMapping(value = "/loancore/tfdOverPayOut", method = RequestMethod.POST)
	public TFDOverPayOutRespFeign tfdOverPayOutGroup(@RequestBody TFDOverPayOutReqFeign req);

	/**
	 * 溢缴款转出回调接口
	 * @param req
	 * @return
	 */
	@ResponseBody
	@RequestMapping(value = "/loancore/tfbDepositSyn", method = RequestMethod.POST)
	public TFBDepositSynRespFeign tfbDepositSynGroup(@RequestBody TFBDepositSynReqFeign req);

}
