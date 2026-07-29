package cn.sunline.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;

/**
 * 台账日切
 */
@FeignClient(name = "loancore")
public interface TNMCutDayForAcct {
	@ResponseBody
	@RequestMapping(value = { "/loancore/cutday/try/{pId}" }, method = { RequestMethod.POST })
	CutDayResponse tryCutDay(@PathVariable("pId") String pId, @RequestBody CutDayRequest arg1);

	@ResponseBody
	@RequestMapping(value = { "/loancore/cutday/confirm/{cutDayDate}/{pId}" }, method = { RequestMethod.GET })
	CutDayResponse confirmCutDay(@PathVariable("cutDayDate") String cutDayDate, @PathVariable("pId") String pId);

	@ResponseBody
	@PutMapping({ "/loancore/cutday/cancel/{pId}" })
	CutDayResponse cancelCutDay(@PathVariable("pId") String pId, @RequestBody CutDayRequest arg1);

}
