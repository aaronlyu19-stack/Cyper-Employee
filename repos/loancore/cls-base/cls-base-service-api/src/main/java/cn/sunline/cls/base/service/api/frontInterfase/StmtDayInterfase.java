package cn.sunline.cls.base.service.api.frontInterfase;

import org.springframework.web.bind.annotation.RequestBody;

import cn.sunline.feignReq.BillDayChangeReq;
import cn.sunline.feignReq.BillDayChangeResp;
import cn.sunline.feignReq.BillDayQueryReq;
import cn.sunline.feignReq.BillDayQueryResp;



/**
 * 账单日修改接口
 * @author gaomeiling
 *
 */
public interface StmtDayInterfase {
	public BillDayChangeResp tfmBillDayChangeGroup(@RequestBody BillDayChangeReq req);

	public BillDayQueryResp tfmBillDayQueryGroup(@RequestBody BillDayQueryReq req);
}
