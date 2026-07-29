package cn.sunline.billDay;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import cn.sunline.feignReq.BillDayChangeReq;
import cn.sunline.feignReq.BillDayChangeResp;
import cn.sunline.feignReq.BillDayQueryReq;
import cn.sunline.feignReq.BillDayQueryResp;


@FeignClient(name = "loancoreopr")
public interface BillDayClient {
	@ResponseBody
	@RequestMapping(value = "/loancoreopr/tfmBillDayChange", method = RequestMethod.POST)
	public BillDayChangeResp tfmBillDayChangeGroup(@RequestBody BillDayChangeReq req);

	@ResponseBody
	@RequestMapping(value = "/loancoreopr/tnqBillDay", method = RequestMethod.POST)
	public BillDayQueryResp tfmBillDayQueryGroup(@RequestBody BillDayQueryReq req);

}
