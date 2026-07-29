package cn.sunline;
/**
 * 台账日切
 */
import javax.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.caijiajia.cutdayengine.common.CutDayInvoker;
import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;
import cn.sunline.cls.own.service.feign.TNMCutDayForAcct;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
@RestController
@RequestMapping(value="/cutday")
@Api(value="台账日切接口")
public class TNMCutDayForAcctController extends CutDayInvoker{

	private final Logger logger = LoggerFactory.getLogger(TNMCutDayForAcctController.class);
	@Autowired
	private TNMCutDayForAcct tnmCutDayForAcct;
	
	@ApiOperation(value="台账日切校验")
	@PostMapping(value = "/try/{pId}")
	public CutDayResponse tryCutDay(@Valid @PathVariable("pId")String pId, @RequestBody CutDayRequest arg1) {
		CutDayResponse resp = tnmCutDayForAcct.tryCutDay(pId, arg1);
		logger.info("try请求成功================================================");
		return resp;
	}
	
	@ApiOperation(value="台账日切逻辑处理")
	@GetMapping(value = {"/confirm/{cutDayDate}/{pId}"})
	public CutDayResponse confirmCutDay(@Valid @PathVariable("cutDayDate") String cutDayDate, @Valid @PathVariable("pId")String pId) {
		CutDayResponse resp = tnmCutDayForAcct.confirmCutDay(cutDayDate, pId);
		return resp;
	}
	
	@ApiOperation(value="台账日切TCC模式重写方法")
	@PostMapping(value = {"/cancel/{pId}"})
	public CutDayResponse cancelCutDay(@Valid @PathVariable("pId") String pId, @RequestBody CutDayRequest arg1) {
		CutDayResponse resp = tnmCutDayForAcct.cancelCutDay(pId, arg1);
		return resp;
	}
}
