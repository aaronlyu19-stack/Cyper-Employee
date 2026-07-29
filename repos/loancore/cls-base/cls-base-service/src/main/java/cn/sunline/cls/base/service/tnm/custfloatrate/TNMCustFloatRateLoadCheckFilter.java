package cn.sunline.cls.base.service.tnm.custfloatrate;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.CustInquirer;
import cn.sunline.cls.base.service.api.tnm.proto.TNMCustFloatRateReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMCustFloatRateResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 客户浮动利率维护参数校验
 * 
 * @author SavageCe
 */
public class TNMCustFloatRateLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNMCustFloatRateReq, TNMCustFloatRateResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	CustInquirer custQuery;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNMCustFloatRateReq, TNMCustFloatRateResp> context) {
		logger.debug("浮动利率维护数据校验");
		TNMCustFloatRateReq req = context.getReqInfo();
		//"客户编号"和"外部客户编号","证件类型和号码"必须得有一个不为空
		if(req.getCustId() == null && (StringUtils.isBlank(req.getCertNo()) || req.getCertType() == null)){
			RespCode.E_001.exception("客户编号，外部客户编号，证件类型和号码不能同时为空");
		}
		context.setReqInfo(req);
		
		return ExecuteStatus.CONTINUE;
	}
}