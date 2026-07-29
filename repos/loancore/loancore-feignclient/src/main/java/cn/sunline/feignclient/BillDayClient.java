package cn.sunline.feignclient;

import cn.sunline.cls.param.def.BillingDate;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import cn.sunline.feignclient.model.tfm.TFMBillDayChangeReqFeign;
import cn.sunline.feignclient.model.tfm.TFMBillDayChangeRespFeign;
import cn.sunline.feignclient.model.tnq.TNQBillDayReqFeign;
import cn.sunline.feignclient.model.tnq.TNQBillDayRespFeign;

import java.util.List;
import java.util.Map;

@FeignClient(name = "loancore")
public interface BillDayClient {
	/**
	 * 账单日修改
	 * @param req
	 * @return
	 */
	@ResponseBody
	@RequestMapping(value = "/loancore/tfmBillDayChange", method = RequestMethod.POST)
	public TFMBillDayChangeRespFeign tfmBillDayChangeGroup(@RequestBody TFMBillDayChangeReqFeign req);

	/**
	 * 账单日查询接口
	 * @param req
	 * @return
	 */
	@ResponseBody
	@RequestMapping(value = "/loancore/tnqBillDay", method = RequestMethod.POST)
	public TNQBillDayRespFeign tfmBillDayQueryGroup(@RequestBody TNQBillDayReqFeign req);

	@PostMapping("/billingDate/list")
	FetchResponse<?> queryBillingDateCodeList(@RequestBody FetchRequest request) throws Exception;

	@PostMapping("/billingDate/findBillingDateOneLine")
	BillingDate queryBillingDateCode(@RequestBody List<String> id) throws Exception;

	@PostMapping("/billingDate/addBillingDateOneLine")
	void addBillingDateCode(@RequestBody BillingDate billingDate) throws Exception;

	@PostMapping("/billingDate/updBillingDateOneLine")
	void updBillingDateCode(@RequestBody BillingDate billingDate) throws Exception;

	@PostMapping("/billingDate/queryOptionser")
	Map<String,List<Map<String,String>>> queryOptions();
}
