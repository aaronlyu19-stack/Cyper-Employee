package cn.sunline;

import cn.sunline.cls.own.service.api.tnm.proto.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 数据自动修复接神灯平台
 * @author wangtaotao
 */
@Api(value="数据自动修复接口")
@RestController
@RequestMapping("autoFix")
public class AutoFixController {

	/**
	 * 保存分期修复数据表
	 */
	private final static String SAVE_TERM_FIX = "saveTermFix";

	private final static String FIX_CLS_STM_REPAY_STATUS = "fixClsStmRepayStatus";

	private final static String FIX_TAG_CONTEXT_SOLD_TODO = "fixTagContextSoldToDo";

	private final static String AUTO_FIX_PRECUTTAG = "autoFixPreCutTag";

	private final static String AUTO_FILL_CLS_ORDER = "autoFillClsOrder";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="保存分期修复数据表")
	@PostMapping(value = "/saveTermFix", produces = "application/json;charset=UTF-8")
	public TermFixResp saveTermFix(@RequestBody TermFixReq req) {
		return controllerHandler.handler(SAVE_TERM_FIX, req, TermFixResp.class);
	}

	@ApiOperation(value="修复账期还款状态")
	@PostMapping(value = "/fixClsStmRepayStatus", produces = "application/json;charset=UTF-8")
	public ClsStmtFixResp fixClsStmRepayStatus(@RequestBody ClsStmtFixReq req) {
		return controllerHandler.handler(FIX_CLS_STM_REPAY_STATUS, req, ClsStmtFixResp.class);
	}

	@ApiOperation(value="修复出让机构")
	@PostMapping(value = "/fixTagContextSoldToDo", produces = "application/json;charset=UTF-8")
	public ClsStmtFixResp fixTagContextSoldToDo(@RequestBody ClsTagContextFixReq req) {
		return controllerHandler.handler(FIX_TAG_CONTEXT_SOLD_TODO, req, ClsStmtFixResp.class);
	}


	@ApiOperation(value="自动修复预处理标示")
	@PostMapping(value = "/autoFixPreCutTag", produces = "application/json;charset=UTF-8")
	public PreCutDayTagFixResp autoFixPreCutTag(@RequestBody PreCutDayTagFixReq req) {
		return controllerHandler.handler(AUTO_FIX_PRECUTTAG, req, PreCutDayTagFixResp.class);
	}

	@ApiOperation(value="cls_order表数据恢复")
	@PostMapping(value = "/autoFillClsOrder", produces = "application/json;charset=UTF-8")
	public AutoFillClsOrderResp autoFillClsOrder(@RequestBody AutoFillClsOrderReq req) {
		return controllerHandler.handler(AUTO_FILL_CLS_ORDER, req, AutoFillClsOrderResp.class);
	}
}
