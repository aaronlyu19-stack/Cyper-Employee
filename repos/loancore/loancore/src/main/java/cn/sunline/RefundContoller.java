package cn.sunline;

import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.sunline.cls.base.facility.constants.FlowNodeConstants;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeReq;
import cn.sunline.cls.own.service.api.tfb.proto.TFBRefundNoticeResp;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 退款结果通知
 */
@Api(value="退款结果通知")
@RestController
public class RefundContoller {
	
	private final static String tfbRefundNotice = "tfbRefundNotice";
	private final static String REFUND_TYPE = "refundType";

	@Autowired
	private ControllerHandler controllerHandler;
	
	@ApiOperation(value="退款结果通知")
	@PostMapping(value = "/tfbRefundNotice", produces = "application/json;charset=UTF-8")
	@FlowNode(nodeId = FlowNodeConstants.EXECUTE_SCH_REFUND,contextSourceType= ContextSourceType.MANUAL_SET)
	public TFBRefundNoticeResp TfcRepay(@RequestBody TFBRefundNoticeReq req) {
		// ~ 添加埋点信息
		Map<String, String> bizData = Maps.newHashMap();
		bizData.put(REFUND_TYPE,req.getRefundType());
		FlowTraceContextThreadLocal.addBizData(bizData);
		FlowTraceContextThreadLocal.addNo(req.getRepaySerNo());


		return controllerHandler.handler(tfbRefundNotice, req, TFBRefundNoticeResp.class);
	}

}
