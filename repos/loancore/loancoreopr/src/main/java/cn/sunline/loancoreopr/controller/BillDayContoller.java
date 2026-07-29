package cn.sunline.loancoreopr.controller;

import cn.sunline.cls.param.def.BillingDate;
import cn.sunline.cls.param.surface.api.ParameterSurface;
import cn.sunline.common.KC;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import cn.sunline.cls.base.service.api.frontInterfase.StmtDayInterfase;
import cn.sunline.feignReq.BillDayChangeReq;
import cn.sunline.feignReq.BillDayChangeResp;
import cn.sunline.feignReq.BillDayQueryReq;
import cn.sunline.feignReq.BillDayQueryResp;

import java.util.*;


@RestController
public class BillDayContoller {
	

	@Autowired
	private StmtDayInterfase stmtDayInterfase;

	@Autowired
	ParameterSurface parameterSurface;
	
	@PostMapping(value = "/tfmBillDayChange", produces = "application/json;charset=UTF-8")
	public BillDayChangeResp tfmBillDayChangeGroup(@RequestBody BillDayChangeReq req) {
		return stmtDayInterfase.tfmBillDayChangeGroup(req);
	}

	@PostMapping(value = "/tnqBillDay", produces = "application/json;charset=UTF-8")
	public BillDayQueryResp tfmBillDayQueryGroup(@RequestBody BillDayQueryReq req) {
		return stmtDayInterfase.tfmBillDayQueryGroup(req);
	}

	/*@PostMapping("/billingDate/list")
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
    }*/
}
