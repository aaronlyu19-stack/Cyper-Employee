package cn.sunline;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.cls.param.def.BillingDate;
import cn.sunline.cls.param.surface.api.ParameterSurface;
import cn.sunline.common.KC;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import com.google.gson.Gson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQBillDayResp;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeReq;
import cn.sunline.cls.own.service.api.tfm.proto.TFMBillDayChangeResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import java.util.*;

@Api(value="账单日相关接口")
@RestController
public class BillDayContoller {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	private final static String tfmBillDayChange = "tfmBillDayChange";
	private final static String TNQ_BILLDAY = "tnqBillDay";

	@Autowired
	private ControllerHandler controllerHandler;

	@Autowired
	private ParameterSurface parameterSurface;

	/**
	 * 账单日修改
	 * @param req
	 * @return
	 */
	@ApiOperation(value="账单日修改")
	@PostMapping(value = "/tfmBillDayChange", produces = "application/json;charset=UTF-8")
	public TFMBillDayChangeResp tfmBillDayChangeGroup(@RequestBody TFMBillDayChangeReq req) {
		return controllerHandler.handler(tfmBillDayChange, req, TFMBillDayChangeResp.class);
	}
	/**
	 * 账单日查询接口
	 * @param req
	 * @return
	 */
	@ApiOperation(value="账单日查询接口")
	@PostMapping(value = "/tnqBillDay", produces = "application/json;charset=UTF-8")
	public TNQBillDayResp tnqBillDay(@RequestBody TNQBillDayReq req) {
		try {
			req.setUpdateFlag(true);
			return controllerHandler.handler(TNQ_BILLDAY, req, TNQBillDayResp.class);
		} catch (CjjServerException e) {
			logger.warn(String.format("tnqBillDay query error by req %s", new Gson().toJson(req)), e);
			req.setUpdateFlag(false);
			return controllerHandler.handler(TNQ_BILLDAY, req, TNQBillDayResp.class);
		}
	}

	@PostMapping("/billingDate/list")
	public FetchResponse<?> queryBillingDateCodeList(@RequestBody FetchRequest request) throws Exception {
		return parameterSurface.getFetchResponse(request, BillingDate.class);
	}

	@PostMapping("/billingDate/findBillingDateOneLine")
	public BillingDate queryBillingDateCode(@RequestBody List<String> id) throws Exception {
		return parameterSurface.getParameterObject(id.get(0),BillingDate.class);
	}

	@PostMapping("/billingDate/addBillingDateOneLine")
	public void addBillingDateCode(@RequestBody BillingDate billingDate) throws Exception {
		billingDate.setUpdatedAt(new Date());
		billingDate.setUpdatedBy(KC.threadLocal.getUserId());
		parameterSurface.addNewParameter(billingDate.getUidInitials(),
				billingDate.getUidInitials(), billingDate);
	}

	@PostMapping("/billingDate/updBillingDateOneLine")
	public void updBillingDateCode(@RequestBody BillingDate billingDate) throws Exception {
		billingDate.setUpdatedAt(new Date());
		billingDate.setUpdatedBy(KC.threadLocal.getUserId());
		parameterSurface.updateParameterObject(billingDate.getUidInitials(),
				billingDate.getUidInitials(), billingDate);
	}

	@PostMapping("/billingDate/queryOptionser")
	public Map<String,List<Map<String,String>>> queryOptions(){
		System.out.println("调到了！Options!------------");
		List<Map<String,String>> list = new ArrayList<>();
		for(int i = 97; i <=102; i++){
			Map<String,String> m1 = new HashMap<>();
			m1.put("zh",String.valueOf((char)i));
			m1.put("us",String.valueOf((char)i));
			list.add(m1);
		}

		for(int j = 0; j <=9; j++){
			Map<String,String> m2 = new HashMap<>();
			m2.put("zh",String.valueOf(j));
			m2.put("us",String.valueOf(j));
			list.add(m2);
		}

		Map<String,List<Map<String,String>>> m = new HashMap<>();
		m.put("option1",list);
		return m;
	}
}
